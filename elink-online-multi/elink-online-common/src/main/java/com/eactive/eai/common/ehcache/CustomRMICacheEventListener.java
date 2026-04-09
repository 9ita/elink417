package com.eactive.eai.common.ehcache;

import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.session.SessionManagerForEhcache;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.worker.Future;
import com.eactive.eai.common.worker.ResponseMap;

import org.ehcache.event.CacheEvent;
import org.ehcache.event.CacheEventListener;
import org.ehcache.event.EventType;

public class CustomRMICacheEventListener implements CacheEventListener<String, EAIMessage> {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	// topic remove를 SessionManager 쪽 public 메서드로 태우기 위해 owner를 들고 있음
	private final SessionManagerForEhcache owner;

	public CustomRMICacheEventListener(SessionManagerForEhcache owner) {
		this.owner = owner;
	}

	@Override
	public void onEvent(CacheEvent<? extends String, ? extends EAIMessage> event) {
		// 예전 notifyElementPut / notifyElementUpdated 대응
		if (event.getType() != EventType.CREATED && event.getType() != EventType.UPDATED) {
			return;
		}

		String guidKey = event.getKey();
		EAIMessage data = event.getNewValue();

		logger.debug("CustomRMICacheEventListener] onEvent[" + guidKey + "]");

		Future future = ResponseMap.getInstance().get(guidKey);
		if (future != null) {
			logger.debug("CustomRMICacheEventListener] onEvent[" + guidKey + "] put to Future");
			future.getSlot().put(data);
			owner.removeTopic(guidKey);
		}
	}
}
