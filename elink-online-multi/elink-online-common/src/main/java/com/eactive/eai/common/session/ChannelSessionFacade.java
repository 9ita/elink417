package com.eactive.eai.common.session;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;

import org.java_websocket.WebSocket;
import org.json.simple.JSONObject;

import com.eactive.eai.adapter.websocket.WebSocketSessionManager;
import com.eactive.eai.common.util.Logger;

public abstract class ChannelSessionFacade {
	
	public enum LogoutType {
		Logout, AutoLogout, ForceLogout, WebSocketTimeout, DateChange, ServerDown
	}

	protected volatile static ChannelSessionFacade instance;
	protected Logger logger;

	protected SessionManager sessionManager;
	protected WebSocketSessionManager webSocketSessionManager;

	protected SessionStatusManager sessionStatusManager;

	protected ExecutorService logoutRunnerExecutor;

	public ChannelSessionFacade(Logger logger, SessionManager sm, WebSocketSessionManager wsm,
								   SessionStatusManager ssm, ExecutorService executor) {
		this.logger = logger;
		this.sessionManager = sm;
		this.webSocketSessionManager = wsm;
		this.sessionStatusManager = ssm;
		this.logoutRunnerExecutor = executor;
	}

	// 싱글톤 접근 메서드
	public static ChannelSessionFacade getInstance() {
		if (instance == null) {
			synchronized (ChannelSessionFacade.class) {
				if (instance == null) {
					// 내부 팩토리를 통해 인스턴스 생성
					instance = ChannelSessionFacadeFactory.create();
				}
			}
		}
		return instance;
	}

	public abstract void login(String userId, String uuid, JSONObject resultJson) ;

	public abstract void logout(String userId, String uuid, boolean logoutTransaction, LogoutType logoutType) ;

	public abstract void logout(String userId, String uuid, boolean logoutTransaction, LogoutType logoutType, CountDownLatch latch) ;

	public abstract void removeFromLoginCache(String userId) ;

	public abstract void removeFromHttpCache(String uuid) ;

	public abstract void removeFromHttpCacheByUserId(String userId) ;

	public abstract void onAttachWebSocketSession(String adapterGroupName, WebSocket conn, String userId) ;

	public abstract void onDetachWebSocketSession(String adapterGroupName, WebSocket conn) ;

	public abstract void closeWebSocketByUserId(String userId, boolean logoutTransaction, LogoutType logoutType) ;

	public abstract void closeWebSocketByAdapterGroupAndUserId(String adapterGroupName, String userId, boolean logoutTransaction, LogoutType logoutType) ;

	public abstract void refreshLoginCache(String userId, SessionVO sessionVO) ;

	public abstract void refreshHttpLoginCache(String uuid, SessionVO sessionVO);

	public abstract void onDateChange() ;

	public abstract void onServerDown() ;

	protected abstract void removeAllLocalCache(boolean logoutTransaction, LogoutType logoutType) throws InterruptedException ;

	protected abstract void sendLogoutTransaction(String userId, String uuid, LogoutType logoutType) throws Exception ;
	
}
