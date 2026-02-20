package com.eactive.eai.common.property;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.Lifecycle;
import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.lifecycle.LifecycleListener;
import com.eactive.eai.common.lifecycle.LifecycleSupport;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;

@Component
public class PropManager implements Lifecycle {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private LifecycleSupport lifecycle = new LifecycleSupport(this);

	private PropertyChangeSupport property = new PropertyChangeSupport(this);

	private Map<String, PropGroupVO> groups = new HashMap<>();

	private boolean started;

	@Autowired
	private PropertyDAO propertyDAO;
	
	private PropManager() {
	}

	public static PropManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(PropManager.class);
	}

	public void addPropertyChangeListener(PropertyChangeListener listener) {
		property.addPropertyChangeListener(listener);
	}

	public void removePropertyChangeListener(PropertyChangeListener listener) {
		property.removePropertyChangeListener(listener);
	}

	private PropertyChangeEvent createEvent(PropGroupVO source, String propertyName, Object oldValue, Object newValue) {
		return new PropertyChangeEvent(source, propertyName, oldValue, newValue);
	}

	public boolean isStarted() {
		return this.started;
	}

	public void start() throws LifecycleException {
		if (started)
			throw new LifecycleException("RECEAICPM201");

		lifecycle.fireLifecycleEvent(STARTING_EVENT, this);

		try {
			init();
		} catch (Exception e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICPM201"));
		}

		started = true;
		logger.info("PropManager] It is started.");
		lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
	}

	private void init() throws DAOException {
		this.groups = propertyDAO.getAllProperties();

	}

	public synchronized void reload() throws DAOException {
		if (logger.isWarn()) {
			logger.warn("PropManager] reload all Started ...");
		}
		init();
		if (logger.isWarn()) {
			logger.warn("PropManager] reload all finished ...");
		}
	}

	public synchronized void reload(String keyName) throws Exception {
		PropGroupVO vo = propertyDAO.getProperties(keyName);
		if (vo != null) {
			this.groups.put(keyName, vo);
			property.firePropertyChange(createEvent(vo, keyName, null, null));
		} else {
			throw new Exception("PropManager not found in Database : key[" + keyName + "]");
		}
	}

	public void stop() throws LifecycleException {
		if (!started)
			throw new LifecycleException("RECEAICPM203");

		lifecycle.fireLifecycleEvent(STOPING_EVENT, this);

		started = false;
		logger.info("PropManager] It is stopped.");
		lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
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

	public void addPropGroupVO(String name, String description) {
		groups.put(name, new PropGroupVO(name, description));
	}

	public PropGroupVO getPropGroupVO(String name) {
		return groups.get(name);
	}

	public String getProperty(String key) {

		return getProperty(com.eactive.eai.common.server.Keys.DEFAULT_SERVER, key);
	}

	public String getProperty(String group, String key) {
		PropGroupVO vo = groups.get(group);
		if (vo == null)
			return null;
		return vo.getProperty(key);
	}

	public String getProperty(String group, String key, String def) {
		PropGroupVO vo = groups.get(group);
		if (vo == null)
			return def;
		return vo.getProperty(key, def);
	}

	public Properties getProperties(String group) {
		PropGroupVO vo = groups.get(group);
		if (vo == null)
			throw new RuntimeException("Cannot find the Property Group in PropManager. - " + group);
		return vo.getProperties();
	}

	public boolean isContainProperties(String group) {
		PropGroupVO vo = groups.get(group);
		if (vo == null)
			return false;
		return true;
	}

	public void setProperty(String group, String key, String value) {
		PropGroupVO gvo = groups.get(group);
		String oldValue = gvo.getProperty(key);
		gvo.setProperty(key, value);

		// EVENET 발생!!
		if (!oldValue.equals(value)) {
			property.firePropertyChange(createEvent(gvo, key, oldValue, value));
		}
	}

	public void setPropGroupVO(String group, PropGroupVO vo) {
		groups.put(group, vo);
	}

	public void removePropGroupVO(String name) {
		groups.remove(name);
	}

	public String[] getAllPropGroupNames() {
		Iterator it = this.groups.keySet().iterator();
		String[] name = new String[this.groups.size()];
		for (int i = 0; it.hasNext(); i++) {
			name[i] = (String) it.next();
		}

		Arrays.sort(name);
		return name;
	}
}
