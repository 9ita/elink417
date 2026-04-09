package com.eactive.eai.common.session;

import com.eactive.eai.common.property.PropertyLoginKeys;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.logger.EAIDBLogControl;
import com.eactive.eai.common.sessioninfo.SessionInfoDAO;
import com.eactive.eai.common.sessioninfo.SessionInfoVO;
import com.eactive.eai.common.sessioninfo.SessionInfoVO.Status;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;

@Component
public class SessionStatusManager {

	private static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);

//	private static SessionStatusManager instance;

	@Autowired
	SessionInfoDAO sessionInfoDAO;

	private SessionStatusManager() {
	}

	public static SessionStatusManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(SessionStatusManager.class);
	}

	public void manageStatus(SessionInfoVO sessionInfoVO) {

		if (EAIDBLogControl.isEnable()) {
			try {
				sessionInfoDAO.upsertSessionInfo(sessionInfoVO);
			} catch (Exception e) {
				if (logger.isError()) {
					logger.error("Insert Session DB ERROR. - " + sessionInfoVO.getUserId(), e);
				}
				String message = e.getMessage();
				if( "ConnectionError".equals(message)
						|| StringUtils.contains(message, "JDBCConnectionException")) {
					EAIDBLogControl.setEnable(false);
				}
			}
		} else {
			if (logger.isError()) {
				logger.error("EAIDBLogControl is not enable - " + sessionInfoVO.getUserId());
			}
		}

	}

	public void manageLoginStatus(String userId) {
		SessionVO login = SessionManager.getInstance().getLogin(userId);
		Status status = login == null ? SessionInfoVO.Status.inactive : SessionInfoVO.Status.active;
		SessionInfoVO sessionInfoVO = new SessionInfoVO(userId);
		sessionInfoVO.setSessionStatus(status);

		/** upsert **/
		manageStatus(sessionInfoVO);
	}

	public void manageLoginStatusWithUUID(SessionVO session) {

		SessionVO login = SessionManager.getInstance().getHttpLogin(session.getUuid());
		Status status = login == null ? SessionInfoVO.Status.inactive : SessionInfoVO.Status.active;

		String customUserId = null;
		if (login != null){
			customUserId = PropertyLoginKeys.getCustomUserId(login.getLoginUserId(),login.getUuid());
		}else{
			customUserId = PropertyLoginKeys.getCustomUserId(session.getLoginUserId(),session.getUuid());
		}

		SessionInfoVO sessionInfoVO = new SessionInfoVO(customUserId);
		sessionInfoVO.setSessionId(session.getUuid());
		sessionInfoVO.setSessionStatus(status);

		/** upsert **/
		manageStatus(sessionInfoVO);
	}
	public void manageWebSocketStatus(String userId, Status status) {
		SessionInfoVO sessionInfoVO = new SessionInfoVO(userId);//TODO userId customUserId 인지 확인 필요
		sessionInfoVO.setWsocSessionStatus(status);

		/** upsert **/
		manageStatus(sessionInfoVO);
	}

}
