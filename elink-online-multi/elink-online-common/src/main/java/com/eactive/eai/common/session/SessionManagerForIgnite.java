package com.eactive.eai.common.session;

import ch.qos.logback.classic.Level;
import com.eactive.eai.common.logger.EAIDBLogControl;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.session.ipfinder.IpFinderFactory;
import com.eactive.eai.common.session.segmentation.CustomSegmentationFactory;
import com.eactive.eai.common.sessioninfo.TerminalInfoDAO;
import com.eactive.eai.common.sessioninfo.TerminalInfoVO;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.LogKeys;
import com.eactive.eai.common.worker.Future;
import com.eactive.eai.common.worker.ResponseMap;
import com.eactive.eai.util.HealthCheckManager;
import org.apache.commons.lang3.StringUtils;
import org.apache.ignite.*;
import org.apache.ignite.cache.CacheAtomicityMode;
import org.apache.ignite.cache.CacheMetrics;
import org.apache.ignite.cache.CacheMode;
import org.apache.ignite.cache.CacheWriteSynchronizationMode;
import org.apache.ignite.cache.eviction.lru.LruEvictionPolicy;
import org.apache.ignite.cache.query.QueryCursor;
import org.apache.ignite.cache.query.ScanQuery;
import org.apache.ignite.cluster.ClusterNode;
import org.apache.ignite.configuration.*;
import org.apache.ignite.events.CacheEvent;
import org.apache.ignite.events.EventType;
import org.apache.ignite.lang.IgnitePredicate;
import org.apache.ignite.logger.slf4j.Slf4jLogger;
import org.apache.ignite.plugin.segmentation.SegmentationPolicy;
import org.apache.ignite.plugin.segmentation.SegmentationResolver;
import org.apache.ignite.spi.communication.tcp.TcpCommunicationSpi;
import org.apache.ignite.spi.discovery.tcp.TcpDiscoverySpi;
import org.apache.ignite.spi.discovery.tcp.ipfinder.TcpDiscoveryIpFinderAdapter;
import org.apache.ignite.spi.metric.jmx.JmxMetricExporterSpi;
import org.apache.ignite.internal.IgniteEx;
import org.apache.ignite.internal.managers.discovery.GridDiscoveryManager;

import javax.cache.Cache;
import javax.cache.configuration.Factory;
import javax.cache.expiry.Duration;
import javax.cache.expiry.ModifiedExpiryPolicy;
import javax.cache.expiry.TouchedExpiryPolicy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

// use Ignite
//------------------------------------------------------------------------------------
// Important : 
// Persistence 를 사용할 경우, 일부서버 다운시 에러가 발생하므로 사용하지 않도록 한다. 
// 에러내용 : Failed to execute the cache operation 
// (all partition owners have left the grid, partition data has been lost) 
  //------------------------------------------------------------------------------------
public class SessionManagerForIgnite extends SessionManager {
	// evictMaster Instance - single socket 관련
	private static IgniteCache<String, String> evictMasterCache = null;
	// Socket Session cache 정보
	private static IgniteCache<String, SessionVO> cacheSocket = null;
	// SyncAsync Type 거래 매핑을 위한 Topic 용 cache 정보
	private static IgniteCache<String, EAIMessage> cacheTopic = null;
	// 비동기 거래 복원용
	private static IgniteCache<String, CacheStoreObject> cacheStore = null;
	
	// webSocket Login cache 정보
	private static IgniteCache<String, SessionVO> cacheLogin = null; // key = loginId
	private static IgniteCache<String, String> cacheConvertUserId = null; // 단말ID 를 userID로 변경
	// HTTP Polling 에 대한 timeout 관리용
	private static IgniteCache<String, SessionVO> httpLogin = null; // key == uuid
	// Terminal용 cache 정보 ATM, 무인공과금
	private static IgniteCache<String, TerminalVO> cacheTerminal = null;
	// HTTP Login 후 WebSocket Connection 일정 시간동안 없을시 Expired되며 자동 로그아웃 발생
	private static IgniteCache<String, SessionVO> cacheWebSocketTimeout = null;

	private static Ignite manager = null;

	String localServerName = null;

	private final String logPrefix = this.getClass().getName();

