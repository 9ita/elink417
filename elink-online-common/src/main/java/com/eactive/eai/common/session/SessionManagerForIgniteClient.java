package com.eactive.eai.common.session;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import javax.cache.Cache;
import javax.cache.expiry.Duration;
import javax.cache.expiry.ExpiryPolicy;
import javax.cache.expiry.ModifiedExpiryPolicy;
import javax.cache.expiry.TouchedExpiryPolicy;

import org.apache.commons.lang3.math.NumberUtils;
import org.apache.ignite.Ignition;
import org.apache.ignite.cache.CacheAtomicityMode;
import org.apache.ignite.cache.CacheMode;
import org.apache.ignite.cache.CacheWriteSynchronizationMode;
import org.apache.ignite.cache.query.ContinuousQuery;
import org.apache.ignite.cache.query.QueryCursor;
import org.apache.ignite.cache.query.ScanQuery;
import org.apache.ignite.client.ClientCache;
import org.apache.ignite.client.ClientCacheConfiguration;
import org.apache.ignite.client.ClientException;
import org.apache.ignite.client.IgniteClient;
import org.apache.ignite.configuration.ClientConfiguration;

import com.eactive.eai.common.logger.EAIDBLogControl;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.sessioninfo.TerminalInfoDAO;
import com.eactive.eai.common.sessioninfo.TerminalInfoVO;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.worker.Future;
import com.eactive.eai.common.worker.ResponseMap;
import com.eactive.eai.util.HealthCheckManager;
import com.openbanking.eai.common.token.AccessTokenVO;

/** 2025. 03. 19. seonuk-bang
 * Ignite Server Cluster 를 외부에 구성하고 Online 을 ThinClient 로 접속하게 하는 옵션 <br>
 * <br>
 *
 * [필수 정보]<br>
 * Server Node EndPoint List 를 Property 에 등록할 것<br>
 * <br>
 * 예) key: client_config_server_addresses / value: elink-ig-server-1.io:10800,elink-ig-server-2.io:10800,elink-ig-server-3.io:10800<br>
 * <br>
 *
 * [특징]<br>
 * Thin Client 설정 시 Ignite Topology 에 포함되지 않게 되므로, Ignite Server 재기동 시 에서 일어나는 상황에서 분리할 수 있음<br>
 * (Ignite Partition Map Exchange, Grid Compute Locking, Split Brain, Node Full GC 등 과 같은 server-side 이슈에서 분리 가능)<br>
 * Event 를 Continuous Query API 를 통해서 등록하며, 등록된 Node 와의 Disconnect 시 명시적 재연결을 통해 지속적 Cache 사용 가능<br>
 * <br>
 *
 * [해결]<br>
 * 1) 연결장비 이상 등으로 인한 Network Packet Drop 발생 이후 다시 정상복구 되었을 때, 엔진 재기동 없이 정상거래<br>
 * 2) 1번 상황 정상복구 이후에, Sync-Async 거래 및 로그인 정상거래<br>
 * 3) Server Cluster Node 중 일부 장애 시, 살아있는 Node 를 통해 정상 거래<br>
 * 4) 특정 Client 와 Server Node 가 장애를 겪고 있을 시, 다른 Client 는 정상 거래<br>
 * 5) EAI, MCI, FEP 등 성격이 다른 Online Engine 가 하나의 ServerCluster 를 사용시, Cache 분리 (Cache Grouping 이 없기에 CacheName prefix 로 분리함)<br>
 * <br>
 *
 * [미해결과제]<br>
 * 1) 시나리오: WebSocket Instance - Ignite Server Node 간 통신장애로 인한 로그아웃 거래 미송신 가능<br>
 * 상세: WebSocket Instance 가 Polling 시 Cache 업데이트 (수명연장) 실패한다.<br>
 * Expire 도달 시 Event 를 통해 WebSocket Instance 로부터 로그아웃 거래가 송신되어야 한다.<br>
 * 하지만, WebSocket Instance - Ignite Server Node 통신장애로 인해 Expire Event 수신하지 못함. (Event 유실)<br>
 * 계정계로 로그아웃 거래를 올릴 수 없게 됨. 이 경우 계정계에서 수동으로 해당사용자 Session 을 없애야 한다<br>
 *
 */
public class SessionManagerForIgniteClient extends SessionManager {

