//package com.eactive.eai.custom.lms;
//
//import com.eactive.eai.common.property.PropManager;
//import com.eactive.eai.common.server.EAIServerManager;
//import com.eactive.eai.common.util.Logger;
//
//import java.util.Map;
//import java.util.Properties;
//
//import com.kakaobank.lms.logger.DefaultLmsLoggerConfig;
//import com.kakaobank.lms.logger.LmsLogger;
//import com.kakaobank.lms.logger.LmsLoggerConfig;
//
//
///** 
//* 1. 기능 : 카카오 뱅크 통합로깅 Service
//* 2. 처리 개요 : 
//*     - 카카오 뱅크 통합로깅   
//*         
//* 3. 주의사항 
//*/
//public class LmsBankSend {
//    private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//	private static LmsLogger lmsLogger = null;
//	public static void init() {
//		PropManager prptManager = PropManager.getInstance();
//    	LmsLoggerConfig lmsLoggerConfig = null;
//		Properties lmsProp = null;
//		String loggerName = null;
//
//		logger.info("KkcLmsBankSend init() start");
//		try {
//			lmsProp = prptManager.getProperties(LmsManager.LMS_PROP_GROUP);
//			loggerName = lmsProp.getProperty(LmsManager.CUST_LMS_LOGGER_NAME, EAIServerManager.getInstance().getSystemType() + "LmsLogger");
//
//			if ( isEnabled() ) {
//                lmsLoggerConfig = new DefaultLmsLoggerConfig();
//        		lmsLoggerConfig.loadFromProperties(lmsProp);
//    	    	LmsLogger.init(lmsLoggerConfig);
//    	    	lmsLogger = LmsLogger.getLogger(loggerName);
//			}
//			logger.info("KkcLmsBankSend init() end.");
//		} catch (Exception e) {
//			logger.error("KkcLmsBankSend init() fail", e);
//		}
//	}
//	public static boolean isEnabled() {
//		return Boolean.parseBoolean(PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_ENABLE));
//	}
//
//	public static void shutdown() {
//		logger.info("KkcLmsBankSend shutdown() start.");
//		try {
//			LmsLogger.shutdown();
//			logger.info("KkcLmsBankSend shutdown() end.");
//		} catch (Exception e) {
//			logger.error("KkcLmsBankSend shutdown() fail", e);
//		}
//	}
//
//	public static void sendMessage(Map<String, Object> logEntry) {
//		if (lmsLogger == null){
//			logger.info("KkbLmsBankSend lmsLogger is null");
//			return;
//		}
//		lmsLogger.log( logEntry );
//	}
//
//}
//
//