	private boolean useMulticast = false;
	
	private IgnitePredicate<CacheEvent> localListener = null;
	private IgnitePredicate<CacheEvent> cacheStopListener = null;
	
	private int cacheStoreDurationSecs = 60;
	private int rebalanceDelayTime = 120;

	private long  connectionRecoveryTimeout = 60_000L;
	private int  reconnectCount = 10;

	private ConcurrentHashMap<String, CacheConfiguration> cacheConfig = new ConcurrentHashMap<>();
	
	public void init(int communicationPort, int discoveryPort) {
		int topicTimeout = 60;
		int topicMaxSize = 10000;
		int cacheStoreMaxSize = 10000;
		
		PropManager pManager = PropManager.getInstance();
		Properties prpty = pManager.getProperties(SessionManager.SESSION_MANAGER_GROUPNAME);
		// 224.0.1.0 ~ 239.255.255.255
		String mltIp = "230.0.0.1";
		
		String workingDirectory = null;
		
		int iPort = 4443;
		int sessionTimeout = 60;
		
		int webSocketTimeout = 60;

		boolean isCustomSegmentation  = false;

		EAIServerManager eaiServerManager = EAIServerManager.getInstance();
		localServerName = eaiServerManager.getLocalServerName();

		EAIServerVO eaiServerVo = eaiServerManager.getEAIServer(localServerName);

		if (prpty != null) {
			workingDirectory = prpty.getProperty(SessionManager.CACHE_WORKING_DIR);

			if (logger.isWarn()) {
				logger.warn(">> CACHE_WORKING_DIR = " + workingDirectory);
			}
			
			mltIp = prpty.getProperty(SessionManager.SESSION_MANAGER_MULTI_GROUP_IP);

			String sPort = prpty.getProperty(SessionManager.SESSION_MANAGER_MULTI_GROUP_PORT);
			if (sPort != null) {
				try {
					iPort = Integer.parseInt(sPort);
				} catch (NumberFormatException ex) {
					iPort = 4443;
				}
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
			String storeMax = prpty.getProperty(SessionManager.CAHCE_STORE_MAXSIZE);
			if (storeMax != null) {
				try {
					cacheStoreMaxSize = Integer.parseInt(storeMax);
					if (cacheStoreMaxSize < 0)
						cacheStoreMaxSize = 10000;
				} catch (NumberFormatException ex) {
					cacheStoreMaxSize = 10000;
				}
			}
			String rebalanceDelay = prpty.getProperty(SessionManager.CACHE_REBALANCE_DELAY);
			if (storeMax != null) {
				try {
					rebalanceDelayTime = Integer.parseInt(rebalanceDelay);
					if (rebalanceDelayTime < 0)
						rebalanceDelayTime = 120;
				} catch (NumberFormatException ex) {
					rebalanceDelayTime = 120;
				}
			}
			String customSegmentation = prpty.getProperty(SessionManager.CUSTOM_SEGMENTATION_YN);
			if (customSegmentation != null) {
				if (customSegmentation.toLowerCase().equals("y")||customSegmentation.toLowerCase().equals("true")){
					isCustomSegmentation = true;
				}
			}
			String recoveryTimeout = prpty.getProperty(SessionManager.SESSION_MANAGER_CONNECTION_RECOVERY_TIMEOUT);
			if (recoveryTimeout != null) {
				try {
					connectionRecoveryTimeout = Long.parseLong(recoveryTimeout);
					if (connectionRecoveryTimeout < 0)
						connectionRecoveryTimeout = 60_000;
				} catch (NumberFormatException ex) {
					connectionRecoveryTimeout = 60_000;
				}
			}
			String reconCount = prpty.getProperty(SessionManager.SESSION_MANAGER_RECONNECT_COUNT);
			if (reconCount != null) {
				try {
					reconnectCount = Integer.parseInt(reconCount);
					if (reconnectCount < 0)
						reconnectCount = 10;
				} catch (NumberFormatException ex) {
					reconnectCount = 10;
				}
			}
		}

		IgniteConfiguration config = new IgniteConfiguration();
		JmxMetricExporterSpi jmxExporter = new JmxMetricExporterSpi();
		config.setMetricExporterSpi(jmxExporter);

		if(StringUtils.isNotEmpty(workingDirectory)) {
			config.setWorkDirectory(workingDirectory);
		}

		if (isCustomSegmentation){
			config.setSegmentationPolicy(SegmentationPolicy.STOP);
			config.setWaitForSegmentOnStart(false);//default true
			config.setAllSegmentationResolversPassRequired(false);
			config.setPluginProviders(CustomSegmentationFactory.createSegmentationPluginProvider());

			List<SegmentationResolver> segmentationResolvers = CustomSegmentationFactory.createSegementationResolver();
			if (segmentationResolvers.size() > 0){
				config.setSegmentationResolvers(segmentationResolvers.toArray(new SegmentationResolver[0]));
				//config.setSegmentCheckFrequency(0);//defaul 10_000 //주기적체크를 켜야 다른 instance를 kill해도 정상동작
				config.setSegmentationResolveAttempts(3);
			}
		}else{
			config.setSegmentationPolicy(SegmentationPolicy.NOOP);
		}
		
		// System.setProperty("net.sf.ehcache.skipUpdateCheck", "true");
		// CommunicationSpi
		TcpCommunicationSpi communicationSpi = new TcpCommunicationSpi();
		communicationSpi.setLocalPort(communicationPort);
		communicationSpi.setIdleConnectionTimeout(15000);
		communicationSpi.setConnectTimeout(1000);
		communicationSpi.setReconnectCount(reconnectCount); // 3-> 10 변경
		communicationSpi.setMaxConnectTimeout(30000);
		communicationSpi.setConnectionsPerNode(2);
		communicationSpi.setSlowClientQueueLimit(1000);
		//communicationSpi.setDirectBuffer(false);//

		String instanceLocalGroup = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, localServerName,
				"DEFAULT");

		// discoverySpi
		TcpDiscoverySpi discoverySpi = new TcpDiscoverySpi();
		discoverySpi.setLocalPort(discoveryPort);
		discoverySpi.setClientReconnectDisabled(false);
		discoverySpi.setSocketTimeout(5000);
		discoverySpi.setNetworkTimeout(5000);
		discoverySpi.setAckTimeout(5000);
		discoverySpi.setMaxAckTimeout(15000);
		discoverySpi.setReconnectCount(reconnectCount); //3->10변경
		discoverySpi.setConnectionRecoveryTimeout(connectionRecoveryTimeout); //추가 default 10_000
		discoverySpi.setReconnectDelay(1000); //추가


//		String agentMode = prpty.getProperty("agent.mode","");//모니터링에서 판단의 기준 STANDARD / K8S

		String factoryClass = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SESSION_MANAGER_IPFINDER_CLASS, "com.eactive.eai.common.session.ipfinder.DefaultIpFinder");