    public static final String CACHE_GROUP_PREFIX = System.getProperty("eai.systemtype", "DEFAULT") + "_";

    // evictMaster Instance - single socket 관련
    private ClientCache<String, String> evictMasterCache = null;
    // Socket Session cache 정보
    private ClientCache<String, SessionVO> cacheSocket = null;
    // SyncAsync Type 거래 매핑을 위한 Topic 용 cache 정보
    private ClientCache<String, EAIMessage> cacheTopic = null;
    // 비동기 거래 복원용
    private ClientCache<String, CacheStoreObject> cacheStore = null;
    // webSocket Login cache 정보
    private ClientCache<String, SessionVO> cacheLogin = null; // key = loginId
    private ClientCache<String, String> cacheConvertUserId = null; // 단말ID 를 userID로 변경
    // HTTP Polling 에 대한 timeout 관리용
    private ClientCache<String, SessionVO> httpLogin = null; // key == uuid
    // Terminal용 cache 정보 ATM, 무인공과금
    private ClientCache<String, TerminalVO> cacheTerminal = null;
    // HTTP Login 후 WebSocket Connection 일정 시간동안 없을시 Expired되며 자동 로그아웃 발생
    private ClientCache<String, SessionVO> cacheWebSocketTimeout = null;
    // Outbound 기관 토큰 캐시
 	private static ClientCache<String, AccessTokenVO> cacheOutboundToken = null;

    private IgniteClient igniteClient;

    private String localServerName = null;

    private final String logPrefix = this.getClass().getName();

    private int cacheStoreDurationSecs = 60;

    public void init(int communicationPort, int discoveryPort) {
        PropManager pManager = PropManager.getInstance();
        Properties prpty = pManager.getProperties(SessionManager.SESSION_MANAGER_GROUPNAME);

        String serverAddresses = prpty.getProperty(SessionManager.CLIENT_CONFIG_SERVER_ADDRESSES);
        ClientConfiguration config = new ClientConfiguration();
        if (serverAddresses.contains(",")) {
            config.setAddresses(serverAddresses.split(","));
        } else {
            config.setAddresses(serverAddresses);
        }

        // 하트비트 설정
        config.setHeartbeatEnabled(true);
        config.setHeartbeatInterval(2_000);

        // Server Cluster 접속 및 접속 재시도 설정
        config.setReconnectThrottlingPeriod(30_000); // 접속 재시도 간격
        config.setReconnectThrottlingRetries(10); // 접속 총 재시도 횟수

        // Cache get, put 등 단건 통신 설정
        config.setTimeout(15_000); // 단건 통신 타임아웃
        config.setRetryLimit(40); // 단건 통신 총 재시도 횟수 (10분)

        // Start a node.
        if (logger.isWarn()) {
            logger.warn(">> Ignition.starting...");
        }
        this.igniteClient = Ignition.startClient(config);

        if (logger.isWarn()) {
            logger.warn(">> Ignition.started.");
        }

        int topicTimeout = propProcessing(prpty.getProperty(SessionManager.CACHE_TOPIC_DURATION), 60, 1, 300, false);
        int topicMaxSize = propProcessing(prpty.getProperty(SessionManager.TOPIC_MAXSZIE), 10000, 1000, 500000, false);
        int cacheStoreMaxSize = propProcessing(prpty.getProperty(SessionManager.CAHCE_STORE_MAXSIZE), 10000, 100, 500000, false);
        int rebalanceDelayTime = propProcessing(prpty.getProperty(SessionManager.CACHE_REBALANCE_DELAY), 120, 5, 3000, false);
        int cacheStoreDurationSecs = propProcessing(prpty.getProperty(SessionManager.CACHE_STORE_DURATION), 60, 5, 300, false);
        int sessionTimeout = propProcessing(prpty.getProperty(SessionManager.SESSION_MANAGER_SESSION_TIMEOUT), 60, 5, 3000, false);
        int webSocketTimeout = propProcessing(SessionManager.SESSION_MANAGER_WEBSOCKET_TIMEOUT, 60, 3, 3000, false);

        this.localServerName = EAIServerManager.getInstance().getLocalServerName();

        logger.info(">> cache init");
        // Default
        this.evictMasterCache = igniteClient.getOrCreateCache(initCache(ADAPTER_MASTER_CAHCE_NAME, 0, rebalanceDelayTime, false));
        this.cacheSocket = igniteClient.getOrCreateCache(initCache(ADAPTER_CAHCE_NAME, 0, rebalanceDelayTime, false));
        this.cacheTopic = igniteClient.getOrCreateCache(initCache(TOPIC_CAHCE_NAME, topicTimeout, rebalanceDelayTime, false));
        this.cacheStore = igniteClient.getOrCreateCache(initCache(STORE_CAHCE_NAME, cacheStoreDurationSecs, rebalanceDelayTime, false));
        this.cacheOutboundToken = igniteClient.getOrCreateCache(initCache(OUTBOUND_TOKEN_CAHCE_NAME, 0, rebalanceDelayTime, false));

        // for MCI
        this.cacheLogin = igniteClient.getOrCreateCache(initCache(LOGIN_CAHCE_NAME, sessionTimeout, rebalanceDelayTime, false));
        this.httpLogin = igniteClient.getOrCreateCache(initCache(HTTP_CAHCE_NAME, sessionTimeout, rebalanceDelayTime, false));
        this.cacheConvertUserId = igniteClient.getOrCreateCache(initCache(USERID_CAHCE_NAME, sessionTimeout, rebalanceDelayTime, false));
        this.cacheWebSocketTimeout = igniteClient.getOrCreateCache(initCache(WEBSOCKER_CAHCE_NAME, webSocketTimeout, rebalanceDelayTime, false));
        this.cacheTerminal = igniteClient.getOrCreateCache(initCache(TERMINAL_CAHCE_NAME, sessionTimeout, rebalanceDelayTime, false));

        logger.info(">> add localListener");
        ContinuousQuery<String, SessionVO> queryIncludeExpire = new ContinuousQuery<>();
        queryIncludeExpire.setIncludeExpired(true);
        queryIncludeExpire.setLocalListener(new IgniteEventClient<>());

        this.cacheLogin.query(queryIncludeExpire, (reason) -> SessionManager.getInstance().init(communicationPort, discoveryPort));
        this.httpLogin.query(queryIncludeExpire, (reason) -> SessionManager.getInstance().init(communicationPort, discoveryPort));
        this.cacheWebSocketTimeout.query(queryIncludeExpire, (reason) -> SessionManager.getInstance().init(communicationPort, discoveryPort));

        ContinuousQuery<String, EAIMessage> queryExcludeExpire = new ContinuousQuery<>();
        queryExcludeExpire.setIncludeExpired(false);
        queryExcludeExpire.setLocalListener(new IgniteEventClient<>());

        // Topic 은 Expire Event 필요없음
        this.cacheTopic.query(queryExcludeExpire, (reason) -> SessionManager.getInstance().init(communicationPort, discoveryPort));
    }

