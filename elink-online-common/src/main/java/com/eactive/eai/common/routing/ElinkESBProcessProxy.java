package com.eactive.eai.common.routing;

import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.util.Logger;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class ElinkESBProcessProxy {
	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//	private static String PROXY_ERROR_CODE = "RECEAICPR001";
	private static ConcurrentHashMap<String, Class> classLocalCache = new ConcurrentHashMap<>();

	public static EAIMessage callElinkESBProcess(String serviceURI, EAIMessage eaiMessage, boolean isLocal,
			Properties prop) throws Exception {
		EAIMessage retMsg = null;
		try {
			if (isLocal) {
				Class cl = classLocalCache.get(serviceURI);

				if (cl == null) {
					cl = Class.forName(serviceURI);
					classLocalCache.put(serviceURI, cl);
				}
				Process proc = (Process) cl.newInstance();
				proc.callService(eaiMessage, prop);

				retMsg = proc.clientReturn();
			} else {
				if (eaiMessage == null) {
					throw new Exception("EAIMessage is null");
				} else {
					retMsg = RemoteProxyClient.callProxyBean(eaiMessage, prop);
				}
			}
		} catch (ClassNotFoundException e) {
			if (logger.isError())
				logger.error("ElinkProcessProxy] callElinkESBProcess[" + serviceURI + "] Class Not Found Exception : ");
			throw new Exception("serviceURI : " + serviceURI, e);
		} catch (Exception e) {
			if (logger.isError())
				logger.error("ElinkProcessProxy] callElinkESBProcess[" + serviceURI + "] Exception : " + e.getMessage(),
						e);
			throw new Exception("serviceURI : " + serviceURI, e);
		}
		return retMsg;
	}
}