package com.eactive.eai.common.session;

import ch.qos.logback.classic.Level;
import com.eactive.eai.common.logger.EAIDBLogControl;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.sessioninfo.TerminalInfoDAO;
import com.eactive.eai.common.sessioninfo.TerminalInfoVO;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.LogKeys;
import com.eactive.eai.common.worker.Future;
import com.eactive.eai.common.worker.ResponseMap;
import com.eactive.eai.util.HealthCheckManager;
import com.hazelcast.config.*;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Hazelcast 기반 Session Manager
 *
 * [RMIInfo property]
 * - cacheType: HAZELCAST
 * - ipfinder_class = kubernetes:
 *     - kubernetes_namespace
 *     - kubernetes_servicename
 * - ipfinder_class != kubernetes:
 *     - members: xxx.xxx.xxx:8080, xxx.xxx.xxx:8081
 *
 */
public class SessionManagerForHazelcast extends SessionManager {
    // evictMaster Instance - single socket 관련
    private IMap<String, String> evictMasterCache = null;
    // Socket Session cache 정보
    private IMap<String, SessionVO> cacheSocket = null;
    // SyncAsync Type 거래 매핑을 위한 Topic 용 cache 정보
    private IMap<String, EAIMessage> cacheTopic = null;
    // 비동기 거래 복원용
    private IMap<String, CacheStoreObject> cacheStore = null;
    // webSocket Login cache 정보
    private IMap<String, SessionVO> cacheLogin = null;
    private IMap<String, String> cacheConvertUserId = null;
    // HTTP Polling 에 대한 timeout 관리용
    private IMap<String, SessionVO> httpLogin = null;
    // Terminal용 cache 정보 ATM, 무인공과금
    private IMap<String, TerminalVO> cacheTerminal = null;
    private IMap<String, SessionVO> cacheWebSocketTimeout = null;

    private HazelcastInstance hazelcastInstance = null;

    String localServerName = null;

    private final String logPrefix = this.getClass().getName();

    private int cacheStoreDurationSecs = 60;
    private int rebalanceDelayTime = 120;

    private final ConcurrentHashMap<String, MapConfig> mapConfigs = new ConcurrentHashMap<>();

    public void init(int communicationPort, int discoveryPort) {
        int topicTimeout = 60;
        int topicMaxSize = 10000;
        int cacheStoreMaxSize = 10000;

        PropManager pManager = PropManager.getInstance();
        Properties prpty = pManager.getProperties(SessionManager.SESSION_MANAGER_GROUPNAME);

        String workingDirectory = null;

        int sessionTimeout = 60;
        int webSocketTimeout = 60;

        EAIServerManager eaiServerManager = EAIServerManager.getInstance();
        localServerName = eaiServerManager.getLocalServerName();

        EAIServerVO eaiServerVo = eaiServerManager.getEAIServer(localServerName);

        if (prpty != null) {
            workingDirectory = prpty.getProperty(SessionManager.CACHE_WORKING_DIR);

            if (logger.isWarn()) {
                logger.warn(">> CACHE_WORKING_DIR = " + workingDirectory);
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
            if (rebalanceDelay != null) {
                try {
                    rebalanceDelayTime = Integer.parseInt(rebalanceDelay);
                    if (rebalanceDelayTime < 0)
                        rebalanceDelayTime = 120;
                } catch (NumberFormatException ex) {
                    rebalanceDelayTime = 120;
                }
            }
        }

        Config config = new Config();

        String serverGroupName = EAIServerManager.getInstance().getServerMappingType();
        String instName = EAIServerManager.getInstance().getLocalServerName();

        config.setClusterName("elink_" + serverGroupName);
        config.setInstanceName(instName);

        // Logging 설정
        ch.qos.logback.classic.Logger blogger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory
                .getLogger(LogKeys.HAZELCAST);
        String level = pManager.getProperty(LogKeys.HAZELCAST, LogKeys.LOG_LEVEL, "info");
        blogger.setLevel(Level.toLevel(level));

        // Network 설정
        NetworkConfig networkConfig = config.getNetworkConfig();
        networkConfig.setPort(discoveryPort);
        networkConfig.setPortAutoIncrement(true);

        // Join 설정 - Kubernetes Discovery
        JoinConfig joinConfig = networkConfig.getJoin();
        joinConfig.getMulticastConfig().setEnabled(false);
        joinConfig.getTcpIpConfig().setEnabled(false);

        // Kubernetes Discovery 설정
        String factoryClass = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME,
                SESSION_MANAGER_IPFINDER_CLASS, "kubernetes");

        if ("kubernetes".equals(factoryClass)) {
            KubernetesConfig k8sConfig = joinConfig.getKubernetesConfig();
            k8sConfig.setEnabled(true);

            String namespace = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME,
                    SessionManager.SESSION_MANAGER_KUBERNETES_NAMESPACE, "default");
            String serviceName = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME,
                    SessionManager.SESSION_MANAGER_KUBERNETES_SERVICENAME, "elink-service");

