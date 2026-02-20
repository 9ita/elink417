package com.eactive.eai.common.authoutbound;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.AdapterPropManager;
import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.authoutbound.OutboundOAuthCredentialDao;
import com.eactive.eai.authoutbound.OutboundOAuthCredentialVo;
import com.eactive.eai.authoutbound.client.HttpClientAccessTokenServiceByDB;
import com.eactive.eai.authoutbound.client.HttpClientAccessTokenServiceFactoryByDB;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.Lifecycle;
import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.lifecycle.LifecycleListener;
import com.eactive.eai.common.lifecycle.LifecycleSupport;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;
import com.openbanking.eai.common.token.AccessTokenVO;

/**
 * 1. 기능 : Access 토큰 정보를 DB로 부터 로딩하고 만료시 재발급 정보를 메모리에 관리하는 Manager 클래스 2. 처리 개요
 * : DB 프로퍼티 정보에 저장된 Access 토큰 정보를 메모리에 로딩하거나 재발급 관리한다. * - 3. 주의사항
 *
 * @author :
 * @version : v 1.0.0
 * @see : 관련 기능을 참조
 * @since : :
 */
@Component
public class AccessTokenManagerByDB implements Lifecycle {
	/**
	 * Default Logger
	 */
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	/**
	 * LifecyleSupport object
	 */
	private LifecycleSupport lifecycle = new LifecycleSupport(this);

	/**
	 * 기동 여부
	 */
	private boolean started;

	/**
	 * 토큰 정보를 저장하는 collection
	 */
	private HashMap<String, AccessTokenVO> tokens;

	/**
	 * 인증 정보를 저장하는 Map
	 */
	private Map<String, OutboundOAuthCredentialVo> outboundOAuthCredentialVos;

	@Autowired
	OutboundOAuthCredentialDao outboundOAuthCredentialDao;

	private ScheduledExecutorService scheduler;
	private Map<String, ScheduledFuture<?>> scheduledTasks;
	private Set<String> runningTasks;
	private static final long TASK_TIMEOUT_SECONDS = 30;

	private static final int TOKEN_SCHEDULER_THREAD_POOL_SIZE = 30;
	
	public static final String CACHE_TYPE_CLUSTER = "cluster"; // ignite SessionManager 이용
	// cluster cache 사용시 한개의 서버에서만 토큰을 받아오게
	// instance별로 딜레이타임적용(초)
	public static final int EXEC_INITIAL_DELAY_PER_INSTANCE = 10;

	public AccessTokenManagerByDB() {
		tokens = new HashMap<>();
		scheduledTasks = new ConcurrentHashMap<>();
		outboundOAuthCredentialVos = new HashMap<>();
		runningTasks = Collections.newSetFromMap(new ConcurrentHashMap<>());
		scheduler = Executors.newScheduledThreadPool(TOKEN_SCHEDULER_THREAD_POOL_SIZE);
	}

	/**
	 * 1. 기능 : AccessTokenManager Singleton Object를 반환하는 getter method 2. 처리 개요 :
	 * AccessTokenManager Singleton Object를 반환한다. - 3. 주의사항
	 *
	 * @param
	 * @return
	 * @exception
	 **/
	public static AccessTokenManagerByDB getInstance() {
		return ApplicationContextProvider.getContext().getBean(AccessTokenManagerByDB.class);
	}

	/**
	 * 1. 기능 : AccessTokenManager의 초기화 여부를 반환하는 getter 메서드 2. 처리 개요 :
	 * AccessTokenManager의 초기화 여부를 반환한다. 3. 주의사항
	 *
	 * @return 초기화 여부
	 **/
	public boolean isStarted() {
		return this.started;
	}

	public void start() throws LifecycleException {
		if (started)
			throw new LifecycleException("RECEAICPM201");

		lifecycle.fireLifecycleEvent(STARTING_EVENT, this);

		try {
			tokens.clear();
			// ignite clear x
			init();
		} catch (Exception e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICPM201"));
		}

		started = true;
		if (logger.isWarn()) {
			logger.warn("Service started successfully");
		}
		lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
	}