    private ClientCacheConfiguration initCache(String cacheName, int expiryDurationSecs, int rebalanceDelayTime, boolean useCacheWriteModeAsync) {

        // ex) EAI_cacheName
        cacheName = CACHE_GROUP_PREFIX + cacheName;

        if (logger.isDebug()) {
            logger.debug(logPrefix + " create " + cacheName + " cache expiryDurationSecs=" + expiryDurationSecs);
        }

        ClientCacheConfiguration cacheConfig = new ClientCacheConfiguration();
        cacheConfig.setName(cacheName);

        PropManager pManager = PropManager.getInstance();
        String type = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, "TYPE", "PARTITIONED");

        if ("PARTITIONED".equals(type)) {
            // REPLICATED,PARTITIONED(default)
            cacheConfig.setCacheMode(CacheMode.PARTITIONED);

            // ATOMIC,TRANSACTIONAL
            cacheConfig.setAtomicityMode(CacheAtomicityMode.ATOMIC);

            // Set the number of backups (replicas) for each partition : default(0)
            cacheConfig.setBackups(1);
            // Enable reading from backups to improve read consistency : default(true)
            cacheConfig.setReadFromBackup(true);

            // FULL_SYNC/FULL_ASYNC/PRIMARY_SYNC(default)
            if (useCacheWriteModeAsync) {
                cacheConfig.setWriteSynchronizationMode(CacheWriteSynchronizationMode.FULL_ASYNC);
            } else {
                cacheConfig.setWriteSynchronizationMode(CacheWriteSynchronizationMode.PRIMARY_SYNC);
            }
            cacheConfig.setRebalanceDelay(rebalanceDelayTime * 1000L);
            cacheConfig.setRebalanceTimeout(60 * 1000L); // default 10_000L
            cacheConfig.setRebalanceThrottle(500L); // default 0
        } else {
            // REPLICATED,PARTITIONED(default)
            cacheConfig.setCacheMode(CacheMode.REPLICATED);

            // ATOMIC,TRANSACTIONAL
            cacheConfig.setAtomicityMode(CacheAtomicityMode.ATOMIC);

            // FULL_SYNC/FULL_ASYNC/PRIMARY_SYNC(default)
            if (useCacheWriteModeAsync) {
                cacheConfig.setWriteSynchronizationMode(CacheWriteSynchronizationMode.FULL_ASYNC);
            } else {
                cacheConfig.setWriteSynchronizationMode(CacheWriteSynchronizationMode.FULL_SYNC);
            }

        }

