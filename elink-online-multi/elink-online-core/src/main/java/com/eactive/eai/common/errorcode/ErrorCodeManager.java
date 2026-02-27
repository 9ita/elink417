package com.eactive.eai.common.errorcode;

import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.Lifecycle;
import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.lifecycle.LifecycleListener;
import com.eactive.eai.common.lifecycle.LifecycleSupport;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ErrorCodeManager implements Lifecycle {

	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private Map<String, ErrorCodeVO> messages = new HashMap<>();
	private LifecycleSupport lifecycle = new LifecycleSupport(this);
	private boolean started;

	@Autowired
	private ErrorCodeDAO errorCodeDAO;

	public static ErrorCodeManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(ErrorCodeManager.class);
	}

	public void start() throws LifecycleException {
		if (started)
			throw new LifecycleException("RECEAICCM201");

		lifecycle.fireLifecycleEvent(STARTING_EVENT, this);
		messages = null;

		try {
			init();
		} catch (Exception e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICCM202"));
		}

		started = true;
		lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
	}

	private void init() throws Exception {
		messages = errorCodeDAO.getMessages();
	}

	public void stop() throws LifecycleException {
		if (!started)
			throw new LifecycleException("RECEAICCM203");

		lifecycle.fireLifecycleEvent(STOPING_EVENT, this);
		messages.clear();
		started = false;
		logger.info("ErrorCodeManager] It is stopped.");
		lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
	}

	public boolean isStarted() {
		return this.started;
	}

	public String getMessage(String code) {
		if (code == null)
			return null;
		ErrorCodeVO vo = messages.get(code);
		if (vo == null) {
			return "EAI 내부 시스템 오류";
		}
		String msg = vo.getMsgTxt();
		return (msg == null) ? "UNDEFINE" : msg;
	}

	public String getMessageEtc(String code) {
		if (code == null)
			return null;
		ErrorCodeVO vo = messages.get(code);
		if (vo == null) {
			return "EAI 내부 시스템 오류";
		}
		String msgEtc = vo.getMsgEtc();
		return (msgEtc == null) ? "UNDEFINE" : msgEtc;
	}

	public ErrorCodeVO getMessageVO(String code) {
		if (code == null)
			return null;
		return messages.get(code);
	}

	public void setMessage(ErrorCodeVO vo) {
		if (vo != null) {
			messages.put(vo.getMsgKey(), vo);
		}
	}

	public void removeMessage(String code) {
		messages.remove(code);
	}

	public String[] getAllCodes() {
		return messages.keySet().toArray(new String[0]);
	}

	public Map<String, ErrorCodeVO> getAllCodeMessages() {
		return this.messages;
	}

	public synchronized void reload() throws Exception {
		init();
	}

	public synchronized void reload(String key) throws Exception {
		ErrorCodeVO vo = errorCodeDAO.getMessages(key);

		if (vo != null) {
			this.messages.put(key, vo);
		} else {
			throw new Exception("CodeMessageManager not found in Database : key[" + key + "]");
		}
	}

	public void addLifecycleListener(LifecycleListener listener) {
		lifecycle.addLifecycleListener(listener);
	}

	public LifecycleListener[] findLifecycleListeners() {
		return lifecycle.findLifecycleListeners();
	}

	public void removeLifecycleListener(LifecycleListener listener) {
		lifecycle.removeLifecycleListener(listener);
	}
}
