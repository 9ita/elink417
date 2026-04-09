package com.eactive.eai.common.util;

import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import jakarta.transaction.UserTransaction;

import com.eactive.eai.common.exception.ExceptionUtil;

public class ServiceLocator {
	/** Eai Logger */
	static private Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
	/** jakarta.transaction.UserTransaction */
	final static String USER_TRANSACTION = "jakarta.transaction.UserTransaction";
	/** weblogic.common.T3Services */
	final static String WEBLOGIC_T3_SERVICES = "weblogic.common.T3Services";
	/** weblogic.jndi.WLInitialContextFactory */
	final static String WEBLOGIC_INITIAL_CONTEXT_FACTORY = "weblogic.jndi.WLInitialContextFactory";
	/** WebLogic t3 url */
	// protected static String WEBLOGIC_T3_URL;

	/** ServiceLocator singleton object */
	private static ServiceLocator instance;

	/** JNDI Context object */
	private InitialContext initial;

	/** caching을 위한 collection object */
	private Map cache;

	protected ServiceLocator() throws ServiceLocatorException {
		try {
			initial = new InitialContext();
			cache = Collections.synchronizedMap(new HashMap());
		} catch (NamingException e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL101"));
		} catch (Exception e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL102"));
		}
	}

	public static synchronized ServiceLocator getInstance() throws ServiceLocatorException {
		if (instance == null) {
			instance = new ServiceLocator();
			return instance;
		} else {
			return instance;
		}
	}

	public DataSource getDataSource(String dataSourceName) throws ServiceLocatorException {
		DataSource dataSource = null;

		try {
			if (cache.containsKey(dataSourceName)) {
				dataSource = (DataSource) cache.get(dataSourceName);
			} else {
				String jndiName = dataSourceName;
				if (ContainerUtil.get() == ContainerUtil.TOMCAT) {
					jndiName = "java:comp/env/" + jndiName;
				}
				dataSource = (DataSource) initial.lookup(jndiName);
				cache.put(dataSourceName, dataSource);
			}
		} catch (Exception e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL103"));
		}
		return dataSource;
	}

	public void putDataSource(String dataSourceName, DataSource dataSource) {
		cache.put(dataSourceName, dataSource);
	}

	public DataSource getRemoteDataSource(String providerUrl, String dataSourceName) {
		DataSource dataSource = null;
		try {
			if (cache.containsKey(dataSourceName)) {
				dataSource = (DataSource) cache.get(dataSourceName);
			} else {
				Hashtable env = new Hashtable();
				env.put(Context.INITIAL_CONTEXT_FACTORY, WEBLOGIC_INITIAL_CONTEXT_FACTORY);
				env.put(Context.PROVIDER_URL, providerUrl);
				initial = new InitialContext(env);

				dataSource = (DataSource) initial.lookup(dataSourceName);

				cache.put(dataSourceName, dataSource);
			}
			return dataSource;
		} catch (Exception e) {
			throw new RuntimeException(ExceptionUtil.getErrorCode(e, "RECEAICUL104"));
		}
	}

	public UserTransaction getUserTransaction() throws ServiceLocatorException {
		UserTransaction userTx = null;
		try {
			if (cache.containsKey(USER_TRANSACTION)) {
				userTx = (UserTransaction) cache.get(USER_TRANSACTION);
			} else {
				userTx = (UserTransaction) initial.lookup(USER_TRANSACTION);
				cache.put(USER_TRANSACTION, userTx);
			}
		} catch (NamingException ne) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(ne, "RECEAICUL107"));
		} catch (Exception e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL108"));
		}
		return userTx;
	}

	public URL getUrl(String envName) throws ServiceLocatorException {
		URL url = null;

		try {
			url = (URL) initial.lookup(envName);
		} catch (NamingException ne) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(ne, "RECEAICUL121"));
		} catch (Exception e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL122"));
		}
		return url;
	}

	public boolean getBoolean(String envName) throws ServiceLocatorException {
		Boolean bool = null;

		try {
			bool = (Boolean) initial.lookup(envName);
		} catch (NamingException ne) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(ne, "RECEAICUL123"));
		} catch (Exception e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL124"));
		}
		return bool.booleanValue();
	}

	public String getString(String envName) throws ServiceLocatorException {
		String envEntry = null;

		try {
			envEntry = (String) initial.lookup(envName);
		} catch (NamingException ne) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(ne, "RECEAICUL124"));
		} catch (Exception e) {
			throw new ServiceLocatorException(ExceptionUtil.getErrorCode(e, "RECEAICUL124"));
		}
		return envEntry;
	}
}
