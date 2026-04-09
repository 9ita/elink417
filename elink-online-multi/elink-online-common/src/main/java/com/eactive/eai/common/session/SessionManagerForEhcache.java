package com.eactive.eai.common.session;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.eactive.eai.common.ehcache.CustomRMICacheEventListener;
import com.eactive.eai.common.logger.EAIDBLogControl;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.sessioninfo.SessionInfoVO;
import com.eactive.eai.common.sessioninfo.TerminalInfoDAO;
import com.eactive.eai.common.sessioninfo.TerminalInfoVO;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.util.HealthCheckManager;

import org.apache.commons.lang3.StringUtils;
import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;
import org.ehcache.event.EventFiring;
import org.ehcache.event.EventOrdering;
import org.ehcache.event.EventType;

//use Ehcache
public class SessionManagerForEhcache extends SessionManager {

	// RMI에 바인딩할 서비스
	private static final String PEER_SERVICE_NAME = "SessionCachePeerService";
	// evictMaster Instance - single socket 관련
	private static Cache<String, String> evictMasterCache = null;
	// Socket Session cache 정보
	private static Cache<String, SessionVO> cacheSocket = null;
	// Topic 응답 cache 정보
	private static Cache<String, EAIMessage> cacheTopic = null;
	// 비동기 거래 복원용
	private static Cache<String, CacheStoreObject> cacheStore = null;
	// WebSocket Login cache 정보
	private static Cache<String, SessionVO> cacheLogin = null; // key = loginId
	// TerminalId -> userId 변환 캐시
	private static Cache<String, String> cacheConvertUserId = null; // 단말ID 를 userID로 변경
	// HTTP Polling 에 대한 timeout 관리용
	private static Cache<String, SessionVO> httpLogin = null; // key == uuid
	// Terminal용 cache 정보 : ATM, 무인공과금
	private static Cache<String, TerminalVO> cacheTerminal = null;
	// HTTP Login 후 WebSocket Connection 일정 시간동안 없을시 Expired되며 자동 로그아웃 발생
	private static Cache<String, SessionVO> cacheWebSocketTimeout = null;

	// Ehcache 3 전체 캐시 매니저
	private static CacheManager manager;

	// bootstrap 비동기로 돌릴 때 사용
	private final ExecutorService bootstrapExecutor = Executors.newSingleThreadExecutor();

	// 상태 조회용: 캐시 이름 -> 실제 캐시 객체
	private final Map<String, Cache<String, ?>> cacheRegistry = new LinkedHashMap<String, Cache<String, ?>>();
	// 상태 조회용: 캐시 이름 -> TTL(ms)
	private final Map<String, Long> ttlMillisRegistry = new LinkedHashMap<String, Long>();

	// expireThread run interval secs, default 10 secs
	int expireInterval = 10;
	// master 갱신용 백그라운드 스레드
	Thread expireThread = null;
	// 현재 인스턴스 이름
	String localServerName = null;
	private int cacheStoreDurationSecs = 60;

	private final String logPrefix = this.getClass().getName();

	// 현재 노드가 바인딩한 자기 자신의 RMI 서비스 URL
	private String localPeerServiceUrl;
	// 현재 노드가 제공하는 RMI 서비스 구현체
	private SessionCachePeerService peerService;

	// SessionManagerForEhcache끼리만 호출하는 내부 RMI 계약
	private interface SessionCachePeerService extends Remote {
		void applyPut(String sourceServerName, String cacheName, String key, Object value) throws RemoteException;

		void applyRemove(String sourceServerName, String cacheName, String key) throws RemoteException;

		Map<String, Object> loadSnapshot(String requesterServerName, String cacheName) throws RemoteException;
	}

	private static class SessionCachePeerServiceImpl extends UnicastRemoteObject implements SessionCachePeerService {
		private static final long serialVersionUID = 1L;
		// 실제 캐시 조작을 위임할 owner
		private final SessionManagerForEhcache owner;

		protected SessionCachePeerServiceImpl(SessionManagerForEhcache owner) throws RemoteException {
			super();
			this.owner = owner;
		}

		// 원격 put 요청을 owner의 원격적용 메서드로 넘김
		@Override
		public void applyPut(String sourceServerName, String cacheName, String key, Object value)
				throws RemoteException {
			owner.applyReplicatedPut(sourceServerName, cacheName, key, value);
		}

		// 원격 remove 요청을 owner의 원격적용 메서드로 넘김
		@Override
		public void applyRemove(String sourceServerName, String cacheName, String key) throws RemoteException {
			owner.applyReplicatedRemove(sourceServerName, cacheName, key);
		}

		// bootstrap용 snapshot 요청을 owner에게 위임
		@Override
		public Map<String, Object> loadSnapshot(String requesterServerName, String cacheName) throws RemoteException {
			return owner.getSnapshot(cacheName);
		}
	}

