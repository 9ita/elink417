package com.eactive.eai.common.session;

import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.session.ChannelSessionFacade.LogoutType;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.worker.Future;
import com.eactive.eai.common.worker.ResponseMap;
import com.hazelcast.core.EntryEvent;

/**
 * Hazelcast 기본 이벤트 핸들러
 */
public class HazelcastEventDefault extends HazelcastEventListener {
    private static final long serialVersionUID = 1L;
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    @Override
    public void entryAdded(EntryEvent<String, Object> event) {
        HazelcastEventDataBundle bundle = new HazelcastEventDataBundle(event);

        if (logger.isDebug()) {
            logger.debug("localListener] entry added [name= " + bundle.getMapName() + ", " + 
                        "key=" + bundle.getKey() + ", " +
                        "newVal=" + bundle.getNewValue());
        }

        if (SessionManager.TOPIC_CAHCE_NAME.equals(bundle.getMapName())) {
            removeTopic(bundle);
        }
    }

    @Override
    public void entryRemoved(EntryEvent<String, Object> event) {
        HazelcastEventDataBundle bundle = new HazelcastEventDataBundle(event);

        if (logger.isDebug()) {
            logger.debug("localListener] entry removed [name= " + bundle.getMapName() + ", " + 
                        "key=" + bundle.getKey() + ", " +
                        "oldVal=" + bundle.getOldValue());
        }

        if (SessionManager.LOGIN_CAHCE_NAME.equals(bundle.getMapName())) {
            if (logger.isWarn()) {
                logger.warn("localListener] loginSession removed event[" + bundle.getKey() + "] start");
            }
            if (isWebSocketContainer(bundle)) {
                closeWebSocket(bundle);
            }
        }
    }

    @Override
    public void entryExpired(EntryEvent<String, Object> event) {
        HazelcastEventDataBundle bundle = new HazelcastEventDataBundle(event);

        if (logger.isDebug()) {
            logger.debug("localListener] entry expired [name= " + bundle.getMapName() + ", " + 
                        "key=" + bundle.getKey());
        }

        if (SessionManager.LOGIN_CAHCE_NAME.equals(bundle.getMapName())) {
            if (logger.isWarn()) {
                logger.warn("localListener] loginSession expired event[" + bundle.getKey() + "] start");
            }
            if (isWebSocketContainer_or_httpLoginContainer(bundle)) {
                SessionStatusManager.getInstance().manageLoginStatus(bundle.getKey());
                closeWebSocketWithLogoutTransaction(bundle);
            }
        } else if (SessionManager.HTTP_CAHCE_NAME.equals(bundle.getMapName())) {
            if (logger.isWarn()) {
                logger.warn("localListener] httpLogin expired event[" + bundle.getKey() + "] start");
            }
            if (isWebSocketContainer_or_httpLoginContainer(bundle)) {
                removeLoginCacheWithLogoutTransaction(bundle, LogoutType.AutoLogout);
            }
        } else if (SessionManager.WEBSOCKER_CAHCE_NAME.equals(bundle.getMapName())) {
            if (logger.isWarn()) {
                logger.warn("localListener] webSocketTimeout expired event[" + bundle.getKey() + "] start");
            }
            if (isHTTPLoginContainer(bundle)) {
                removeLoginCacheWithLogoutTransaction(bundle, LogoutType.WebSocketTimeout);
            }
        }
    }

    private void removeTopic(HazelcastEventDataBundle bundle) {
        Future future = ResponseMap.getInstance().get(bundle.getKey());
        if (future == null) {
            if (logger.isDebug()) {
                logger.debug("localListener] event.key[" + bundle.getKey() + "] skip to Future");
            }
        } else {
            if (logger.isDebug()) {
                logger.debug("localListener] event.key[" + bundle.getKey() + "] put to Future");
            }
            EAIMessage data = (EAIMessage) bundle.getNewValue();
            future.getSlot().put(data);
            try {
                executor.execute(() -> {
                    SessionManager.getInstance().removeTopic(bundle.getKey());
                });
                if (logger.isDebug()) {
                    logger.debug("localListener] topic removeTopic [" + bundle.getKey() + "] ");
                }
            } catch (Exception ex) {
                logger.error("localListener] topic removed failed, key [" + bundle.getKey() + "]", ex);
            }
        }
    }

    private boolean isWebSocketContainer(HazelcastEventDataBundle bundle) {
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession setExpireEvent[" + bundle.getKey() + "] start");
        }

        SessionVO sessionVo = bundle.getSessionVO();

        if (sessionVo == null) {
            if (logger.isWarn()) {
                logger.warn("localListener] loginSession setExpireEvent SessionVO not found! - " + bundle.getKey());
            }
            return false;
        }

        EAIServerManager eaiServerManager = EAIServerManager.getInstance();
        String serverName = eaiServerManager.getLocalServerName();
        String webSocketInstanceName = sessionVo.getWsInstId();

