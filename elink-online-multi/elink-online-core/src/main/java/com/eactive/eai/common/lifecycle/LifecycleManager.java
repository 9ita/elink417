package com.eactive.eai.common.lifecycle;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.errorcode.ErrorCodeHandler;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.Logger;

@Component
public class LifecycleManager implements Lifecycle {

	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private boolean started = false;
	private LifecycleSupport lifecycle = new LifecycleSupport(this);

	private List<Lifecycle> lifecycles;

	private List<LifecycleVO> lifecycleVos;

	private LifecycleListener listener;

	@Autowired
	private LifecycleDAO lifecycleDAO;

	@Autowired
	private ApplicationContext applicationContext;

	public void start() throws LifecycleException {

		if (started)
			throw new LifecycleException("RECEAICLC201");

		try {
			listener = new DefaultLifecycleListener();
			this.addLifecycleListener(listener);
			lifecycle.fireLifecycleEvent(STARTING_EVENT, this);

			lifecycles = new ArrayList<>();
			lifecycleVos = lifecycleDAO.getAllLifecycles();

			Collections.sort(lifecycleVos);

			initalizeLifecycles();

			lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
		} catch (Exception e) {
			throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICLC207"));
		} finally {
			started = true;
		}
	}

	private void initalizeLifecycles() {
		for (int i = 0; i < lifecycleVos.size(); i++) {
			LifecycleVO vo = lifecycleVos.get(i);
			try {
				if (vo.getLoadSequence() <= 0) {
					if (logger.isDebug()) {
						logger.debug(ExceptionUtil.make("RDCEAICLC205", vo.toString()));
					}
					continue;
				}

				Lifecycle lf = getLifecycleInstance(vo);
				lf.addLifecycleListener(listener);
				lf.start();
				lifecycles.add(lf);

			} catch (Exception e) {
				String code = "RECEAICLC206";
				if (logger.isError())
					logger.error(ExceptionUtil.make(code, ErrorCodeHandler.getMessage(code)), e);
			}
		}
	}

	private Lifecycle getLifecycleInstance(LifecycleVO vo)
			throws ClassNotFoundException, NoSuchMethodException, SecurityException, IllegalAccessException,
			IllegalArgumentException, InvocationTargetException, LifecycleException {
		if (logger.isInfo()) {
			logger.info("LifecycleManager] Start ==> " + vo);
		}
		Class<?> cl = Class.forName(vo.getLifecycleClass());
		Object obj = null;
		try {
			obj = applicationContext.getBean(cl);
		} catch (Exception e) {
			Method m = cl.getDeclaredMethod("getInstance");
			obj = m.invoke(null);
		}

		if (obj == null) {
			throw new LifecycleException("Fail to start the Lifecycle. - " + vo);
		}

		return (Lifecycle) obj;
	}

	public void stop() throws LifecycleException {
		if (!started)
			throw new LifecycleException("RECEAICLC203");
		lifecycle.fireLifecycleEvent(STOPING_EVENT, this);

		Lifecycle lf = null;
		for (int i = lifecycles.size() - 1; i >= 0; i--) {
			lf = lifecycles.get(i);
			if (!lf.isStarted())
				continue;

			String[] msgArgs = new String[1];
			msgArgs[0] = lf.getClass().getName();
			if (logger.isDebug())
				logger.debug(ExceptionUtil.make("RDCEAICLC208", msgArgs));

			try {
				lf.stop();
				lf.removeLifecycleListener(listener);
			} catch (Exception e) {
				String code = "RECEAICLC209";
				if (logger.isError())
					logger.error(ExceptionUtil.make(code, ErrorCodeHandler.getMessage(code)), e);
			}
		}

		this.lifecycleVos.clear();
		this.lifecycles.clear();

		started = false;
		lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
		this.removeLifecycleListener(this.listener);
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

	public void addLifecycle(LifecycleVO vo) {
		lifecycleVos.add(vo);
	}

	public void removeLifecycle(String lifecycleClass) {
		if (lifecycleVos == null) {
			return;
		}

		lifecycleVos.removeIf(lifecycleVo -> lifecycleClass.equalsIgnoreCase(lifecycleVo.getLifecycleClass()));
	}

	public List<LifecycleVO> getLifecycleVOList() {
		return lifecycleVos;
	}
}