	// manager 생성, peer bind, 개별 캐시 초기화
	@Override
	public void init(int localPort, int remoteObjectPort) {
		PropManager pManager = PropManager.getInstance();
		Properties prpty = pManager.getProperties(SessionManager.SESSION_MANAGER_GROUPNAME);

		// 예전 multicast 설정값. 직접 peer 방식에서는 실제 사용하지 않지만,
		// 기존 property 구조/로그를 유지하고 싶으면 읽어만 둘 수 있습니다.
		String mltIp = "230.0.0.1";
		String gPort = "4443";

		int sessionTimeout = 60;
		int webSocketTimeout = 60;
		int topicTimeout = 60;
		int topicMaxSize = 10000;
		int cacheStoreMaxSize = 10000;

		EAIServerManager eaiServerManager = EAIServerManager.getInstance();
		localServerName = eaiServerManager.getLocalServerName();

		if (prpty != null) {
			// 예전 multicast property는 실제 기능에는 안 쓰더라도 읽어둘 수 있음
			String tmpMltIp = prpty.getProperty(SessionManager.SESSION_MANAGER_MULTI_GROUP_IP);
			if (tmpMltIp != null) {
				mltIp = tmpMltIp;
			}

			String tmpGPort = prpty.getProperty(SessionManager.SESSION_MANAGER_MULTI_GROUP_PORT);
			if (tmpGPort != null) {
				gPort = tmpGPort;
			}
			String sTimeout = prpty.getProperty(SessionManager.SESSION_MANAGER_SESSION_TIMEOUT);
			if (sTimeout != null) {
				try {
					sessionTimeout = Integer.parseInt(sTimeout);
					if (sessionTimeout < 30)
						sessionTimeout = 30;
				} catch (NumberFormatException ex) {
					sessionTimeout = 60;
				}
			}

			String sExpireInterval = prpty.getProperty(SessionManager.SESSION_MANAGER_EXPIRE_INTERVAL);
			if (sExpireInterval != null) {
				try {
					expireInterval = Integer.parseInt(sExpireInterval);
					if (expireInterval < 10)
						expireInterval = 10;
				} catch (NumberFormatException ex) {
					expireInterval = 10;
				}
			}

			String wTimeout = prpty.getProperty(SessionManager.SESSION_MANAGER_WEBSOCKET_TIMEOUT);
			if (wTimeout != null) {
				try {
					webSocketTimeout = Integer.parseInt(wTimeout);
				} catch (NumberFormatException ex) {
					webSocketTimeout = 60;
				}
			}

			String topicTimeoutSec = prpty.getProperty(SessionManager.CACHE_TOPIC_DURATION);
			if (topicTimeoutSec != null) {
				try {
					topicTimeout = Integer.parseInt(topicTimeoutSec);
					if (topicTimeout < 0)
						topicTimeout = 60;
				} catch (NumberFormatException ex) {
					topicTimeout = 60;
				}
			}

			String topicMax = prpty.getProperty(SessionManager.TOPIC_MAXSZIE);
			if (topicMax != null) {
				try {
					topicMaxSize = Integer.parseInt(topicMax);
					if (topicMaxSize < 0)
						topicMaxSize = 10000;
				} catch (NumberFormatException ex) {
					topicMaxSize = 10000;
				}
			}

			String durationSecs = prpty.getProperty(SessionManager.CACHE_STORE_DURATION);
			if (durationSecs != null) {
				try {
					cacheStoreDurationSecs = Integer.parseInt(durationSecs);
					if (cacheStoreDurationSecs < 60)
						cacheStoreDurationSecs = 60;
				} catch (NumberFormatException ex) {
					cacheStoreDurationSecs = 60;
				}
			}

			String cacheStoreMax = prpty.getProperty(SessionManager.CAHCE_STORE_MAXSIZE);
			if (cacheStoreMax != null) {
				try {
					cacheStoreMaxSize = Integer.parseInt(cacheStoreMax);
					if (cacheStoreMaxSize < 0)
						cacheStoreMaxSize = 10000;
				} catch (NumberFormatException ex) {
					cacheStoreMaxSize = 10000;
				}
			}
		}

		// Ehcache 3 매니저 생성
		manager = CacheManagerBuilder.newCacheManagerBuilder().build(true);

		// 현재 노드 원격 서비스 bind
		bindPeerService(remoteObjectPort);

		String bootstrapAsynchronously = "false";

		initSocket(manager, sessionTimeout, 10000, bootstrapAsynchronously);
		initTopic(manager, topicTimeout, topicMaxSize, bootstrapAsynchronously);
		initCacheStore(manager, cacheStoreDurationSecs, cacheStoreMaxSize, bootstrapAsynchronously);
		initLogin(manager, sessionTimeout, 20000, bootstrapAsynchronously);
		initHttpLogin(manager, sessionTimeout, 20000, bootstrapAsynchronously);
		initEvict(manager, sessionTimeout, 10, bootstrapAsynchronously);
		initTerminal(manager, sessionTimeout, 20000, bootstrapAsynchronously);
		initConvertUserId(manager, sessionTimeout, 20000, bootstrapAsynchronously);
		initWebSocketTimeout(manager, webSocketTimeout, 20000, bootstrapAsynchronously);

		/**
		 * expire event가 전파가 안되는 문제 발견(2022-01-13) 조치는 master에서만 하는게 아니라 전체 인스턴스에서
		 * expireThread 실행되도록변경
		 */
		expireThread = new Thread() {
			@Override
			public void run() {
				String logPrefix = "SessionManager.expireThread] ";
				while (true) {
					String master = null;
					try {
						Thread.sleep(expireInterval * 1000);

						master = evictMasterCache.get(MASTER_KEY);

						if (master == null) {
							evictMasterCache.put(MASTER_KEY, localServerName);
							replicatePut(ADAPTER_MASTER_CAHCE_NAME, MASTER_KEY, localServerName);

							if (logger.isInfo()) {
								logger.info(logPrefix + "INIT-PUT master = " + localServerName);
							}
						} else if (localServerName.equals(master)) {
							evictMasterCache.put(MASTER_KEY, localServerName);
							replicatePut(ADAPTER_MASTER_CAHCE_NAME, MASTER_KEY, localServerName);

							if (logger.isInfo()) {
								logger.info(logPrefix + "EVICT-PUT master = " + localServerName);
							}
						}

						int cacheSize = sizeOf(cacheLogin);
						if (cacheSize > 0) {
							if (logger.isInfo()) {
								logger.info(logPrefix + "cacheLogin.evictExpired = " + cacheSize);
							}
							List<String> keys = new ArrayList<String>();

							for (Cache.Entry<String, SessionVO> entry : cacheLogin) {
								keys.add(entry.getKey());
							}
							for (String key : keys) {
								SessionVO value = cacheLogin.get(key);
								if (value == null) {
									cacheLogin.remove(key);
									replicateRemove(LOGIN_CAHCE_NAME, key);
								}
							}
						}

						cacheSize = sizeOf(httpLogin);
						if (cacheSize > 0) {
							if (logger.isInfo()) {
								logger.info(logPrefix + "httpLogin.expiredCheck = " + cacheSize);
							}
							List<String> keys = new ArrayList<String>();

							for (Cache.Entry<String, SessionVO> entry : httpLogin) {
								keys.add(entry.getKey());
							}
							for (String key : keys) {
							      SessionVO value = httpLogin.get(key);
							      if (value == null) {
							          httpLogin.remove(key);
							          replicateRemove(HTTP_CAHCE_NAME, key);
							      }
							}
						}
					} catch (InterruptedException ie) {
						logger.error(logPrefix + "expireThread error - stop", ie);
						break;
					} catch (Exception e) {
						logger.error(logPrefix + "expireThread error - skip", e);
					}
				}
			}
		};

		expireThread.setName("SessionManagerForEhcache-expireThread");
		expireThread.start();
	}

