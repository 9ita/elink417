package com.eactive.eai.common.session;

import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.worker.Future;
import com.eactive.eai.common.worker.ResponseMap;
import org.apache.ignite.events.EventType;

import javax.cache.event.CacheEntryEvent;
import javax.cache.event.CacheEntryListenerException;
import javax.cache.event.CacheEntryUpdatedListener;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class IgniteEventClient<K extends String, V> implements CacheEntryUpdatedListener<K, V> {

    private final Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    private final ExecutorService executor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>());

    @Override
    public void onUpdated(Iterable<CacheEntryEvent<? extends K, ? extends V>> events) throws CacheEntryListenerException {

        for (CacheEntryEvent<? extends K, ? extends V> event : events) {
            try {
                IgniteEventDataBundle bundle = new IgniteEventDataBundle(event);
                if (logger.isDebug()) {
                    logger.debug("localListener] local event<" + event.getSource().getName() + "> [name= " + bundle.getCacheNamePrefixRemoved() + ", " + "key=" + bundle.getKey() + ", " + "oldVal=" + bundle.getOldValue() + ", " + "newVal=" + bundle.getNewValue());
                }

                if (SessionManager.TOPIC_CAHCE_NAME.equals(bundle.getCacheNamePrefixRemoved()) && EventType.EVT_CACHE_OBJECT_PUT == bundle.getEventType()) {

                    removeTopic(bundle);

                } else if (SessionManager.LOGIN_CAHCE_NAME.equals(bundle.getCacheNamePrefixRemoved()) && EventType.EVT_CACHE_OBJECT_REMOVED == bundle.getEventType()) {

                    if (logger.isWarn()) {
                        logger.warn("localListener] loginSession removed event[" + bundle.getKey() + "] start");
                    }
                    if (isWebSocketContainer(bundle)) {
                        closeWebSocket(bundle);
                    }

                } else if (SessionManager.LOGIN_CAHCE_NAME.equals(bundle.getCacheNamePrefixRemoved()) && EventType.EVT_CACHE_OBJECT_EXPIRED == bundle.getEventType()) {

                    if (logger.isWarn()) {
                        logger.warn("localListener] loginSession expired event[" + bundle.getKey() + "] start");
                    }
                    if (isWebSocketContainer_or_httpLoginContainer(bundle)) {
                        SessionStatusManager.getInstance().manageLoginStatus(bundle.getKey());
                        closeWebSocketWithLogoutTransaction(bundle);
                    }

                } else if (SessionManager.HTTP_CAHCE_NAME.equals(bundle.getCacheNamePrefixRemoved()) && EventType.EVT_CACHE_OBJECT_EXPIRED == bundle.getEventType()) {

                    if (logger.isWarn()) {
                        logger.warn("localListener] httpLogin expired event[" + bundle.getKey() + "] start");
                    }
                    if (isWebSocketContainer_or_httpLoginContainer(bundle)) {
                        removeLoginCacheWithLogoutTransaction(bundle, ChannelSessionFacade.LogoutType.AutoLogout);
                    }

                } else if (SessionManager.WEBSOCKER_CAHCE_NAME.equals(bundle.getCacheNamePrefixRemoved()) && EventType.EVT_CACHE_OBJECT_EXPIRED == bundle.getEventType()) {

                    if (logger.isWarn()) {
                        logger.warn("localListener] webSocketTimeout expired event[" + bundle.getKey() + "] start");
                    }
                    if (isHTTPLoginContainer(bundle)) {
                        removeLoginCacheWithLogoutTransaction(bundle, ChannelSessionFacade.LogoutType.WebSocketTimeout);
                    }

                }

            } catch (Exception e) {
                logger.error("ThinClientEventProcessor Error.", e);
                // not throw, continue processing
            }
        }
    }

    private void removeTopic(IgniteEventDataBundle bundle) {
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

    private boolean isWebSocketContainer(IgniteEventDataBundle bundle) {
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

    private boolean isWebSocketContainer_or_httpLoginContainer(IgniteEventDataBundle bundle) {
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

    private boolean isHTTPLoginContainer(IgniteEventDataBundle bundle) {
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

    private void closeWebSocket(IgniteEventDataBundle bundle) {
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession closeWebSocket[" + bundle.getKey() + "] start");
        }

        SessionVO sessionVo = bundle.getSessionVO();

        String adapterGroupName = sessionVo.getWsAdapterGroupName();

        try {
            executor.execute(() -> {
                ChannelSessionFacade.getInstance().closeWebSocketByAdapterGroupAndUserId(adapterGroupName,
                        bundle.getKey(), false, ChannelSessionFacade.LogoutType.AutoLogout);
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

    private void closeWebSocketWithLogoutTransaction(IgniteEventDataBundle bundle) {
        if (logger.isWarn()) {
            logger.warn(
                    "localListener] loginSession closeWebSocketWithLogoutTransaction[" + bundle.getKey() + "] start");
        }
        SessionVO sessionVo = bundle.getSessionVO();

        String adapterGroupName = sessionVo.getWsAdapterGroupName();

        try {
            executor.execute(() -> {
                ChannelSessionFacade.getInstance().closeWebSocketByAdapterGroupAndUserId(adapterGroupName,
                        bundle.getKey(), true, ChannelSessionFacade.LogoutType.AutoLogout);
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

    private void removeLoginCacheWithLogoutTransaction(IgniteEventDataBundle bundle, ChannelSessionFacade.LogoutType logoutType) {
        if (logger.isWarn()) {
            logger.warn("localListener] loginSession removeLoginCacheWithLogoutTransaction [" + bundle.getKey() + "] start");
        }

        SessionVO sessionVo = bundle.getSessionVO();
        try {
            executor.execute(() -> {
                ChannelSessionFacade.getInstance().logout(sessionVo.getLoginUserId(), sessionVo.getUuid(), true, logoutType);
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