		TcpDiscoveryIpFinderAdapter ipFinder = null;
		try {
			ipFinder = IpFinderFactory.createIpFinder(factoryClass);
		}catch(Exception e){
			logger.error("ip finder factory create error. className : " + factoryClass);
			return;
		}
		discoverySpi.setIpFinder(ipFinder);

		String bootstrapAsynchronously = "false";

		ClientConnectorConfiguration cliConnCfg = new ClientConnectorConfiguration();
		cliConnCfg.setPort(Integer.parseInt(eaiServerVo.getPort()) + 6);
		config.setClientConnectorConfiguration(cliConnCfg);

		ConnectorConfiguration connectorCfg = new ConnectorConfiguration();
		connectorCfg.setPort(Integer.parseInt(eaiServerVo.getPort()) + 7);
		config.setConnectorConfiguration(connectorCfg);

		String serverGroupName = EAIServerManager.getInstance().getServerMappingType();
		String instName = EAIServerManager.getInstance().getLocalServerName();

		config.setGridName("elink_" + serverGroupName);// elink_mcc
		config.setIgniteInstanceName(instName);// elink_mcc
		config.setConsistentId(instName);

		ch.qos.logback.classic.Logger blogger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory
				.getLogger(LogKeys.IGNITE);
		String level = pManager.getProperty(LogKeys.IGNITE,LogKeys.LOG_LEVEL,"info");
		blogger.setLevel(Level.toLevel(level));