        if (expiryDurationSecs > 0) {
            cacheConfig.setExpiryPolicy(new ModifiedExpiryPolicy(new Duration(TimeUnit.SECONDS, expiryDurationSecs)));
        } else {
            cacheConfig.setExpiryPolicy(new ModifiedExpiryPolicy(Duration.ETERNAL));
        }

        return cacheConfig;
    }


    // WebSocket Login 관련
    public SessionVO getLogin(String key) {
        return errorHandleProxy(() -> cacheLogin.get(key));
    }

    public void putLogin(String key, SessionVO value) {
        logger.info("Put session key - " + key + ", Session - " + value.toString());
        errorHandleProxy(() -> cacheLogin.put(key, value));
        // terminal to userID 매핑 생성
        if (value != null && value.getTerminalId() != null) {
            errorHandleProxy(() -> cacheConvertUserId.put(value.getTerminalId(), key));
        }
    }

    public void removeLogin(String key) {
        SessionVO vo = getLogin(key);
        // terminal to userID 매핑 제거
        if (vo != null && vo.getTerminalId() != null) {
            errorHandleProxy(() -> cacheConvertUserId.remove(vo.getTerminalId()));
        }
        errorHandleProxy(() -> cacheLogin.remove(key));
    }

    // terminalId 2 userId convert
    public String getConvertUserId(String key) {
        return errorHandleProxy(() -> cacheConvertUserId.get(key));
    }

    public SessionVO getHttpLogin(String key) {
        return errorHandleProxy(() -> httpLogin.get(key));
    }

    public void putHttpLogin(String key, SessionVO value) {
        logger.info("Put session key - " + key + ", Session - " + value.toString());
        errorHandleProxy(() -> httpLogin.put(key, value));
    }

    public void removeHTTPLogin(String key) {
        logger.info("Remove http login session key - " + key);
        errorHandleProxy(() -> httpLogin.remove(key));
    }

    // Single Socket 관련
    public SessionVO getConnectionInfo(String key) {
        return errorHandleProxy(() -> cacheSocket.get(key));
    }

    public SessionVO getConnectionStatus(String adapterGroupName) {
        SessionVO sessionVo = null;
        try {
            sessionVo = getConnectionInfo(adapterGroupName);

            if (sessionVo != null) {
                String connectedInst = sessionVo.getLoginInstId();
                // 로컬서버가 연결시도 중인데 캐시에 자신의 인스던스가 있을경우 삭제
                if (localServerName.equals(connectedInst)) {
                    errorHandleProxy(() -> cacheSocket.remove(adapterGroupName));
                    return null;
                }

                // 캐시에서 조회된 인스턴스가 살았는지 확인 - 좀비캐시 삭제
                if (logger.isWarn()) {
                    logger.warn("getConnectionInfo check primary server status - " + connectedInst);
                }
                boolean isAlive = HealthCheckManager.getInstance().getServerStatus(connectedInst);

                if (!isAlive) {
                    if (logger.isWarn()) {
                        logger.warn("getConnectionInfo check primary server is Not Alive, clear cache.");
                    }
                    errorHandleProxy(() -> cacheSocket.remove(adapterGroupName));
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
        logger.info("Put socket session key - " + key + ", Session - " + value.toString());
        errorHandleProxy(() -> cacheSocket.put(key, value));
    }

    public void removeConnectionInfo(String key) {
        logger.info("Remove socket  session key - " + key);
        errorHandleProxy(() -> cacheSocket.remove(key));
    }

    // Topic 관련
    public EAIMessage getTopic(String key) {
        return errorHandleProxy(() -> cacheTopic.get(key));
    }

    public void putTopic(String key, EAIMessage value) {
        logger.info("Put Topic response - " + key + ", value - " + value.toString());

        // local event인 경우 ignite skip
        Future future = ResponseMap.getInstance().get(key);
        if (future != null) {
            if (logger.isDebug()) {
                logger.debug("PutTopic] local [" + key + "] put to Future");
            }
            future.getSlot().put(value);
            return;
        }
        // remote Event
        if (logger.isDebug()) {
            logger.debug("PutTopic] remote [" + key + "] put to Future");
        }
        int retry = 3;
        while (!errorHandleProxy(() -> cacheTopic.putIfAbsent(key, value)) && retry > 0) {
            retry--;
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                if (logger.isDebug()) {
                    logger.debug("PutTopic] sleep Fail");
                }
            }
            if (logger.isDebug()) {
                logger.debug("PutTopic] remote retry [" + key + "] put to Future");
            }
        }
        ;
        //removeTopic(key);
    }

    public void removeTopic(String key) {
        logger.info("Remove Topic response key - " + key);
        errorHandleProxy(() -> cacheTopic.remove(key));
    }

    // cacheStore 관련
    public String getCacheStore(String key) {
        try {
            // Important : get 힌 후 바로 remove 하므로, 객체를 생성해서 return 해야 함.
//			String message = cacheStore.get(key);
            CacheStoreObject object = errorHandleProxy(() -> cacheStore.get(key));
            if (object.isExpired()) {
                logger.info("getCacheStore expired key [" + key + "]");
                errorHandleProxy(() -> cacheStore.remove(key));
                return null;
            } else {
                return object.getMessage();
            }
        } catch (Exception e) {
            logger.error("getTopic null key [" + key + "]", e);
            return null;
        }
    }

    @Override
    public void putCacheStore(String key, String value, int ttlSecs) {
        logger.info("Put CacheStore key [" + key + "], value - " + value);
        CacheStoreObject object = new CacheStoreObject(value, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(ttlSecs));
        errorHandleProxy(() -> cacheStore.put(key, object));
    }

    @Override
    public void putCacheStore(String key, String value) {
        putCacheStore(key, value, cacheStoreDurationSecs);
    }

    public void removeCacheStore(String key) {
        logger.info("Remove CacheStore key [" + key + "]");
        errorHandleProxy(() -> cacheStore.remove(key));
    }

    // Terminal
    public TerminalVO getTerminal(String key) {
        return errorHandleProxy(() -> cacheTerminal.get(key));
    }

    public void putTerminal(String key, TerminalVO value, TerminalInfoVO terminalInfoVO) {
        if (logger.isWarn()) {
            logger.warn("Put terminal key - " + key + ", Terminal - " + value.toString());
        }
        cacheTerminal.put(key, value);
        if (terminalInfoVO != null && EAIDBLogControl.isEnable()) {
            try {
                TerminalInfoDAO dao = ApplicationContextProvider.getContext().getBean(TerminalInfoDAO.class);
                dao.upsertTerminalInfo(terminalInfoVO);
            } catch (Exception e) {
                logger.error(" insert Terminal DB ERROR. - " + e.getMessage(), e);
            }
        } else if (terminalInfoVO != null) {
            logger.error("DB 장애로 업데이트 미수행 - " + value.toString());
        }
    }

    public void removeTerminal(String key) {
        logger.info("Remove socket teminal session key - " + key);
        try {
            // 서버다운시 org.apache.ignite.internal.processors.cache.CacheStoppedException 발생
            errorHandleProxy(() -> cacheTerminal.remove(key));

        } catch (Exception e) {
            logger.error(" cacheTerminal remove error. - " + key, e);
        }
        if (EAIDBLogControl.isEnable()) {
            try {
                TerminalInfoDAO dao = ApplicationContextProvider.getContext().getBean(TerminalInfoDAO.class);
                TerminalInfoVO terminalInfoVO = new TerminalInfoVO(key);
                terminalInfoVO.setSocSessionStatus(TerminalInfoVO.Status.inactive);
                dao.upsertTerminalInfo(terminalInfoVO);
            } catch (Exception e) {
                logger.error(" insert Terminal DB ERROR. - " + key, e);
            }
        } else {
            logger.error(" DB 장애로 인해 업데이트 미수행 - " + key);
        }
    }

    @SuppressWarnings("rawtypes")
    private CacheInfoVO convert(ClientCache cache) {
        CacheInfoVO v = new CacheInfoVO();
        long timeToLive = 0;
        ClientCacheConfiguration cf = cache.getConfiguration();
        ExpiryPolicy expiryPolicy = cf.getExpiryPolicy();
        if (expiryPolicy instanceof TouchedExpiryPolicy) {
            TouchedExpiryPolicy cep = (TouchedExpiryPolicy) expiryPolicy;
            Duration dur = cep.getExpiryForCreation();
            timeToLive = dur.getTimeUnit().toMillis(dur.getDurationAmount());
        }
        v.setTimeToLive(timeToLive);
        v.setName(cache.getName());

        List<String> keys = new ArrayList<>();
        QueryCursor<Cache.Entry<String, SessionVO>> cursor = cache.query(new ScanQuery<>());
        cursor.forEach(entry -> keys.add(entry.getKey()));
        v.setKeys(keys);
        v.setSize(keys.size());
        return v;
    }

    public CacheInfoVO getLoginCache() {
        return convert(cacheLogin);
    }

    public CacheInfoVO getHttpLoginCache() {
        return convert(httpLogin);
    }

    public CacheInfoVO getEvictMasterCache() {
        return convert(evictMasterCache);
    }

    public CacheInfoVO getTerminalCache() {
        return convert(cacheTerminal);
    }

    public CacheInfoVO getConvertUserIdCache() {
        return convert(cacheConvertUserId);
    }

    public CacheInfoVO getSocketCache() {
        return convert(cacheSocket);
    }

    public CacheInfoVO getTopicCache() {
        return convert(cacheTopic);
    }

    @Override
    public void putWebSocketTimeout(String key, SessionVO value) {
        errorHandleProxy(() -> cacheWebSocketTimeout.put(key, value));
    }

    @Override
    public void removeWebSocketTimeout(String key) {
        errorHandleProxy(() -> cacheWebSocketTimeout.remove(key));
    }

    public String getMasterInstId() {
        try {
            return errorHandleProxy(() -> evictMasterCache.get(MASTER_KEY));
        } catch (Exception e) {
            logger.error("getMasterInstId null key=" + MASTER_KEY, e);
            return null;
        }
    }

    public void closeManager() {
        igniteClient.close();
    }

    @Override
    public String getCacheStatus() {
        // CacheMetric 의 수집은 Server Cluster 에 직접 구현 & 요청 해야함.
        throw new UnsupportedOperationException("ThinClientMode 에서는 지원하지 않습니다.");
    }

    private int propProcessing(String value, int defaultValue, int min, int max, boolean enableNegative) {

        int result = NumberUtils.toInt(value, defaultValue);

        if (enableNegative) {
            if (result < min) {
                result = min;
            } else if (result > max) {
                result = max;
            }
            return result;
        } else {
            if (result < 0) {
                result = defaultValue;
            } else if (result < min) {
                result = min;
            } else if (result > max) {
                result = max;
            }
            return result;
        }
    }

    private void errorHandleProxy(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            if (e instanceof ClientException) {
                SessionManager.getInstance().init(0, 0);
            }
            throw new RuntimeException(e);
        }
    }

    private <T> T errorHandleProxy(Callable<T> task) {
        try {
            return task.call();
        } catch (Exception e) {
            if (e instanceof ClientException) {
                SessionManager.getInstance().init(0, 0);
            }
            throw new RuntimeException(e);
        }
    }

	@Override
	public AccessTokenVO getOutboundToken(String key) {
		return errorHandleProxy(() -> cacheOutboundToken.get(key));
	}

	@Override
	public void putOutboundToken(String key, AccessTokenVO value) {
		logger.info("Put cacheOutboundToken - " + key + ", AccessTokenVO - " + value.toString());
		errorHandleProxy(() -> cacheOutboundToken.put(key, value));
	}

	@Override
	public void removeOutboundToken(String key) {
		logger.info("Remove cacheOutboundToken - " + key);
		errorHandleProxy(() -> cacheOutboundToken.remove(key));
	}
}