	private void init() throws Exception {
		List<OutboundOAuthCredentialVo> OutboundOAuthCredentialVos = outboundOAuthCredentialDao
				.getAllOutboundOAuthCredentials();
		logger.info("Initializing with {} credential configurations", OutboundOAuthCredentialVos.size());

		for (OutboundOAuthCredentialVo outboundOAuthCredentialVo : OutboundOAuthCredentialVos) {
			startToken(outboundOAuthCredentialVo);
			outboundOAuthCredentialVos.put(outboundOAuthCredentialVo.getAdapterGroupName(), outboundOAuthCredentialVo);
		}
	}

	public void stop() throws LifecycleException {
		if (!started)
			throw new LifecycleException("RECEAICPM203");

		lifecycle.fireLifecycleEvent(STOPING_EVENT, this);

		// 모든 스케줄된 작업 중지
		scheduledTasks.forEach((name, future) -> {
			future.cancel(true);
			logger.warn("Task stopped for adapter group: {}", name);
		});
		scheduledTasks.clear();

		// 실행 중인 작업 세트 클리어
		runningTasks.clear();

		// 스케줄러 종료
		scheduler.shutdown();
		try {
			if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
				scheduler.shutdownNow();
				logger.warn("Forced shutdown of scheduler after timeout");
			}
		} catch (InterruptedException e) {
			scheduler.shutdownNow();
			logger.error("Scheduler shutdown interrupted", e);
		}

		this.tokens = null;
		started = false;