		IgniteLogger log = new Slf4jLogger((org.slf4j.Logger) blogger);
		config.setGridLogger(log);
		config.setMetricsLogFrequency(10 * 60 * 1000); // 10분

		config.setCommunicationSpi(communicationSpi);
		config.setDiscoverySpi(discoverySpi);
		config.setClientMode(false);
		config.setIncludeEventTypes(EventType.EVT_CACHE_OBJECT_PUT, EventType.EVT_CACHE_OBJECT_REMOVED,
				EventType.EVT_CACHE_OBJECT_EXPIRED
			, EventType.EVT_CACHE_STOPPED
		// , EventType.EVT_NODE_JOINED
		// , EventType.EVT_NODE_LEFT
		);

		config.setFailureDetectionTimeout(connectionRecoveryTimeout);// 추가

		// Default
		cacheConfig.put(ADAPTER_MASTER_CAHCE_NAME, initCache(config, 0, bootstrapAsynchronously, ADAPTER_MASTER_CAHCE_NAME, 10, false));
		cacheConfig.put(ADAPTER_CAHCE_NAME, initCache(config, 0, bootstrapAsynchronously, ADAPTER_CAHCE_NAME, 10000, false));
		cacheConfig.put(TOPIC_CAHCE_NAME, initCache(config, topicTimeout, bootstrapAsynchronously, TOPIC_CAHCE_NAME, topicMaxSize, false));
		
		
		if(logger.isWarn()) {
			logger.warn(STORE_CAHCE_NAME +" - cacheStoreDurationSecs = " + cacheStoreDurationSecs);
		}
		cacheConfig.put(STORE_CAHCE_NAME, initCache(config, cacheStoreDurationSecs, bootstrapAsynchronously, STORE_CAHCE_NAME, cacheStoreMaxSize, false));
		
		// for MCI 
		cacheConfig.put(LOGIN_CAHCE_NAME, initCache(config, sessionTimeout, bootstrapAsynchronously, LOGIN_CAHCE_NAME, 20000, false));
		cacheConfig.put(HTTP_CAHCE_NAME, initCache(config, sessionTimeout, bootstrapAsynchronously, HTTP_CAHCE_NAME, 20000, false));
		cacheConfig.put(USERID_CAHCE_NAME, initCache(config, sessionTimeout, bootstrapAsynchronously, USERID_CAHCE_NAME, 20000, false));
		cacheConfig.put(WEBSOCKER_CAHCE_NAME, initCache(config, webSocketTimeout, bootstrapAsynchronously, WEBSOCKER_CAHCE_NAME, 20000, false));
		cacheConfig.put(TERMINAL_CAHCE_NAME, initCache(config, sessionTimeout, bootstrapAsynchronously, TERMINAL_CAHCE_NAME, 20000, false));
		
		config.setCacheConfiguration(cacheConfig.values().toArray(new CacheConfiguration[0]));

		//off heap 메모리 제한 설정
		DataRegionConfiguration regionCfg = new DataRegionConfiguration()
				.setName("default")
				.setInitialSize(512 * 1024 * 1024) // 512MB
				.setMaxSize(512 * 1024 * 1024)     // 512MB
				.setPersistenceEnabled(false);
		//regionCfg.setMetricsEnabled(true);
		//regionCfg.setPageEvictionMode(DataPageEvictionMode.RANDOM_2_LRU);
		//regionCfg.setEvictionThreshold(0.9);

		DataStorageConfiguration storageCfg = new DataStorageConfiguration().setDefaultDataRegionConfiguration(regionCfg);
		config.setDataStorageConfiguration(storageCfg);

		// Start a node.
		if (logger.isWarn()) {
			logger.warn(">> Ignition.starting...");
		}
		manager = Ignition.start(config);
		manager.cluster().active(true);
		if (logger.isWarn()) {
			logger.warn(">> Ignition.started.");
		}

