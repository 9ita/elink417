package com.eactive.eai.common.session;

import com.eactive.eai.adapter.websocket.WebSocketSessionManager;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.property.PropertyLoginKeys;
import com.eactive.eai.common.util.Logger;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


class ChannelSessionFacadeFactory {
    private static final Integer DEFAULT_LOGOUT_MIN_THREAD_COUNT = 10;

    static ChannelSessionFacade create() {
        ChannelSessionFacade instance = null;
        PropManager pManager = PropManager.getInstance();
        String channelSessionClass = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.CHANNEL_SESSION_CLASS,"");
        Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
        SessionManager sm = SessionManager.getInstance();
        WebSocketSessionManager wsm = WebSocketSessionManager.getInstance();
        SessionStatusManager ssm = SessionStatusManager.getInstance();

        // Executor 설정 로직
        ExecutorService executor = null;

        if (pManager.isContainProperties(PropertyLoginKeys.LOGIN)) {
            Properties loginProp = pManager.getProperties(PropertyLoginKeys.LOGIN);
            int logoutMaxThreadCount = Integer.parseInt(loginProp.getProperty(PropertyLoginKeys.LOGOUT_MAX_THREAD, "30"));
            int logoutMinThreadCount = logoutMaxThreadCount < DEFAULT_LOGOUT_MIN_THREAD_COUNT ? logoutMaxThreadCount : DEFAULT_LOGOUT_MIN_THREAD_COUNT;
            int logoutMaxQueueSize = Integer.parseInt(loginProp.getProperty(PropertyLoginKeys.LOGOUT_MAX_QUEUE, "500"));

            executor = new ThreadPoolExecutor(
                    logoutMinThreadCount, logoutMaxThreadCount, 60000L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(logoutMaxQueueSize), new CustomizableThreadFactory("LogoutRunner-"));

        }

        if (StringUtils.isNotBlank(channelSessionClass)){
            try{
                instance = (ChannelSessionFacade) Class.forName(channelSessionClass)
                        .getDeclaredConstructor(Logger.class, SessionManager.class, WebSocketSessionManager.class,
                                SessionStatusManager.class, ExecutorService.class)
                        .newInstance(logger, sm, wsm, ssm, executor);
            }catch(Exception e){
                instance = new DefaultChannelSessionFacade(logger, sm, wsm, ssm, executor);
            }
        }else{
            instance = new DefaultChannelSessionFacade(logger, sm, wsm, ssm, executor);
        }
        return instance;
    }

}