	private int sizeOf(Cache<String, ?> cache) {
		int size = 0;
		for (Cache.Entry<String, ?> ignored : cache) {
			size++;
		}
		return size;
	}

	private List<String> keysOf(Cache<String, ?> cache) {
		List<String> keys = new ArrayList<String>();
		for (Cache.Entry<String, ?> entry : cache) {
			keys.add(entry.getKey());
		}
		return keys;
	}

	private synchronized void initEvict(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		int masterTimeout = (expireInterval + expireInterval / 2);
		if (logger.isDebug()) {
			logger.debug(
					logPrefix + " create evictMasterCache cache - expire=" + masterTimeout + ", maxSize=" + maxSize);
		}
		evictMasterCache = createTtlCache(ADAPTER_MASTER_CAHCE_NAME, String.class, 10, masterTimeout);
		bootstrapCache(ADAPTER_MASTER_CAHCE_NAME, evictMasterCache, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initSocket(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create AdapterSession cache sessionTimeout=" + sessionTimeout + ", maxSize="
					+ maxSize);
		}
		cacheSocket = createNoExpiryCache(ADAPTER_CAHCE_NAME, SessionVO.class, maxSize);
		bootstrapCache(ADAPTER_CAHCE_NAME, cacheSocket, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initTopic(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create topic cache sessionTimeout=" + sessionTimeout + ", maxSize=" + maxSize);
		}
		cacheTopic = createTtlCache(TOPIC_CAHCE_NAME, EAIMessage.class, maxSize, sessionTimeout);
		// bootstrap 중 옛 topic 데이터로 listener가 먼저 반응하지 않게 먼저 bootstrap
		bootstrapCache(TOPIC_CAHCE_NAME, cacheTopic, Boolean.parseBoolean(bootstrapAsynchronously));

		cacheTopic.getRuntimeConfiguration().registerCacheEventListener(new CustomRMICacheEventListener(this),
				EventOrdering.UNORDERED, EventFiring.SYNCHRONOUS, EventType.CREATED, EventType.UPDATED);
	}

	private synchronized void initCacheStore(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(
					logPrefix + " create cacheStore cache sessionTimeout=" + sessionTimeout + ", maxSize=" + maxSize);
		}
		cacheStore = createTtlCache(STORE_CAHCE_NAME, CacheStoreObject.class, maxSize, sessionTimeout);
		bootstrapCache(STORE_CAHCE_NAME, cacheStore, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initLogin(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create loginSession cache  sessionTimeout=" + sessionTimeout + ", maxSize="
					+ maxSize);
		}

		cacheLogin = createTtlCache(LOGIN_CAHCE_NAME, SessionVO.class, 20000, sessionTimeout);
		bootstrapCache(LOGIN_CAHCE_NAME, cacheLogin, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initHttpLogin(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create httpLogin cache timeToIdleSeconds=" + sessionTimeout);
		}
		httpLogin = createTtlCache(HTTP_CAHCE_NAME, SessionVO.class, 20000, sessionTimeout);
		bootstrapCache(HTTP_CAHCE_NAME, httpLogin, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initConvertUserId(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create convertUserIdSession cache sessionTimeout=" + sessionTimeout
					+ ", maxSize=" + maxSize);
		}
		cacheConvertUserId = createTtlCache(USERID_CAHCE_NAME, String.class, maxSize, sessionTimeout);
		bootstrapCache(USERID_CAHCE_NAME, cacheConvertUserId, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initWebSocketTimeout(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create webSocketTimeout cache sessionTimeout=" + sessionTimeout + ", maxSize="
					+ maxSize);
		}

		cacheWebSocketTimeout = createTtlCache(WEBSOCKER_CAHCE_NAME, SessionVO.class, maxSize, sessionTimeout);
		bootstrapCache(WEBSOCKER_CAHCE_NAME, cacheWebSocketTimeout, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	private synchronized void initTerminal(CacheManager manager, int sessionTimeout, int maxSize,
			String bootstrapAsynchronously) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create TerminalSession cache  sessionTimeout=" + sessionTimeout + ", maxSize="
					+ maxSize);
		}
		cacheTerminal = createTtlCache(TERMINAL_CAHCE_NAME, TerminalVO.class, maxSize, sessionTimeout);
		bootstrapCache(TERMINAL_CAHCE_NAME, cacheTerminal, Boolean.parseBoolean(bootstrapAsynchronously));
	}