		IgniteEvents events = manager.events();
		// Local listener that listens to local events.
		String eventClass = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.EVENT_CLASS,"");
		if (StringUtils.isNotBlank(eventClass)){
			try{
				localListener = (IgnitePredicate<CacheEvent>) Class.forName(eventClass).getDeclaredConstructor().newInstance();
			}catch(Exception e){
				localListener = new IgniteEventDefault();
			}
		}else{
			localListener = new IgniteEventDefault();
		}

		logger.warn(">> add localListener");
		
		// Subscribe to the cache events that are triggered on the local node.
		events.localListen(localListener, 
				EventType.EVT_CACHE_OBJECT_PUT, 
				EventType.EVT_CACHE_OBJECT_REMOVED,
				EventType.EVT_CACHE_OBJECT_EXPIRED);
		
		cacheStopListener = new IgniteCacheStopEvent(this);
		logger.warn(">> add IgniteCacheStopEvent for " +EventType.EVT_CACHE_STOPPED);
		events.localListen(cacheStopListener, EventType.EVT_CACHE_STOPPED);
		
		evictMasterCache = manager.cache(ADAPTER_MASTER_CAHCE_NAME);
		cacheSocket = manager.cache(ADAPTER_CAHCE_NAME);
		cacheTopic = manager.cache(TOPIC_CAHCE_NAME);
		cacheStore = manager.cache(STORE_CAHCE_NAME);
		
		cacheLogin = manager.cache(LOGIN_CAHCE_NAME);
		httpLogin = manager.cache(HTTP_CAHCE_NAME);
		cacheConvertUserId = manager.cache(USERID_CAHCE_NAME);
		cacheWebSocketTimeout = manager.cache(WEBSOCKER_CAHCE_NAME);
		cacheTerminal = manager.cache(TERMINAL_CAHCE_NAME);		
	}

	private CacheConfiguration initCache(IgniteConfiguration config, int expiryDurationSecs, String bootstrapAsynchronously,
			String name, int maxsize, boolean useCacheWriteModeAsync) {
		if (logger.isDebug()) {
			logger.debug(logPrefix + " create " + name + " cache expiryDurationSecs=" + expiryDurationSecs);
		}
		// near-cache
		NearCacheConfiguration nearConfiguration = new NearCacheConfiguration();
		LruEvictionPolicy nearEvictionPolicy = new LruEvictionPolicy();
		nearEvictionPolicy.setMaxSize(maxsize);
		nearConfiguration.setNearEvictionPolicy(nearEvictionPolicy);
		
		CacheConfiguration cacheConfig = new CacheConfiguration(name);

		PropManager pManager = PropManager.getInstance();
		String type = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME,"TYPE","PARTITIONED");

		if ("PARTITIONED".equals(type)){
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
			cacheConfig.setRebalanceDelay(rebalanceDelayTime * 1000L );
			cacheConfig.setRebalanceTimeout(60 * 1000L); // default 10_000L
			cacheConfig.setRebalanceThrottle(500L); // default 0
		}else{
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

		if(expiryDurationSecs > 0) {
			cacheConfig
					.setExpiryPolicyFactory(ModifiedExpiryPolicy.factoryOf(new Duration(TimeUnit.SECONDS, expiryDurationSecs)));
		}
		else {
			cacheConfig
			.setExpiryPolicyFactory( ModifiedExpiryPolicy.factoryOf(Duration.ETERNAL) );
		}
		cacheConfig.setNearConfiguration(nearConfiguration);
		return cacheConfig;
	}

	// WebSocket Login 관련
	public SessionVO getLogin(String key) {
		try {
			return cacheLogin.get(key);
		} catch (Exception e) {
			logger.error("getLogin null key=" + key, e);
			return null;
		}
	}

	public void putLogin(String key, SessionVO value) {
		if (logger.isWarn()) {
			logger.warn("Put session key - " + key + ", Session - " + value.toString());
		}
		cacheLogin.put(key, value);
		// terminal to userID 매핑 생성
		if (value != null && value.getTerminalId() != null) {
			cacheConvertUserId.put(value.getTerminalId(), key);
		}
	}

	public void removeLogin(String key) {
		SessionVO vo = getLogin(key);
		// terminal to userID 매핑 제거
		if (vo != null && vo.getTerminalId() != null) {
			cacheConvertUserId.remove(vo.getTerminalId());
		}
		cacheLogin.remove(key);
	}

	// terminalId 2 userId convert
	public String getConvertUserId(String key) {
		try {
			return cacheConvertUserId.get(key);
		} catch (Exception e) {
			logger.error("getConvertUserId null key=" + key, e);
			return null;
		}
	}

	public SessionVO getHttpLogin(String key) {
		try {
			return httpLogin.get(key);
		} catch (Exception e) {
			logger.error("getHttpLogin null key=" + key, e);
			return null;
		}
	}

	public void putHttpLogin(String key, SessionVO value) {
		if (logger.isWarn()) {
			logger.warn("Put session key - " + key + ", Session - " + value.toString());
		}
		httpLogin.put(key, value);
	}

	public void removeHTTPLogin(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove http login session key - " + key);
		}
		httpLogin.remove(key);
	}

	// Single Socket 관련
	public SessionVO getConnectionInfo(String key) {
		try {
			return cacheSocket.get(key);
		} catch (Exception e) {
			logger.error("getConnectionInfo null key=" + key, e);
			return null;
		}
	}

	public SessionVO getConnectionStatus(String adapterGroupName) {
		SessionVO sessionVo = null;
		try {
			sessionVo = getConnectionInfo(adapterGroupName);

			if (sessionVo != null) {
				String connectedInst = sessionVo.getLoginInstId();
				// 로컬서버가 연결시도 중인데 캐시에 자신의 인스던스가 있을경우 삭제
				if (localServerName.equals(connectedInst)) {
					cacheSocket.remove(adapterGroupName);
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
					cacheSocket.remove(adapterGroupName);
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
		try {
			cacheSocket.put(key, value);
		} catch (Exception e) {
			logger.error("Put socket session error key=" + key + " Session - " + value.toString(), e);
		}
	}

	public void removeConnectionInfo(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove socket  session key - " + key);
		}
		try {
			cacheSocket.remove(key);
		} catch (Exception e) {
			logger.error("Remove socket session error key=" + key, e);
		}
	}

	// Topic 관련
	public EAIMessage getTopic(String key) {
		try {
			return cacheTopic.get(key);
		} catch (Exception e) {
			logger.error("getTopic null key=" + key, e);
			return null;
		}
	}

	public void putTopic(String key, EAIMessage value) {
		if (logger.isWarn()) {
			logger.warn("Put Topic response - " + key + ", value - " + value.toString());
		}
		
		// local event인 경우 ignite skip
		Future future = ResponseMap.getInstance().get(key);
		if(future != null) {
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
		while(!cacheTopic.putIfAbsent(key, value) && retry > 0) {
			retry--;
			try {
				Thread.sleep(300);
			} catch (InterruptedException e) {
				if(logger.isDebug()) {
					logger.debug("PutTopic] sleep Fail");
				}
			}
			if (logger.isDebug()) {
				logger.debug("PutTopic] remote retry [" + key + "] put to Future");
			}
		};
		//removeTopic(key);
	}

	public void removeTopic(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove Topic response key - " + key);
		}
		cacheTopic.remove(key);
	}
	
	// cacheStore 관련
	public String getCacheStore(String key) {
		try {
			// Important : get 힌 후 바로 remove 하므로, 객체를 생성해서 return 해야 함.
//			String message = cacheStore.get(key);
			CacheStoreObject object = cacheStore.get(key);
			if (object.isExpired()) {
				if (logger.isWarn())
					logger.warn("getCacheStore expired key [" + key + "]");
				cacheStore.remove(key);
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
		if (logger.isWarn()) {
			logger.warn("Put CacheStore key [" + key + "], value - " + value);
		}
		CacheStoreObject object = new CacheStoreObject(value, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(ttlSecs));
		cacheStore.put(key, object);
	}
	
	@Override
	public void putCacheStore(String key, String value) {
		putCacheStore(key, value, cacheStoreDurationSecs);
	}
	
	public void removeCacheStore(String key) {
		if (logger.isWarn()) {
			logger.warn("Remove CacheStore key [" + key + "]");
		}
		cacheStore.remove(key);
	}
		
	// Terminal
	public TerminalVO getTerminal(String key) {
		try {
			return cacheTerminal.get(key);
		} catch (Exception e) {
			logger.error("getTerminal null key=" + key, e);
			return null;
		}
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
				String message = e.getMessage();
				if( "ConnectionError".equals(message)
						|| StringUtils.contains(message, "JDBCConnectionException")) {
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
		try {
			// 서버다운시 org.apache.ignite.internal.processors.cache.CacheStoppedException 발생
			cacheTerminal.remove(key);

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
				String message = e.getMessage();
				if( "ConnectionError".equals(message)
						|| StringUtils.contains(message, "JDBCConnectionException")) {
					EAIDBLogControl.setEnable(false);
				}
			}
		} else {
			logger.error(" DB 장애로 인해 업데이트 미수행 - " + key);
		}
	}

	@SuppressWarnings("rawtypes")
	private CacheInfoVO convert(IgniteCache cache) {
		CacheInfoVO v = new CacheInfoVO();
		long timeToLive = 0;
		CacheConfiguration cf = (CacheConfiguration) cache.getConfiguration(CacheConfiguration.class);
		Factory factory = cf.getExpiryPolicyFactory();
		Object obj = factory.create();
		if (obj instanceof TouchedExpiryPolicy) {
			TouchedExpiryPolicy cep = (TouchedExpiryPolicy) obj;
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
		cacheWebSocketTimeout.put(key, value);
	}

	@Override
	public void removeWebSocketTimeout(String key) {
		cacheWebSocketTimeout.remove(key);
	}

	public String getMasterInstId() {
		try {
			return evictMasterCache.get(MASTER_KEY);
		} catch (Exception e) {
			logger.error("getMasterInstId null key=" + MASTER_KEY, e);
			return null;
		}
	}

	public void closeManager() {
		if(localListener != null) {
			((IgniteEvent) localListener).shutdown();
		}		
		manager.close();
	}
	
	@Override
	public String getCacheStatus() {
		StringBuilder sb = new StringBuilder();
        Iterable<String> cacheNames = manager.cacheNames();
        sb.append("<Caches type=\"Ignite\">").append("\n");
        for (String cacheName : cacheNames) {
            IgniteCache<Object, Object> cache = manager.cache(cacheName);
            CacheMetrics metrics = cache.metrics();
            long cacheSize = metrics.getSize();
            sb.append("<Cache name=\"" + cacheName + "\" Size=\"" + cacheSize).append("\"/>\n");
        }
        sb.append("</Caches>");
		return sb.toString();
	}
	
	public void getOrCreateCache(String cacheName) {
		CacheConfiguration config = this.cacheConfig.get(cacheName);
		if(config != null) {
			manager.getOrCreateCache(config);
		}
	}
	public String getDumpRingStructure(){
		// IgniteEx는 Ignite 인터페이스의 확장 버전 (internal API)
		IgniteEx igniteEx = (IgniteEx) manager;
		GridDiscoveryManager discoveryMgr = igniteEx.context().discovery();
		Collection<ClusterNode> nodes = discoveryMgr.aliveServerNodes();
		StringBuffer sb = new StringBuffer();
		for (ClusterNode node : nodes ){
			if (sb.length() !=0 ){
				sb.append("\n");
			}
			sb.append(node.toString());
		}
		sb.append("\n\n").append(discoveryMgr.topologyVersionEx());
		return sb.toString();
	}
	public int getClusterNodeSize(boolean isRing){
		if (isRing){
			IgniteEx igniteEx = (IgniteEx) manager;
			GridDiscoveryManager discoveryMgr = igniteEx.context().discovery();
			Collection<ClusterNode> nodes = discoveryMgr.aliveServerNodes();
			return nodes.size();
		}else{
			return manager.cluster().nodes().size();
		}
	}

	public void restart(){
		String instName = EAIServerManager.getInstance().getLocalServerName();
		Ignition.stop(instName,true);
		manager.close();
		EAIServerManager mgr = EAIServerManager.getInstance();
		EAIServerVO vo = mgr.getEAIServer(mgr.getLocalServerName());
		// site의 포트 정책에 따라 변경될 수 있음.
		// EAIServerVO 에 정의됨.
		int port = vo.getCacheLocalPort();
		int remoteObjectPort = vo.getCacheRemotePort();
		init(port,remoteObjectPort);

	}
}
