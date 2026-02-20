package com.eactive.eai.common.stdmessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import com.eactive.eai.common.DeveloperReload;
import com.eactive.eai.common.PreReload;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.Lifecycle;
import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.lifecycle.LifecycleListener;
import com.eactive.eai.common.lifecycle.LifecycleSupport;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.message.StandardMessage;

@Component
public class STDMessageManager implements Lifecycle, DeveloperReload, PreReload {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Autowired
	STDMessageDAO sTDMessageDAO;

	private HashMap<String, StandardMessage> headers = new HashMap<>();
	private HashMap<String, StandardMessage> headersForPathVariables = new HashMap<>();
	private final AtomicReference<Map<String, StandardMessage>> tempMapRef = new AtomicReference<>();
	private final AtomicReference<Map<String, StandardMessage>> tempForPathVariablesMapRef = new AtomicReference<>();

	private boolean started;
	private LifecycleSupport lifecycle = new LifecycleSupport(this);

	public static STDMessageManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(STDMessageManager.class);
	}

	public void start() throws LifecycleException {
		if (started)
			throw new LifecycleException("RECEAICKE201");

		lifecycle.fireLifecycleEvent(STARTING_EVENT, this);
		try {
			init();
		} catch (Exception e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICKE202"));
		}
		started = true;
		lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
	}

	private void init() throws Exception {
		headers = sTDMessageDAO.getAllSTDMessages();
		headersForPathVariables.clear();
		for (Map.Entry<String, StandardMessage> entry : headers.entrySet()) {
			if (isPathVariable(entry.getKey())) {
				headersForPathVariables.put(entry.getKey(), entry.getValue());
			}
		}
	}

	public static boolean isPathVariable(String key) {
		return StringUtils.containsAny(key, '*', '{', '?');
	}

	public synchronized void reload() throws Exception {
		if (logger.isWarn()) {
			logger.warn("STDMessageManager] reload all Started ...");
		}
		init();
		if (logger.isWarn()) {
			logger.warn("STDMessageManager] reload all finished ...");
		}
	}

	public synchronized void reload(String keyName) throws Exception {
		StandardMessage msg = sTDMessageDAO.getSTDMessage(keyName);
		if (msg != null) {
			headers.put(keyName, msg);
			if (isPathVariable(keyName)) {
				headersForPathVariables.put(keyName, msg);
			}
		} else {
			throw new Exception("STDMessage not found in Database : key[" + keyName + "]");
		}
	}

	public void stop() throws LifecycleException {
		if (!started)
			throw new LifecycleException("RECEAICKE203");

		lifecycle.fireLifecycleEvent(STOPING_EVENT, this);

		started = false;
		lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
	}

	public boolean isStarted() {
		return this.started;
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

	public StandardMessage getSTDMessage(String bwkSvcKey) {
		StandardMessage stdmessage = (StandardMessage) headers.get(bwkSvcKey);
		try {
			if (stdmessage != null) {
				stdmessage = (StandardMessage) stdmessage.clone();
			}
			return stdmessage;
		} catch (Exception e) {
			throw new RuntimeException(ExceptionUtil.getErrorCode(e, "RECEAIEMM204"));
		}
	}

	public StandardMessage getSTDMessageForPathVariable(String bwkSvcKey) {
		String matchedKey = getMatchedPathVariable(bwkSvcKey);
		if (matchedKey != null) {
			return getSTDMessage(matchedKey);
		} else {
			return null;
		}
	}

	public String getMatchedPathVariable(String bwkSvcKey) {
		AntPathMatcher matcher = new AntPathMatcher();
		for (String key : headersForPathVariables.keySet()) {
			if (matcher.match(key, bwkSvcKey)) {
				return key;
			}
		}
		return null;
	}

	public String[] getAllSTDMessageKeys() {
		String[] ks = new String[this.headers.size()];
		Iterator<String> it = this.headers.keySet().iterator();
		for (int i = 0; it.hasNext(); i++) {
			ks[i] = (String) it.next();
		}
		Arrays.sort(ks);
		return ks;
	}

	public ArrayList<StandardMessage> getAllSTDMessages() {
		ArrayList<StandardMessage> al = new ArrayList<>();
		Iterator<StandardMessage> it = this.headers.values().iterator();
		while (it.hasNext()) {
			al.add(it.next());
		}
		return al;
	}

	public void addSTDMessage(StandardMessage msg) {
		this.headers.put(msg.getServiceKey(), msg);

		if (isPathVariable(msg.getServiceKey())) {
			headersForPathVariables.put(msg.getServiceKey(), msg);
		}
	}

	public synchronized void removeSTDMessage(String bwkSvcKey) {
		this.headers.remove(bwkSvcKey);
		this.headersForPathVariables.remove(bwkSvcKey);
	}
	public synchronized void preloadSync() {
		Map<String, StandardMessage> tempMap = new HashMap<>();
		try {
			tempMap = sTDMessageDAO.getAllSTDMessages();
		}catch (Exception e){
			throw new RuntimeException(ExceptionUtil.getErrorCode(e, "RECEAICMM202"));
		}
		Map<String, StandardMessage> tempForPathVariablesMap = new HashMap<>();
		for (Map.Entry<String, StandardMessage> entry : tempMap.entrySet()) {
			if (isPathVariable(entry.getKey())) {
				tempForPathVariablesMap.put(entry.getKey(), entry.getValue());
			}
		}

		if (!tempMapRef.compareAndSet(null, tempMap)) {
			throw new IllegalStateException("Already preloading");
		}
		if (!tempForPathVariablesMapRef.compareAndSet(null, tempForPathVariablesMap)) {
			throw new IllegalStateException("Already preloading");
		}


	}

	public synchronized void finalizeLoad() {
		Map<String, StandardMessage> loaded = tempMapRef.getAndSet(null);
		if (loaded == null) {
			throw new IllegalStateException("Nothing to finalize");
		}
		Map<String, StandardMessage> subLoaded = tempForPathVariablesMapRef.getAndSet(null);
		if (subLoaded == null) {
			throw new IllegalStateException("Nothing to finalize");
		}

		headers = new HashMap<>(loaded);
		headersForPathVariables = new HashMap<>(subLoaded);

	}
}