            k8sConfig.setProperty("namespace", namespace);
            k8sConfig.setProperty("service-name", serviceName);
            k8sConfig.setProperty("resolve-not-ready-addresses", "true");

            logger.warn(">> Use Kubernetes Discovery: namespace=" + namespace + ", service=" + serviceName);
        } else {
            // TCP-IP Discovery
            joinConfig.getTcpIpConfig().setEnabled(true);
            String members = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME,
                    "members", "localhost");
            for (String member : members.split(",")) {
                joinConfig.getTcpIpConfig().addMember(member.trim());
            }
            logger.warn(">> Use TCP-IP Discovery: members=" + members);
        }

        // Map 설정
        String type = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, "TYPE", "PARTITIONED");

        mapConfigs.put(ADAPTER_MASTER_CAHCE_NAME,
                initMapConfig(ADAPTER_MASTER_CAHCE_NAME, 0, 10, type));
        mapConfigs.put(ADAPTER_CAHCE_NAME,
                initMapConfig(ADAPTER_CAHCE_NAME, 0, 10000, type));
        mapConfigs.put(TOPIC_CAHCE_NAME,
                initMapConfig(TOPIC_CAHCE_NAME, topicTimeout, topicMaxSize, type));
        mapConfigs.put(STORE_CAHCE_NAME,
                initMapConfig(STORE_CAHCE_NAME, cacheStoreDurationSecs, cacheStoreMaxSize, type));

        // for MCI
        mapConfigs.put(LOGIN_CAHCE_NAME,
                initMapConfig(LOGIN_CAHCE_NAME, sessionTimeout, 20000, type));
        mapConfigs.put(HTTP_CAHCE_NAME,
                initMapConfig(HTTP_CAHCE_NAME, sessionTimeout, 20000, type));
        mapConfigs.put(USERID_CAHCE_NAME,
                initMapConfig(USERID_CAHCE_NAME, sessionTimeout, 20000, type));
        mapConfigs.put(WEBSOCKER_CAHCE_NAME,
                initMapConfig(WEBSOCKER_CAHCE_NAME, webSocketTimeout, 20000, type));
        mapConfigs.put(TERMINAL_CAHCE_NAME,
                initMapConfig(TERMINAL_CAHCE_NAME, sessionTimeout, 20000, type));

        // MapConfig 적용
        for (MapConfig mapConfig : mapConfigs.values()) {
            config.addMapConfig(mapConfig);
        }

        // Hazelcast 인스턴스 시작
        if (logger.isWarn()) {
            logger.warn(">> Hazelcast starting...");
        }
        hazelcastInstance = Hazelcast.newHazelcastInstance(config);
        if (logger.isWarn()) {
            logger.warn(">> Hazelcast started.");
        }

        // 이벤트 리스너 등록
        String eventClass = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME,
                SessionManager.EVENT_CLASS, "");

        HazelcastEventListener localListener = createEventListener(eventClass);

        logger.warn(">> add localListener");

        // Map 인스턴스 가져오기 및 리스너 등록
        evictMasterCache = hazelcastInstance.getMap(ADAPTER_MASTER_CAHCE_NAME);
        cacheSocket = hazelcastInstance.getMap(ADAPTER_CAHCE_NAME);
        cacheTopic = hazelcastInstance.getMap(TOPIC_CAHCE_NAME);
        cacheStore = hazelcastInstance.getMap(STORE_CAHCE_NAME);

        cacheLogin = hazelcastInstance.getMap(LOGIN_CAHCE_NAME);
        httpLogin = hazelcastInstance.getMap(HTTP_CAHCE_NAME);
        cacheConvertUserId = hazelcastInstance.getMap(USERID_CAHCE_NAME);
        cacheWebSocketTimeout = hazelcastInstance.getMap(WEBSOCKER_CAHCE_NAME);
        cacheTerminal = hazelcastInstance.getMap(TERMINAL_CAHCE_NAME);

        // 이벤트 리스너 등록
        cacheLogin.addEntryListener(localListener, true);
        httpLogin.addEntryListener(localListener, true);
        cacheWebSocketTimeout.addEntryListener(localListener, true);
        cacheTopic.addEntryListener(localListener, true);
    }

    private MapConfig initMapConfig(String name, int ttlSeconds, int maxSize, String cacheType) {
        if (logger.isDebug()) {
            logger.debug(logPrefix + " create " + name + " map ttlSeconds=" + ttlSeconds);
        }

        MapConfig mapConfig = new MapConfig(name);

        if ("PARTITIONED".equals(cacheType)) {
            mapConfig.setBackupCount(1);
            mapConfig.setReadBackupData(true);
            mapConfig.setAsyncBackupCount(0);
        } else {
            // REPLICATED - InMemoryFormat으로 구현
            mapConfig.setBackupCount(0);
            mapConfig.setReadBackupData(false);
        }

        // TTL 설정
        if (ttlSeconds > 0) {
            mapConfig.setTimeToLiveSeconds(ttlSeconds);
            mapConfig.setMaxIdleSeconds(ttlSeconds);
        } else {
            mapConfig.setTimeToLiveSeconds(0); // 무제한
            mapConfig.setMaxIdleSeconds(0);
        }

        // Eviction 설정
        EvictionConfig evictionConfig = new EvictionConfig();
        evictionConfig.setEvictionPolicy(EvictionPolicy.LRU);
        evictionConfig.setMaxSizePolicy(MaxSizePolicy.PER_NODE);
        evictionConfig.setSize(maxSize);
        mapConfig.setEvictionConfig(evictionConfig);

        // Near Cache 설정 (성능 향상)
        NearCacheConfig nearCacheConfig = new NearCacheConfig();
        nearCacheConfig.setInvalidateOnChange(true);
        nearCacheConfig.setTimeToLiveSeconds(ttlSeconds > 0 ? ttlSeconds : 300);
        nearCacheConfig.setMaxIdleSeconds(ttlSeconds > 0 ? ttlSeconds : 300);

        EvictionConfig nearEvictionConfig = new EvictionConfig();
        nearEvictionConfig.setEvictionPolicy(EvictionPolicy.LRU);
        nearEvictionConfig.setMaxSizePolicy(MaxSizePolicy.ENTRY_COUNT);
        nearEvictionConfig.setSize(maxSize);
        nearCacheConfig.setEvictionConfig(nearEvictionConfig);

        mapConfig.setNearCacheConfig(nearCacheConfig);

        return mapConfig;
    }

    private HazelcastEventListener createEventListener(String eventClass) {
        if (StringUtils.isBlank(eventClass)) {
            return new HazelcastEventDefault();
        }

        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            if (classLoader == null) {
                classLoader = SessionManagerForHazelcast.class.getClassLoader();
            }

            Class<?> listenerClass = Class.forName(eventClass, true, classLoader);
            if (!HazelcastEventListener.class.isAssignableFrom(listenerClass)) {
                logger.warn("Invalid Hazelcast listener type: " + eventClass + ", fallback to default listener");
                return new HazelcastEventDefault();
            }
            return (HazelcastEventListener) listenerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            logger.warn("Failed to load Hazelcast listener: " + eventClass + ", fallback to default listener", e);
            return new HazelcastEventDefault();
        }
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

        // local event인 경우 hazelcast skip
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
        while (cacheTopic.putIfAbsent(key, value, 0, TimeUnit.SECONDS) != null && retry > 0) {
            retry--;
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                if (logger.isDebug()) {
                    logger.debug("PutTopic] sleep Fail");
                }
                break;
            }
            if (logger.isDebug()) {
                logger.debug("PutTopic] remote retry [" + key + "] put to Future");
            }
        }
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
            CacheStoreObject object = cacheStore.get(key);
            if (object == null) {
                return null;
            }
            if (object.isExpired()) {
                if (logger.isWarn())
                    logger.warn("getCacheStore expired key [" + key + "]");
                cacheStore.remove(key);
                return null;
            } else {
                return object.getMessage();
            }
        } catch (Exception e) {
            logger.error("getCacheStore null key [" + key + "]", e);
            return null;
        }
    }

    @Override
    public void putCacheStore(String key, String value, int ttlSecs) {
        if (logger.isWarn()) {
            logger.warn("Put CacheStore key [" + key + "], value - " + value);
        }
        CacheStoreObject object = new CacheStoreObject(value,
                System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(ttlSecs));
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
            }
        } else {
            logger.error(" DB 장애로 인해 업데이트 미수행 - " + key);
        }
    }

    @SuppressWarnings("rawtypes")
    private CacheInfoVO convert(IMap map) {
        CacheInfoVO v = new CacheInfoVO();
        if (map == null || hazelcastInstance == null) {
            v.setName(map == null ? "UNINITIALIZED" : map.getName());
            v.setTimeToLive(0L);
            v.setSize(0L);
            return v;
        }
        try {
            MapConfig mapConfig = hazelcastInstance.getConfig().getMapConfig(map.getName());
            long timeToLive = mapConfig.getTimeToLiveSeconds() * 1000L;
            v.setTimeToLive(timeToLive);
            v.setName(map.getName());

            List<String> keys = new ArrayList<>(map.keySet());
            v.setKeys(keys);
            v.setSize(keys.size());
        } catch (Exception e) {
            logger.error("cache convert error. map=" + map.getName(), e);
            v.setName(map.getName());
            v.setTimeToLive(0L);
            v.setSize(0L);
        }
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
        if (cacheWebSocketTimeout == null) {
            logger.warn("cacheWebSocketTimeout is not initialized. key=" + key);
            return;
        }
        cacheWebSocketTimeout.put(key, value);
    }

    @Override
    public void removeWebSocketTimeout(String key) {
        if (cacheWebSocketTimeout == null) {
            logger.warn("cacheWebSocketTimeout is not initialized. key=" + key);
            return;
        }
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
        if (hazelcastInstance != null) {
            hazelcastInstance.shutdown();
            hazelcastInstance = null;
        }
    }

    @Override
    public String getCacheStatus() {
        if (hazelcastInstance == null) {
            return "<Caches type=\"Hazelcast\" status=\"NOT_INITIALIZED\"/>";
        }
        StringBuilder sb = new StringBuilder();
        List<IMap<?, ?>> maps = hazelcastInstance.getDistributedObjects()
                .stream()
                .filter(IMap.class::isInstance)
                .map(obj -> (IMap<?, ?>) obj)
                .collect(java.util.stream.Collectors.<IMap<?, ?>>toList());

        sb.append("<Caches type=\"Hazelcast\">").append("\n");
        for (IMap<?, ?> map : maps) {
            long cacheSize = map.size();
            sb.append("<Cache name=\"").append(map.getName())
                    .append("\" Size=\"").append(cacheSize)
                    .append("\"/>\n");
        }
        sb.append("</Caches>");
        return sb.toString();
    }

    public void getOrCreateCache(String cacheName) {
        if (hazelcastInstance == null) {
            logger.warn("hazelcastInstance is not initialized. cacheName=" + cacheName);
            return;
        }
        MapConfig config = this.mapConfigs.get(cacheName);
        if (config != null) {
            hazelcastInstance.getMap(cacheName);
        }
    }

    public String getDumpRingStructure() {
        if (hazelcastInstance == null) {
            return "Hazelcast NOT_INITIALIZED";
        }
        StringBuilder sb = new StringBuilder();
        hazelcastInstance.getCluster().getMembers().forEach(member -> {
            if (sb.length() != 0) {
                sb.append("\n");
            }
            sb.append(member.toString());
        });
        return sb.toString();
    }
}