		if (logger.isWarn()) {
			logger.warn("Service stopped successfully");
		}
		lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
	}

	public synchronized void refresh(OutboundOAuthCredentialVo outboundOAuthCredentialVo) throws Exception {
		String adapterGroupName = outboundOAuthCredentialVo.getAdapterGroupName();
		logger.info("Starting refresh for adapter group: {}", adapterGroupName);

		// 기존 스케줄러 작업 취소
		stopToken(adapterGroupName);

		// 인증 정보 갱신
		outboundOAuthCredentialVos.put(adapterGroupName, outboundOAuthCredentialVo);

		if ("N".equals(outboundOAuthCredentialVo.getUseYn())) {
			logger.info("Token task disabled for adapter group: {}", adapterGroupName);
			return;
		}

		// Y인 경우 새로운 스케줄러 작업 시작
		logger.info("Restarting token task for adapter group: {}", adapterGroupName);
		startToken(outboundOAuthCredentialVo);
	}

	public void startToken(final OutboundOAuthCredentialVo outboundOAuthCredentialVo) {
		if (!"Y".equals(outboundOAuthCredentialVo.getUseYn())) {
			logger.debug("Token task not started - disabled for adapter group: {}",
					outboundOAuthCredentialVo.getAdapterGroupName());
			return;
		}

		final String adapterGroupName = outboundOAuthCredentialVo.getAdapterGroupName();
		if (scheduledTasks.containsKey(adapterGroupName)) {
			logger.warn("Token task not started - already scheduled for adapter group: {}", adapterGroupName);
			return;
		}

		long interval = outboundOAuthCredentialVo.getIntervalSec() > 0 ? outboundOAuthCredentialVo.getIntervalSec()
				: 1 * 60 * 60;

		logger.info("Starting token task for adapter group: {} with interval: {} seconds", adapterGroupName, interval);

		Runnable periodicTask = () -> executeTokenTask(adapterGroupName, outboundOAuthCredentialVo);

		long initialDelay = 0; // 즉시 첫 실행
		if (StringUtils.equals(outboundOAuthCredentialVo.getTokenSyncType(), CACHE_TYPE_CLUSTER)) {
			try {
				initialDelay = (EAIServerManager.getInstance().getLocalServerOrder() - 1)
						* EXEC_INITIAL_DELAY_PER_INSTANCE;
			} catch (Exception e) {
				logger.error("EAIServerManager.getInstance().getLocalServerOrder() error");
			}
		}
		ScheduledFuture<?> scheduledTask = scheduler.scheduleAtFixedRate(periodicTask, initialDelay, interval,
				TimeUnit.SECONDS);

		scheduledTasks.put(adapterGroupName, scheduledTask);
	}

	private void executeTokenTask(String adapterGroupName, OutboundOAuthCredentialVo credential) {
		if (!runningTasks.add(adapterGroupName)) {
			logger.info("Task skipped - already running for adapter group: {}", adapterGroupName);
			return;
		}

		logger.debug("Starting token task for adapter group: {}", adapterGroupName);
		try {
			Future<?> future = scheduler.submit(() -> {
				try {
					logger.debug("Executing token issuance for adapter group: {}", adapterGroupName);

					// 현재 토큰 가져오기
					AccessTokenVO accessToken = getCachedToken(adapterGroupName, credential);

					// 다음 스케줄 시간 계산
					long intervalTime = System.currentTimeMillis() + (credential.getIntervalSec() * 1000);
					// 토큰이 없거나, 다음 스케줄 시간 전에 만료될 경우 재발급
					if (accessToken == null) {
						issueToken(credential, false);
					} else if (accessToken.getExpiration() != null) {
						// 토큰이 있고 만료시간이 설정 된 경우
						if (accessToken.getExpiration().before(new Date(intervalTime))) {
							// 다음 스케줄 전에 토큰이 만료되는 경우 재발급
							issueToken(credential, true);
						} else {
							// 토큰이 아직 유효한 경우
							logger.debug(
									"Token still valid until next schedule for adapter group: {}, expiration date: {}",
									adapterGroupName, accessToken.getExpiration());
						}
					} else {
						// 토큰이 있지만 만료 시간이 없는 경우
						logger.debug("Token exists but expiration time is null for adapter group: {}",
								adapterGroupName);
					}

					logger.debug("Token issuance completed for adapter group: {}", adapterGroupName);
				} catch (Exception e) {
					logger.error("Token issuance failed for adapter group: {}", adapterGroupName, e);
				}
			});

			try {
				future.get(TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
			} catch (TimeoutException e) {
				logger.error("Task timed out for adapter group: {}", adapterGroupName);
				future.cancel(true);
			} catch (Exception e) {
				logger.error("Task execution failed for adapter group: {}", adapterGroupName, e);
			}
		} finally {
			runningTasks.remove(adapterGroupName);
			logger.debug("Token task completed for adapter group: {}", adapterGroupName);
		}
	}

	private void issueToken(OutboundOAuthCredentialVo outboundOAuthCredentialVo, boolean isTokenExpiredWithinInterval)
			throws Exception {
		String adapterGroupName = outboundOAuthCredentialVo.getAdapterGroupName();
		boolean isExpired = true;
		
		AccessTokenVO vo = getCachedToken(adapterGroupName, outboundOAuthCredentialVo);
		if (vo != null) {
			isExpired = vo.isExpired();
		}
		logger.debug("Token status for adapter group: {}, expired: {}, isTokenExpiredWithinInterval: {}",
				adapterGroupName, isExpired, isTokenExpiredWithinInterval);

		if (isExpired || isTokenExpiredWithinInterval) {
			logger.info("Issuing new token for adapter group: {}", adapterGroupName);
			removeCachedToken(adapterGroupName, outboundOAuthCredentialVo);

			AdapterGroupVO gvo = AdapterManager.getInstance().getAdapterGroupVO(adapterGroupName);

			if (gvo != null && gvo.getAdapters().hasNext()) {
				AdapterVO avo = gvo.getAdapters().next();
				Properties properties = AdapterPropManager.getInstance().getProperties(avo.getPropGroupName());
				String type = outboundOAuthCredentialVo.getTokenIssuanceClass();

				HttpClientAccessTokenServiceByDB service = HttpClientAccessTokenServiceFactoryByDB.createFactory(type);
				if (service != null) {
					logger.debug("Executing token service of type: {} for adapter group: {}", type, adapterGroupName);
					AccessTokenVO accessToken = (AccessTokenVO) service.execute(adapterGroupName, properties,
							outboundOAuthCredentialVo);
					putCachedToken(adapterGroupName, accessToken, outboundOAuthCredentialVo);
					logger.info("New token issued successfully for adapter group: {}", adapterGroupName);
				} else {
					logger.warn("Token service not found for type: {} and adapter group: {}", type, adapterGroupName);
				}
			} else {
				logger.warn("No valid adapter configuration found for adapter group: {}", adapterGroupName);
			}
		}
	}

	public void stopToken(String adapterGroupName) {
		ScheduledFuture<?> task = scheduledTasks.remove(adapterGroupName);
		if (task != null) {
			task.cancel(true);
			logger.warn("Token task stopped for adapter group: {}", adapterGroupName);
		}

		AccessTokenVO vo = tokens.remove(adapterGroupName);
		if (vo == null) {
			SessionManager.getInstance().removeOutboundToken(adapterGroupName);
		}

		logger.debug("Token removed for adapter group: {}", adapterGroupName);
	}

	public void refresh(String adapterGroupName) throws Exception {
		refresh(outboundOAuthCredentialDao.getOutboundOAuthCredential(adapterGroupName));
	}

	/**
	 * 1. 기능 : LifecycleListener를 등록하는 메서드 2. 처리 개요 : LifecycleListener를 등록한다. 3.
	 * 주의사항
	 *
	 * @param listener LifecycleEvent를 수신한 LifecycleListener
	 **/
	public void addLifecycleListener(LifecycleListener listener) {
		lifecycle.addLifecycleListener(listener);
	}

	/**
	 * 1. 기능 : 등록된 LifecycleListener 리스트를 반환하는 메서드 2. 처리 개요 : 등록된 LifecycleListener
	 * 리스트를 반환하다. 3. 주의사항
	 *
	 * @return 등록된 LifecycleListener 리스트
	 **/
	public LifecycleListener[] findLifecycleListeners() {
		return lifecycle.findLifecycleListeners();
	}

	/**
	 * 1. 기능 : 등록된 LifecycleListener를 삭제하는 메서드 2. 처리 개요 : 파라미터의 LifecycleListener를
	 * 삭제한다. 3. 주의사항
	 *
	 * @param listener 삭제할 LifecycleListener
	 **/
	public void removeLifecycleListener(LifecycleListener listener) {
		lifecycle.removeLifecycleListener(listener);
	}

	public boolean isOAuthCredentialRegistered(String adapterGroupName) {
		OutboundOAuthCredentialVo outboundOAuthCredentialVo = outboundOAuthCredentialVos.get(adapterGroupName);
		return outboundOAuthCredentialVo != null && "Y".equals(outboundOAuthCredentialVo.getUseYn());
	}

	/**
	 * 1. 기능 : Access 토큰 정보를 반환하는 메서드 2. 처리 개요 : Access 토큰 정보를 반환한다. - 3. 주의사항
	 *
	 * @return Access 토큰 정보
	 **/
	public AccessTokenVO getAccessTokenVO(String adapterGroupName) {
		AccessTokenVO accessToken = null;

		try {
			accessToken = tokens.get(adapterGroupName);
			if (accessToken == null) {
				accessToken = SessionManager.getInstance().getOutboundToken(adapterGroupName);
			}
		} catch (Exception e) {
			if (logger.isError())
				logger.error("토큰을 찾을 수 없습니다. [" + adapterGroupName + "] ", e);
		}

		return accessToken;
	}

//	/**
//	 * 1. 기능 : Access 토큰 값를 반환하는 메서드 2. 처리 개요 : Access 토큰 값를 반환한다. - 3. 주의사항
//	 *
//	 * @return accessToken 값
//	 **/
//	public String getAccessToken(String adapterGroupName) {
//		String accessToken = null;
//
//		try {
//			accessToken = tokens.get(adapterGroupName).getAccessToken();
//		} catch (Exception e) {
//			if (logger.isError())
//				logger.error("토큰을 찾을 수 없습니다. [" + adapterGroupName + "] ", e);
//		}
//
//		return accessToken;
//	}

	/**
	 * 1. 기능 : Access 토큰를 삭제하는 메서드 2. 처리 개요 : Access 토큰를 삭제한다. - 3. 주의사항
	 *
	 **/
	public void removeAccessTokenVO(String adapterGroupName) {
		// 스케줄러 작업 중지 및 토큰 제거
		stopToken(adapterGroupName);
		// OAuth 인증 정보 제거
		outboundOAuthCredentialVos.remove(adapterGroupName);
	}

	/**
	 * 1. 기능 : Access 토큰를 재발급하는 메서드 2. 처리 개요 : Access 토큰를 재발급한다. - 3. 주의사항
	 *
	 **/
	public synchronized AccessTokenVO retryAccessTokenVO(String adapterGroupName, Properties properties,
			String oldToken) throws Exception {

		AccessTokenVO accessToken = getAccessTokenVO(adapterGroupName);

		// 동시 요청이 발생할 경우 synchronized 처리를 했기때문에 토큰을 다시 한번 체크한다.
		if (accessToken == null || accessToken.isExpired()
				|| StringUtils.equals(accessToken.getAccessToken(), oldToken)) {

			if (isOAuthCredentialRegistered(adapterGroupName) == false) {
				throw new Exception("There is no OAuthCredentialRegistered information, or whether to use it is 'N'.");
			}

			OutboundOAuthCredentialVo outboundOAuthCredentialVo = outboundOAuthCredentialVos.get(adapterGroupName);
			HttpClientAccessTokenServiceByDB service = HttpClientAccessTokenServiceFactoryByDB
					.createFactory(outboundOAuthCredentialVo.getTokenIssuanceClass());
			if (service != null) {
				accessToken = (AccessTokenVO) service.execute(adapterGroupName, properties, outboundOAuthCredentialVo);
			}
			putCachedToken(adapterGroupName, accessToken, outboundOAuthCredentialVo);
		}

		return accessToken;
	}
	
	private AccessTokenVO getCachedToken(String adapterGroupName, OutboundOAuthCredentialVo credential) {
		AccessTokenVO accessToken = null;

		try {
			if (StringUtils.equals(credential.getTokenSyncType(), CACHE_TYPE_CLUSTER)) {
				accessToken = SessionManager.getInstance().getOutboundToken(adapterGroupName);
			} else {
				accessToken = tokens.get(adapterGroupName);
			}
		} catch (Exception e) {
			logger.error("토큰을 찾을 수 없습니다. [" + adapterGroupName + "] ", e);
		}

		return accessToken;
	}
	
	private void removeCachedToken(String adapterGroupName, OutboundOAuthCredentialVo credential) {
		if (StringUtils.equals(credential.getTokenSyncType(), CACHE_TYPE_CLUSTER)) {
			SessionManager.getInstance().removeOutboundToken(adapterGroupName);
		} else {
			tokens.remove(adapterGroupName);
		}
	}
	
	private void putCachedToken(String adapterGroupName, AccessTokenVO accessToken,
			OutboundOAuthCredentialVo credential) {
		if (StringUtils.equals(credential.getTokenSyncType(), CACHE_TYPE_CLUSTER)) {
			SessionManager.getInstance().putOutboundToken(adapterGroupName, accessToken);
		} else {
			tokens.put(adapterGroupName, accessToken);
		}
	}
	
	public OutboundOAuthCredentialVo getOutboundOAuthCredentialVo(String adapterGroupName) {
		return outboundOAuthCredentialVos.get(adapterGroupName);
	}
}
