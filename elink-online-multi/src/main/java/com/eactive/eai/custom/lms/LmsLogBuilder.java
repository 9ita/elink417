//package com.eactive.eai.custom.lms;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Map.Entry;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.atomic.AtomicLong;
//
//import com.eactive.eai.adapter.AdapterGroupVO;
//import com.eactive.eai.adapter.AdapterManager;
//import com.eactive.eai.common.logger.AdditionalLogger;
//import com.eactive.eai.common.message.EAIMessage;
//import com.eactive.eai.common.message.EAIMessageKeys;
//import com.eactive.eai.common.message.ServiceMessage;
//import com.eactive.eai.common.property.PropManager;
//import com.eactive.eai.common.server.EAIServerManager;
//import com.eactive.eai.common.util.ApplicationContextProvider;
//import com.eactive.eai.common.util.DatetimeUtil;
//import com.eactive.eai.common.util.Logger;
//import com.eactive.eai.common.util.StringUtil;
//import com.eactive.eai.message.StandardMessage;
//import org.apache.commons.lang3.StringUtils;
//
///**
// * 1. 기능 : 카카오 뱅크 통합로깅 Logger
// * 2. 처리 개요 :
// *     - 카카오 뱅크 통합로깅
// *
// * 3. 주의사항
// */
//public class LmsLogBuilder implements AdditionalLogger {
//
//	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//
//	private static final String TRNM_BZ_SYS_CD = "TRNM_BZ_SYS_CD";
//	private static final String GUID = "GUID";
//	private static final String LNK_GUID = "LNK_GUID";
//	private static final String SYS_PATH_NO = "SYS_PATH_NO";
//	private static final String TRX_PATH_NO = "TRX_PATH_NO";
//	private static final String MSG_SEQ = "MSG_SEQ";
//	private static final String SRVC_ID = "SRVC_ID";
//	private static final String POD_NM = "POD_NM";
//	private static final String LOG_DT = "LOG_DT";
//	private static final String LOG_TM = "LOG_TM";
//	private static final String MSG_CTT = "MSG_CTT";
//	private static final String LMS_LOGGER_NAME = "LOGGGER_NAME";
//
//	private static ExecutorService executor = null;
//	private static int splitLength = 4000;
//	private static boolean isDebug = false;
//	private static boolean isStarted = false;
//	private static AtomicLong errCnt = new AtomicLong(-1);
//	private static String[] skipPatternArray = new String[0];
//
//	private static boolean isLMSLoggerSendEnable = false;
//
//	private static String loggerName ="";
//
//	//CircuitBreaker
//	private static LmsCircuitBreakerService backendService ;
//
//	public static void init() {
//		if (executor == null) {
//			executor = Executors.newCachedThreadPool();
//		}
//
//		try{
//			String length = PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_SPLIT_LENGTH);
//			splitLength = Integer.parseInt(length);
//		}catch (Exception e){
//
//		}
//		try{
//			String debug = PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_LOGGER_DEBUG);
//			isDebug = Boolean.parseBoolean(debug);
//		}catch (Exception e){
//
//		}
//		try{
//			String skip = PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_SKIP_PATTERN);
//			if (StringUtils.isNotBlank(skip)){
//				skipPatternArray = skip.split(",");
//			}
//		}catch (Exception e){
//
//		}
//		try{
//			String name = PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_LOGGER_NAME);
//			loggerName = name;
//		}catch (Exception e){
//
//		}
//		try{
//			String enable = PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_LOGGER_ENABLE);
//			isLMSLoggerSendEnable = Boolean.parseBoolean(enable);
//		}catch (Exception e){
//
//		}
//		backendService = ApplicationContextProvider.getContext().getBean(LmsCircuitBreakerService.class);
//
//		if (isLMSLoggerSendEnable){
//			LmsBankSend.init();
//		}
//		isStarted = true;
//
//	}
//
//	public static void shutdown() {
//		if (executor != null){
//			executor.shutdown();
//		}
//		//registry.remove(CIRCUIT_BREAKER_SERVICE_LMS);
//		if (isLMSLoggerSendEnable) {
//			LmsBankSend.shutdown();
//		}
//		logger.info("KkcLmsLogger shutdown() start.");
//	}
//
//	public static boolean isEnabled() {
//		return Boolean.parseBoolean(PropManager.getInstance().getProperty(LmsManager.LMS_PROP_GROUP, LmsManager.CUST_LMS_ENABLE));
//	}
//
//	public void log(EAIMessage message) {
//
//		Map<String, Object> logEntry = null;
//		StringBuffer ctt = null;
//
//		String guid = message.getMapper().getGuid(message.getStandardMessage());
//		String lnkGuid = message.getStandardMessage().findItemValue("HEADER.LNK_GUID");
//		if (lnkGuid == null) lnkGuid ="";
//
//		try {
//			if ( isEnabled() == false || isStarted == false ) {
//				if ( logger.isDebug() ) {
//					logger.debug("KkcLmsLogger not enabled or started. GUID [" + guid + "]");
//				}
//				return;
//			}
//
//			if ( executor == null /*|| lmsLogger == null*/ ) {
//				logger.error("KkcLmsLogger not initialized. GUID [" + guid + "]");
//				return;
//			}
//			for(String skipPattern : skipPatternArray) {
//				if(message.getEAISvcCd().startsWith(skipPattern)) {
//					return;
//				}
//			}
//			//type 구분 MCI/ EAI / FEP
//			//MCI : 표준전문 + 업무데이터
//			//EAI : (내부구간) 카드표준전문 + 업무데이터  , (외부구간) 뱅크표준전문 + 업무데이터
//			//FEP : (내부구간) 표준전문 + 업무데이터 , (외부구간) 업무데이터
//
//			//case : 1 : 카드표준전문 + 업무데이터
//			//case : 2 : 뱅크표준전문 + 업무데이터
//			//case : 3 : 업무데이터
//			LmsLoggingType type = getLoggingType(message);
//
//			ctt = new StringBuffer(2048);
//			switch(type) {
//				case STANDARD_MESSAGE :
//					ctt.append(message.getStandardMessage().toJson(true));
//					break;
//				case SUB_MESSAGE :
//					ctt.append(message.getSubMessage().toFixedString(true));
//					break;
//				case FLAT_MESSAGE :
//					ctt.append(message.getStandardMessage().getBizData());
//					break;
//				default :
//					ctt.append(message.getStandardMessage().toJson(true));
//					break;
//			}
//
//			logEntry = new HashMap<String, Object>();
//			logEntry.put( GUID, guid ); //GUID
//			logEntry.put( LNK_GUID, lnkGuid ); //LNK_GUID
//			logEntry.put( TRNM_BZ_SYS_CD, getCustomSystemType(EAIServerManager.getInstance().getSystemType()));//시스템코드 : MCI/EAI/FEP=>( CIC/CEI/CFP)
//			logEntry.put( SYS_PATH_NO, message.getMapper().getGuidSeq(message.getStandardMessage())); //guid 시퀀스
//			logEntry.put( TRX_PATH_NO, Integer.toString( message.getLogPssSno())); //로그seq : 100,200,300,400
//			logEntry.put( POD_NM, EAIServerManager.getInstance().getInstId()); //인스턴스명
//			logEntry.put( "HOST_NM", EAIServerManager.getInstance().getInstId()); //변경전
//			logEntry.put( "INSTANCE_NM", EAIServerManager.getInstance().getInstId()); //변경전
//			logEntry.put( SRVC_ID, message.getEAISvcCd()); //인터페이스ID
//			logEntry.put( MSG_CTT, ctt.toString()); //전문
//			logEntry.put( LMS_LOGGER_NAME, loggerName); //로거명
//
//			executor.execute(new LmsLoggerSender(logEntry));
//
//		} catch(Exception e) {
//			logger.error("KkcLmsLogger log fail", e );
//			errCnt.incrementAndGet();
//		}
//	}
//	private static LmsLoggingType getLoggingType(EAIMessage message) {
//		if (EAIServerManager.getInstance().isMCI()) {
//			return LmsLoggingType.STANDARD_MESSAGE;
//		}else {
//			String svcTsmtUsgTp = message.getSvcTsmtUsgTp(); // 기동 Syunc/Async
//			int logPssSno = message.getLogPssSno();
//
//			// 2. Get Source, Target Adapter GroupVO
//			AdapterManager adapterManager = AdapterManager.getInstance();
//			AdapterGroupVO srcAdapterGrpVO = adapterManager.getAdapterGroupVO(message.getSngSysItfTp());
//			AdapterGroupVO tgtAdapterGrpVO = adapterManager.getAdapterGroupVO(message.getCurrentSvcMsg().getPsvSysItfTp());
//
//			String srcAdptrMsgPtrnCd = srcAdapterGrpVO.getAdptrMsgPtrnCd();
//			String tgtAdptrMsgPtrnCd = tgtAdapterGrpVO.getAdptrMsgPtrnCd();
//
//			ServiceMessage svcMsg = message.getCurrentSvcMsg();
//			String psvItfTp = svcMsg.getPsvItfTp(); // 수동 Syunc/Async
//
//
//			if (EAIServerManager.getInstance().isEAI()) {
//				StandardMessage subMessage = message.getSubMessage();
//				if(subMessage != null) {
//					boolean isSubLogging = checkSubLogging(svcTsmtUsgTp, psvItfTp, srcAdptrMsgPtrnCd, tgtAdptrMsgPtrnCd, logPssSno);
//					if (logger.isDebug()) {
//						logger.debug( String.format("KkcLmsLogger] SUBSTANDARD-LOGGING checkSubLogging %s-%s %s-%s %d => %s",
//								svcTsmtUsgTp, psvItfTp, srcAdptrMsgPtrnCd, tgtAdptrMsgPtrnCd, logPssSno, isSubLogging) );
//					}
//					if (isSubLogging) {
//						return LmsLoggingType.SUB_MESSAGE;
//					}
//				}
//			}else if (EAIServerManager.getInstance().isFEP()) {
//				boolean isFlatLogging = checkFlatLogging(svcTsmtUsgTp, psvItfTp, srcAdptrMsgPtrnCd, tgtAdptrMsgPtrnCd, logPssSno);
//				if (logger.isDebug()) {
//					logger.debug( String.format("KkcLmsLogger] FLAT-LOGGING checkFlatLogging %s-%s %s-%s %d => %s",
//							svcTsmtUsgTp, psvItfTp, srcAdptrMsgPtrnCd, tgtAdptrMsgPtrnCd, logPssSno, isFlatLogging) );
//				}
//				if (isFlatLogging) {
//					return LmsLoggingType.FLAT_MESSAGE;
//				}
//			}
//		}
//		return LmsLoggingType.STANDARD_MESSAGE;
//	}
//
//	private static boolean checkSubLogging(String svcTsmtUsgTp, String psvItfTp, String srcAdptrMsgPtrnCd, String tgtAdptrMsgPtrnCd, int logPssSno) {
//		boolean isAsyncSvc = EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp) && EAIMessageKeys.ASYNC_SVC.equals(psvItfTp);
//		boolean isSrcStandard = com.eactive.eai.adapter.Keys.IF_SUBSTANDARD.equals(srcAdptrMsgPtrnCd);
//
////		// SOURCE : AA : 100, 300, ELSE: 100, 400
//		if(isSrcStandard && ( (isAsyncSvc && (logPssSno == 100 || logPssSno == 300)) ||
//				(!isAsyncSvc && (logPssSno == 100 || logPssSno == 400)) ) ) {
//			return true;
//		}
//
//		boolean isTgtStandard = com.eactive.eai.adapter.Keys.IF_SUBSTANDARD.equals(tgtAdptrMsgPtrnCd);
////		// TARGET : AA : 200, 400, ELSE : 200, 300
//		if (isTgtStandard && ( (isAsyncSvc && (logPssSno == 200 || logPssSno == 400)) ||
//				(!isAsyncSvc && (logPssSno == 200 || logPssSno == 300)) ) ) {
//			return true;
//		}
//		return false;
//	}
//
//	private static boolean checkFlatLogging(String svcTsmtUsgTp, String psvItfTp, String srcAdptrMsgPtrnCd, String tgtAdptrMsgPtrnCd, int logPssSno) {
//		boolean isAsyncSvc = EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp) && EAIMessageKeys.ASYNC_SVC.equals(psvItfTp);
//		boolean isSrcNonStandard = com.eactive.eai.adapter.Keys.IF_NONSTANDARD.equals(srcAdptrMsgPtrnCd);
//
////		// SOURCE : AA : 100, 300, ELSE: 100, 400
//		if(isSrcNonStandard && ( (isAsyncSvc && (logPssSno == 100 || logPssSno == 300)) ||
//				(!isAsyncSvc && (logPssSno == 100 || logPssSno == 400)) ) ) {
//			return true;
//		}
//
//		boolean isTgtNonStandard = com.eactive.eai.adapter.Keys.IF_NONSTANDARD.equals(tgtAdptrMsgPtrnCd);
////		// TARGET : AA : 200, 400, ELSE : 200, 300
//		if (isTgtNonStandard && ( (isAsyncSvc && (logPssSno == 200 || logPssSno == 400)) ||
//				(!isAsyncSvc && (logPssSno == 200 || logPssSno == 300)) ) ) {
//			return true;
//		}
//		return false;
//	}
//
//	static class LmsLoggerSender implements Runnable
//	{
//		Map<String, Object> logEntry = null;
//
//		public LmsLoggerSender(Map<String, Object> logEntry) {
//			this.logEntry = logEntry;
//		}
//
//		@Override
//		public void run() {
//			String[] list = null;
//
//			try {
//				list = StringUtil.chunkStringArray( (String)logEntry.get(MSG_CTT), splitLength);
//
//				for(int i = 0; i < list.length; i++) {
//					logEntry.put(MSG_SEQ, i+1);
//					logEntry.put(LOG_DT, DatetimeUtil.getCurrentDate());//yyyyMMdd(8)
//					logEntry.put(LOG_TM, DatetimeUtil.getTime6());//HHmmss(6)
//					logEntry.put(MSG_CTT, list[i]);
//					if ( isDebug && logger.isDebug() ) {
//						logger.debug( "LmsDebug start " + logEntry.get(GUID) + ":" + logEntry.get(TRX_PATH_NO) + ":" + (i+1) );
//						for( Entry<String, Object> e : logEntry.entrySet() ) {
//							logger.debug( "LmsDebug " + logEntry.get(GUID) + ":" + logEntry.get(TRX_PATH_NO) + ":" + (i+1) + " "+ e.getKey() + "=>[" + e.getValue().toString()+"]" );
//						}
//						logger.debug( "LmsDebug end " + logEntry.get(GUID) + ":" + logEntry.get(TRX_PATH_NO) + ":" + (i+1) );
//					}
//					backendService.callExternalService(logEntry);
//
//				}
//			} catch (Exception e) {
//				logger.error("LmsLoggerRunner log fail", e);
//				errCnt.incrementAndGet();
//			}
//		}
//	}
//	private enum LmsLoggingType {
//		STANDARD_MESSAGE,
//		SUB_MESSAGE,
//		FLAT_MESSAGE,
//		UNKNOWN;
//		public static LmsLoggingType getValue(String value) {
//			try {
//				return valueOf(value.toUpperCase());
//			} catch (Exception e) {
//				return UNKNOWN;
//			}
//		}
//	}
//	private String getCustomSystemType(String systemType){
//		String result = "";
//		switch (systemType) {
//			case "MCI":
//				result = "CIC";
//				break;
//			case "EAI":
//				result = "CEI";
//				break;
//			case "FEP":
//				result = "CFP";
//				break;
//			default:
//				break;
//		}
//		return result;
//	}
//
//}
//
//