	// initX마다 있는 중복 코드 - new Cache + manger.addCache
	private <V> Cache<String, V> createNoExpiryCache(String name, Class<V> valueType, int maxSize) {
		Cache<String, V> old = manager.getCache(name, String.class, valueType);
		if (old != null) {
			manager.removeCache(name);
		}
		Cache<String, V> cache = manager.createCache(name,
				CacheConfigurationBuilder
						.newCacheConfigurationBuilder(String.class, valueType, ResourcePoolsBuilder.heap(maxSize))
						.withExpiry(ExpiryPolicyBuilder.noExpiration()).build());

		cacheRegistry.put(name, cache);
		ttlMillisRegistry.put(name, 0L);
		return cache;
	}

	// initX마다 있는 중복 코드 - new Cache
	private <V> Cache<String, V> createTtlCache(String name, Class<V> valueType, int maxSize, int ttlSecs) {
		Cache<String, V> old = manager.getCache(name, String.class, valueType);
		if (old != null) {
			manager.removeCache(name);
		}

		Cache<String, V> cache = manager.createCache(name,
				CacheConfigurationBuilder
						.newCacheConfigurationBuilder(String.class, valueType, ResourcePoolsBuilder.heap(maxSize))
						.withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofSeconds(ttlSecs))).build());
		cacheRegistry.put(name, cache);
		ttlMillisRegistry.put(name, TimeUnit.SECONDS.toMillis(ttlSecs));
		return cache;
	}

	private void replicatePut(String cacheName, String key, Object value) {
		// peer 목록을 돌면서 put 이벤트 전송
		List<String> urls = getPeerServiceUrls();

		for (String url : urls) {
			try {
				SessionCachePeerService service = lookupPeerService(url);
				service.applyPut(localServerName, cacheName, key, value);
			} catch (Exception e) {
				logger.warn(logPrefix + " replicatePut skip cache=" + cacheName + ", key=" + key + ", peer=" + url
						+ ", reason=" + e.getMessage());
			}
		}
	}

	private void replicateRemove(String cacheName, String key) {
		// peer 목록을 돌면서 remove 이벤트 전송
		List<String> urls = getPeerServiceUrls();

		for (String url : urls) {
			try {
				SessionCachePeerService service = lookupPeerService(url);
				service.applyRemove(localServerName, cacheName, key);
			} catch (Exception e) {
				logger.warn(logPrefix + " replicateRemove skip cache=" + cacheName + ", key=" + key + ", peer=" + url
						+ ", reason=" + e.getMessage());
			}
		}
	}

	private <V> void bootstrapCache(final String cacheName, final Cache<String, V> cache, boolean async) {
		Runnable task = new Runnable() {
			@SuppressWarnings("unchecked")
			@Override
			public void run() {
				try {
					Map<String, Object> snapshot = requestBootstrapSnapshot(cacheName);
					if (snapshot == null || snapshot.isEmpty()) {
						return;
					}

					for (Map.Entry<String, Object> entry : snapshot.entrySet()) {
						V value = (V) entry.getValue();
						cache.put(entry.getKey(), value);
					}
				} catch (Exception e) {
					logger.error(logPrefix + " bootstrap error cache=" + cacheName, e);
				}
			}
		};

		if (async) {
			bootstrapExecutor.submit(task);
		} else {
			task.run();
		}
	}

	private Map<String, Object> requestBootstrapSnapshot(String cacheName) {
		// peer에게 현재 cache snapshot 요청
		List<String> urls = getPeerServiceUrls();

		for (String url : urls) {
			try {
				SessionCachePeerService service = lookupPeerService(url);
				Map<String, Object> snapshot = service.loadSnapshot(localServerName, cacheName);
				if (snapshot != null && !snapshot.isEmpty()) {
					return snapshot;
				}
			} catch (Exception e) {
				logger.warn(logPrefix + " bootstrap skip cache=" + cacheName + ", peer=" + url + ", reason="
						+ e.getMessage());
			}
		}
		return Collections.emptyMap();
	}

	private void bindPeerService(int remoteObjectPort) {
		try {
			EAIServerVO localServer = EAIServerManager.getInstance().getEAIServer(localServerName);
			String host = localServer.getAddress();
			if (StringUtils.isBlank(host)) {
				host = localServer.getHostName();
			}

			localPeerServiceUrl = "rmi://" + host + ":" + remoteObjectPort + "/" + PEER_SERVICE_NAME;
			peerService = new SessionCachePeerServiceImpl(this);

			TimeoutNaming.rebind(localPeerServiceUrl, peerService);
			logger.info(logPrefix + " bind peer service url = " + localPeerServiceUrl);
		} catch (Exception e) {
			throw new RuntimeException("SessionCachePeerService bind error", e);
		}
	}

	private List<String> getPeerServiceUrls() {
		Map<String, EAIServerVO> servers = EAIServerManager.getInstance().getAllServer();
		List<String> urls = new ArrayList<String>();

		for (EAIServerVO server : servers.values()) {
			if (server == null) {
				continue;
			}
			if (localServerName.equals(server.getName())) {
				continue;
			}

			String host = server.getAddress();
			if (StringUtils.isBlank(host)) {
				host = server.getHostName();
			}

			int port = server.getCacheRemotePort();
			if (StringUtils.isBlank(host) || port <= 0) {
				continue;
			}

			urls.add("rmi://" + host + ":" + port + "/" + PEER_SERVICE_NAME);
		}

		return urls;
	}

	private SessionCachePeerService lookupPeerService(String url) throws Exception {
		return (SessionCachePeerService) TimeoutNaming.lookup(url);
	}

	public void applyReplicatedPut(String sourceServerName, String cacheName, String key, Object value) {
		if (StringUtils.equals(localServerName, sourceServerName)) {
			return;
		}

		if (LOGIN_CAHCE_NAME.equals(cacheName)) {
			cacheLogin.put(key, (SessionVO) value);
		} else if (HTTP_CAHCE_NAME.equals(cacheName)) {
			httpLogin.put(key, (SessionVO) value);
		} else if (ADAPTER_CAHCE_NAME.equals(cacheName)) {
			cacheSocket.put(key, (SessionVO) value);
		} else if (TOPIC_CAHCE_NAME.equals(cacheName)) {
			cacheTopic.put(key, (EAIMessage) value);
		} else if (STORE_CAHCE_NAME.equals(cacheName)) {
			cacheStore.put(key, (CacheStoreObject) value);
		} else if (USERID_CAHCE_NAME.equals(cacheName)) {
			cacheConvertUserId.put(key, (String) value);
		} else if (TERMINAL_CAHCE_NAME.equals(cacheName)) {
			cacheTerminal.put(key, (TerminalVO) value);
		} else if (WEBSOCKER_CAHCE_NAME.equals(cacheName)) {
			cacheWebSocketTimeout.put(key, (SessionVO) value);
		} else if (ADAPTER_MASTER_CAHCE_NAME.equals(cacheName)) {
			evictMasterCache.put(key, (String) value);
		}
	}

	public void applyReplicatedRemove(String sourceServerName, String cacheName, String key) {
		if (StringUtils.equals(localServerName, sourceServerName)) {
			return;
		}

		if (LOGIN_CAHCE_NAME.equals(cacheName)) {
			cacheLogin.remove(key);
		} else if (HTTP_CAHCE_NAME.equals(cacheName)) {
			httpLogin.remove(key);
		} else if (ADAPTER_CAHCE_NAME.equals(cacheName)) {
			cacheSocket.remove(key);
		} else if (TOPIC_CAHCE_NAME.equals(cacheName)) {
			cacheTopic.remove(key);
		} else if (STORE_CAHCE_NAME.equals(cacheName)) {
			cacheStore.remove(key);
		} else if (USERID_CAHCE_NAME.equals(cacheName)) {
			cacheConvertUserId.remove(key);
		} else if (TERMINAL_CAHCE_NAME.equals(cacheName)) {
			cacheTerminal.remove(key);
		} else if (WEBSOCKER_CAHCE_NAME.equals(cacheName)) {
			cacheWebSocketTimeout.remove(key);
		} else if (ADAPTER_MASTER_CAHCE_NAME.equals(cacheName)) {
			evictMasterCache.remove(key);
		}
	}

	public Map<String, Object> getSnapshot(String cacheName) {
		if (LOGIN_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheLogin);
		} else if (HTTP_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(httpLogin);
		} else if (ADAPTER_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheSocket);
		} else if (TOPIC_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheTopic);
		} else if (STORE_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheStore);
		} else if (USERID_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheConvertUserId);
		} else if (TERMINAL_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheTerminal);
		} else if (WEBSOCKER_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(cacheWebSocketTimeout);
		} else if (ADAPTER_MASTER_CAHCE_NAME.equals(cacheName)) {
			return copySnapshot(evictMasterCache);
		}
		return Collections.emptyMap();
	}

	private <V> Map<String, Object> copySnapshot(Cache<String, V> cache) {
		Map<String, Object> snapshot = new LinkedHashMap<String, Object>();
		for (Cache.Entry<String, V> entry : cache) {
			snapshot.put(entry.getKey(), entry.getValue());
		}
		return snapshot;
	}

	// WebSocket Login 관련
	public SessionVO getLogin(String key) {
		try {
			return cacheLogin.get(key);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public void putLogin(String key, SessionVO value) {
		putLogin(key, value, null);
	}

	public void putLogin(String key, SessionVO value, SessionInfoVO sessionInfoVO) {
		if (logger.isWarn()) {
			logger.warn("Put session key - " + key + ", Session - " + value.toString());
		}
		cacheLogin.put(key, value);
		replicatePut(LOGIN_CAHCE_NAME, key, value);
		// terminal to userID 매핑 생성
		if (value != null && value.getTerminalId() != null) {
			cacheConvertUserId.put(value.getTerminalId(), key);
			replicatePut(USERID_CAHCE_NAME, value.getTerminalId(), key);
		}

		if (sessionInfoVO != null) {
			SessionStatusManager.getInstance().manageStatus(sessionInfoVO);
		} else {
			SessionStatusManager.getInstance().manageLoginStatus(key);
		}
	}

	public void removeLogin(String key) {
		SessionVO vo = getLogin(key);
		if (logger.isWarn()) {
			logger.warn("Remove websocket login session key - " + key);
		}
		// terminal to userID 매핑 제거
		if (vo != null && vo.getTerminalId() != null) {
			cacheConvertUserId.remove(vo.getTerminalId());
			replicateRemove(USERID_CAHCE_NAME, vo.getTerminalId());
		}
		cacheLogin.remove(key);
		replicateRemove(LOGIN_CAHCE_NAME, key);

		SessionStatusManager.getInstance().manageLoginStatus(key);
	}

	// terminalId 2 userId convert
	public String getConvertUserId(String key) {
		try {
			return cacheConvertUserId.get(key);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public SessionVO getHttpLogin(String key) {
		try {
			return httpLogin.get(key);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public void putHttpLogin(String key, SessionVO value) {
		logger.warn("Put session key - " + key + ", Session - " + value.toString());
		httpLogin.put(key, value);
		replicatePut(HTTP_CAHCE_NAME, key, value);
	}

	public void removeHTTPLogin(String key) {
		logger.warn("Remove http login session key - " + key);
		httpLogin.remove(key);
		replicateRemove(HTTP_CAHCE_NAME, key);
	}

	// Single Socket 관련
	public SessionVO getConnectionInfo(String key) {
		try {
			return cacheSocket.get(key);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public SessionVO getConnectionStatus(String adapterGroupName) {
		SessionVO sessionVo = null;
		try {
			sessionVo = getConnectionInfo(adapterGroupName);
			if (sessionVo != null) {
				String connectedInst = sessionVo.getLoginInstId();
				// 싱글어댑터 Start --------------------------->
//				EAIServerManager eaiServerManager = EAIServerManager.getInstance();
//				String localServerName = eaiServerManager.getLocalServerName();

				// 로컬서버가 연결시도 중인데 캐시에 자신의 인스턴스가 있을경우 삭제
				if (localServerName.equals(connectedInst)) {
					cacheSocket.remove(adapterGroupName);
					replicateRemove(ADAPTER_CAHCE_NAME, adapterGroupName);
					return null;
				}
				// 싱글어댑터 End <---------------------------

				// 케시에서 조회된 인스던스가 살았는지 확인 - 좀비캐시 삭제
				if (logger.isWarn()) {
					logger.warn("getConnectionInfo check primary server status - " + connectedInst);
				}
				boolean isAlive = HealthCheckManager.getInstance().getServerStatus(connectedInst);

				if (!isAlive) {
					if (logger.isWarn()) {
						logger.warn("getConnectionInfo check primary server is Not Alive, clear cache.");
					}
					cacheSocket.remove(adapterGroupName);
					replicateRemove(ADAPTER_CAHCE_NAME, adapterGroupName);
					return null;
				}
			}
			return sessionVo;
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public void putConnectionInfo(String key, SessionVO value) {
		if (logger.isWarn()) {
			logger.warn("Put socket session key - " + key + ", Session - " + value.toString());
		}
		cacheSocket.put(key, value);
		replicatePut(ADAPTER_CAHCE_NAME, key, value);
	}

	public void removeConnectionInfo(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove socket  session key - " + key);
		}
		cacheSocket.remove(key);
		replicateRemove(ADAPTER_CAHCE_NAME, key);
	}

	// Topic 관련
	public EAIMessage getTopic(String key) {
		try {
			return cacheTopic.get(key);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public void putTopic(String key, EAIMessage value) {
		if (logger.isWarn()) {
			logger.warn("Put Topic response - " + key + ", value - " + value.toString());
		}
		// topic은 listener가 바로 반응할 수 있어 먼저 원격 전파
		replicatePut(TOPIC_CAHCE_NAME, key, value);
		cacheTopic.put(key, value);
	}

	public void removeTopic(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove Topic response key - " + key);
		}
		cacheTopic.remove(key);
		replicateRemove(TOPIC_CAHCE_NAME, key);
	}

	@Override
	public String getCacheStore(String key) {
		try {
			CacheStoreObject object = cacheStore.get(key);
			if (object == null) {
				return null;
			}
			if (object.isExpired()) {
				if (logger.isWarn())
					logger.warn("getCacheStore expired key [" + key + "]");
				cacheStore.remove(key);
				replicateRemove(STORE_CAHCE_NAME, key);
				return null;
			}
			return object.getMessage();
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	@Override
	public void putCacheStore(String key, String value) {
		putCacheStore(key, value, cacheStoreDurationSecs);
	}

	@Override
	public void putCacheStore(String key, String value, int ttlSecs) {
		if (logger.isWarn()) {
			logger.warn("Put cacheStore key[" + key + "], value - " + value);
		}
		CacheStoreObject object = new CacheStoreObject(value,
				System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(ttlSecs));
		cacheStore.put(key, object);
		replicatePut(STORE_CAHCE_NAME, key, object);
	}

	@Override
	public void removeCacheStore(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove cacheStore key - " + key);
		}
		cacheStore.remove(key);
		replicateRemove(STORE_CAHCE_NAME, key);
	}

	public TerminalVO getTerminal(String key) {
		try {
			return cacheTerminal.get(key);
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	public void putTerminal(String key, TerminalVO value, TerminalInfoVO terminalInfoVO) {
		if (logger.isWarn()) {
			logger.warn("Put terminal key - " + key + ", Terminal - " + value.toString());
		}
		cacheTerminal.put(key, value);
		replicatePut(TERMINAL_CAHCE_NAME, key, value);

		if (terminalInfoVO != null && EAIDBLogControl.isEnable()) {
			try {
				TerminalInfoDAO dao = ApplicationContextProvider.getContext().getBean(TerminalInfoDAO.class);
				dao.upsertTerminalInfo(terminalInfoVO);
			} catch (Exception e) {
				logger.error(" insert Terminal DB ERROR. - " + e.getMessage(), e);
				String message = e.getMessage();
				if ("ConnectionError".equals(message) || StringUtils.contains(message, "JDBCConnectionException")) {
					EAIDBLogControl.setEnable(false);
				}
			}
		} else if (terminalInfoVO != null) {
			logger.error("DB 장애로 업데이트 미수행 - " + value.toString());
		}
	}

	public void removeTerminal(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove socket teminal session key - " + key);
		}
		cacheTerminal.remove(key);
		replicateRemove(TERMINAL_CAHCE_NAME, key);

		if (EAIDBLogControl.isEnable()) {
			try {
				TerminalInfoDAO dao = ApplicationContextProvider.getContext().getBean(TerminalInfoDAO.class);
				TerminalInfoVO terminalInfoVO = new TerminalInfoVO(key);
				terminalInfoVO.setSocSessionStatus(TerminalInfoVO.Status.inactive);
				dao.upsertTerminalInfo(terminalInfoVO);
			} catch (Exception e) {
				logger.error(" insert Terminal DB ERROR. - " + key, e);
				String message = e.getMessage();
				if ("ConnectionError".equals(message) || StringUtils.contains(message, "JDBCConnectionException")) {
					EAIDBLogControl.setEnable(false);
				}
			}
		} else {
			logger.error(" DB 장애로 인해 업데이트 미수행 - " + key);
		}
	}

	private CacheInfoVO convert(String cacheName, Cache<String, ?> cache) {
		CacheInfoVO v = new CacheInfoVO();
		v.setName(cacheName);
		v.setSize(sizeOf(cache));
		v.setTimeToLive(ttlMillisRegistry.get(cacheName) == null ? 0L : ttlMillisRegistry.get(cacheName));
		v.setKeys(keysOf(cache));
		return v;
	}

	public CacheInfoVO getLoginCache() {
		return convert(LOGIN_CAHCE_NAME, cacheLogin);
	}

	public CacheInfoVO getHttpLoginCache() {
		return convert(HTTP_CAHCE_NAME, httpLogin);
	}

	public CacheInfoVO getEvictMasterCache() {
		return convert(ADAPTER_MASTER_CAHCE_NAME, evictMasterCache);
	}

	public CacheInfoVO getTerminalCache() {
		return convert(TERMINAL_CAHCE_NAME, cacheTerminal);
	}

	public CacheInfoVO getConvertUserIdCache() {
		return convert(USERID_CAHCE_NAME, cacheConvertUserId);
	}

	public CacheInfoVO getSocketCache() {
		return convert(ADAPTER_CAHCE_NAME, cacheSocket);
	}

	public CacheInfoVO getTopicCache() {
		return convert(TOPIC_CAHCE_NAME, cacheTopic);
	}

	@Override
	public void putWebSocketTimeout(String key, SessionVO value) {
		cacheWebSocketTimeout.put(key, value);
		replicatePut(WEBSOCKER_CAHCE_NAME, key, value);
	}

	@Override
	public void removeWebSocketTimeout(String key) {
		cacheWebSocketTimeout.remove(key);
		replicateRemove(WEBSOCKER_CAHCE_NAME, key);
	}

	public String getMasterInstId() {
		return evictMasterCache.get(MASTER_KEY);
	}

	public void closeManager() {
		if (expireThread != null) {
			expireThread.interrupt();
			expireThread = null;
		}
		try {
			if (localPeerServiceUrl != null) {
				TimeoutNaming.unbind(localPeerServiceUrl);
			}
		} catch (Exception e) {
			logger.warn(logPrefix + " unbind peer service error", e);
		}
		try {
			if (peerService != null) {
				UnicastRemoteObject.unexportObject(peerService, true);
				peerService = null;
			}
		} catch (Exception e) {
			logger.warn(logPrefix + " unexport peer service error", e);
		}

		bootstrapExecutor.shutdownNow();

		if (manager != null) {
			manager.close();
		}
	}

	@Override
	public String getCacheStatus() {
		StringBuilder sb = new StringBuilder();
		sb.append("<Caches type=\"Ehcache\">").append("\n");

		for (Map.Entry<String, Cache<String, ?>> entry : cacheRegistry.entrySet()) {
			sb.append("<Cache name=\"").append(entry.getKey()).append("\" Size=\"").append(sizeOf(entry.getValue()))
					.append("\"/>\n");
		}

		sb.append("</Caches>");
		return sb.toString();
	}
}