        if (webSocketInstanceName == null) {
            return false;
        } else if (serverName.equals(webSocketInstanceName)) {
            return true;
        }
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession setExpireEvent[" + bundle.getKey() + "] skip.. ");
        }
        return false;
    }

    private boolean isWebSocketContainer_or_httpLoginContainer(HazelcastEventDataBundle bundle) {
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession event[" + bundle.getKey() + "] start");
        }

        SessionVO sessionVo = bundle.getSessionVO();

        if (sessionVo == null) {
            if (logger.isWarn()) {
                logger.warn("localListener] loginSession event SessionVO not found! - " + bundle.getKey());
            }
            return false;
        }

        EAIServerManager eaiServerManager = EAIServerManager.getInstance();
        String serverName = eaiServerManager.getLocalServerName();
        String webSocketInstanceName = sessionVo.getWsInstId();

        if (webSocketInstanceName == null) {
            if (serverName.equals(sessionVo.getLoginInstId())) {
                return true;
            }
        } else if (serverName.equals(webSocketInstanceName)) {
            return true;
        }

        if (logger.isWarn()) {
            logger.warn("localListener] loginSession event[" + bundle.getKey() + "] skip.. ");
        }
        return false;
    }

    private boolean isHTTPLoginContainer(HazelcastEventDataBundle bundle) {
        SessionVO sessionVo = bundle.getSessionVO();
        if (sessionVo == null) {
            if (logger.isWarn()) {
                logger.warn("localListener] loginSession setExpireEvent SessionVO not found! - " + bundle.getKey());
            }
            return false;
        }

        String localServerName = EAIServerManager.getInstance().getLocalServerName();
        String httpLoginInstanceName = sessionVo.getLoginInstId();

        if (localServerName.equals(httpLoginInstanceName)) {
            return true;
        } else {
            if (logger.isWarn()) {
                logger.warn("localListener] loginSession setExpireEvent[" + bundle.getKey() + "] skip.. ");
            }
            return false;
        }
    }

    private void closeWebSocket(HazelcastEventDataBundle bundle) {
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession closeWebSocket[" + bundle.getKey() + "] start");
        }

        SessionVO sessionVo = bundle.getSessionVO();

        String adapterGroupName = sessionVo.getWsAdapterGroupName();

        try {
            executor.execute(() -> {
                ChannelSessionFacade.getInstance().closeWebSocketByAdapterGroupAndUserId(adapterGroupName,
                        bundle.getKey(), false, LogoutType.AutoLogout);
            });
            if (logger.isDebug()) {
                logger.debug("localListener] loginSession ChannelSessionFacade.closeWebSocketByAdapterGroupAndUserId ["
                        + bundle.getKey() + "] -" + adapterGroupName);
            }
        } catch (Exception ex) {
            logger.error(
                    "localListener] loginSession login removed ChannelSessionFacade.closeWebSocketByAdapterGroupAndUserId failed, adapterGroupName ["
                            + adapterGroupName + "] loginUserId [" + bundle.getKey() + "]",
                    ex);
        }
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession login removed[" + bundle.getKey() + "] end");
        }
    }

    private void closeWebSocketWithLogoutTransaction(HazelcastEventDataBundle bundle) {
        if (logger.isWarn()) {
            logger.warn(
                    "localListener] loginSession closeWebSocketWithLogoutTransaction[" + bundle.getKey() + "] start");
        }
        SessionVO sessionVo = bundle.getSessionVO();

        String adapterGroupName = sessionVo.getWsAdapterGroupName();

        try {
            executor.execute(() -> {
                ChannelSessionFacade.getInstance().closeWebSocketByAdapterGroupAndUserId(adapterGroupName,
                        bundle.getKey(), true, LogoutType.AutoLogout);
                ChannelSessionFacade.getInstance().removeFromHttpCacheByUserId(bundle.getKey());
            });
            if (logger.isDebug()) {
                logger.debug("localListener] loginSession ChannelSessionFacade.closeWebSocketByAdapterGroupAndUserId ["
                        + bundle.getKey() + "] - adapterGroupName : " + adapterGroupName);
            }
        } catch (Exception ex) {
            logger.error(
                    "localListener] loginSession login expired ChannelSessionFacade.closeWebSocketByAdapterGroupAndUserId failed, adapterGroupName ["
                            + adapterGroupName + "] loginUserId [" + bundle.getKey() + "]",
                    ex);
        }
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession login expired[" + bundle.getKey() + "] end. ");
        }
    }

    private void removeLoginCacheWithLogoutTransaction(HazelcastEventDataBundle bundle, LogoutType logoutType) {
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession removeLoginCacheWithLogoutTransaction [" + bundle.getKey()
                    + "] start");
        }

        SessionVO sessionVo = bundle.getSessionVO();
        try {
            executor.execute(() -> {
                ChannelSessionFacade.getInstance().logout(sessionVo.getLoginUserId(), sessionVo.getUuid(), true,
                        logoutType);
            });
            if (logger.isDebug()) {
                logger.debug("localListener] loginSession ChannelSessionFacade.logout [" + bundle.getKey() + "]");
            }
        } catch (Exception e) {
            logger.error("localListener] loginSession HTTP expired ChannelSessionFacade.logout failed", e);
        }
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession HTTP expired [" + bundle.getKey() + "] end. ");
        }
    }
}
