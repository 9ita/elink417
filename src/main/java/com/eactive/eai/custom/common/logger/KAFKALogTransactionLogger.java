//package com.eactive.eai.custom.common.logger;
//
//import java.math.BigDecimal;
//import java.nio.charset.Charset;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.Map.Entry;
//import java.util.Properties;
//import java.util.concurrent.ExecutionException;
//
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.math.NumberUtils;
//import org.apache.kafka.clients.producer.KafkaProducer;
//import org.apache.kafka.clients.producer.ProducerConfig;
//import org.apache.kafka.clients.producer.ProducerRecord;
//import org.apache.kafka.clients.producer.RecordMetadata;
//import org.apache.kafka.common.serialization.StringSerializer;
//import org.json.simple.JSONArray;
//import org.json.simple.JSONObject;
//import org.json.simple.JSONValue;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//
//import com.eactive.eai.adapter.AdapterGroupVO;
//import com.eactive.eai.adapter.AdapterManager;
//import com.eactive.eai.adapter.ElinkAdapter;
//import com.eactive.eai.adapter.ElinkAdapterFactory;
//import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceSupport;
//import com.eactive.eai.adapter.http.client.impl.HttpClientAdapterServiceBypass;
//import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
//import com.eactive.eai.adapter.http.dynamic.impl.HttpAdapterServiceBypass;
//import com.eactive.eai.agent.encryption.EncryptionManager;
//import com.eactive.eai.common.logger.EAIFileLogger;
//import com.eactive.eai.common.logger.EAILogException;
//import com.eactive.eai.common.logger.Keys;
//import com.eactive.eai.common.logger.LogMessageUtil;
//import com.eactive.eai.common.logger.TransactionLogger;
//import com.eactive.eai.common.message.EAIMessage;
//import com.eactive.eai.common.message.EAIMessageKeys;
//import com.eactive.eai.common.message.MessageType;
//import com.eactive.eai.common.message.ServiceMessage;
//import com.eactive.eai.common.property.PropManager;
//import com.eactive.eai.common.server.EAIServerManager;
//import com.eactive.eai.common.util.DatetimeUtil;
//import com.eactive.eai.common.util.Logger;
//import com.eactive.eai.common.util.MessageUtil;
//import com.eactive.eai.common.util.StringUtil;
//import com.eactive.eai.custom.message.StandardMessageCoordinatorWooriWON;
//import com.eactive.eai.transformer.layout.Item;
//import com.eactive.eai.transformer.layout.Layout;
//import com.eactive.eai.transformer.transform.Transform;
//import com.eactive.eai.transformer.transform.TransformManager;
//import com.eactive.eai.util.HexaConverter;
//
//public class KAFKALogTransactionLogger implements TransactionLogger {
//	public static final String PROP_BOOTSTRAP_SERVERS = "kafka.config.bootstrapServers";
//	public static final String PROP_BOOTSTRAP_SERVERS_DR = "kafka.config.bootstrapServersDr";
//	public static final String PROP_MAX_BLOCK_MS = "kafka.config.maxBlockMs";
//	public static final String PROP_TOPIC_NAME = "kafka.config.topicName";
//	public static final String PROP_CONFIG_REQUIRED_RELOAD = "kafka.config.requiredReloadYn";
//	public static final String PROP_MAX_REQUEST_SIZE = "kafka.config.maxRequestSize";
//	public static final String PROP_BUFFER_MEMORY = "kafka.config.bufferMemory";
//	public static final String PROP_HEADER_LOG_SOLUTION_ID = "kafka.header.logSolutionId";
//	public static final String PROP_HEADER_LOG_NAME = "kafka.header.logName";
//	public static final String PROP_BODY_MAX_SIZE = "kafka.body.maxSize";
//	public static final String PROP_BODY_CTR_MSG_OVER_MAX_SIZE = "kafka.body.ctrMsg.overMaxSize";
//	public static final String PROP_BODY_CTR_MSG_MULTIPART = "kafka.body.ctrMsg.multipart";
//	public static final String PROP_BODY_CTR_MSG_SKIP_BODY = "kafka.body.ctrMsg.skipBody";
//	public static final String PROP_BODY_CTR_MSG_NONE_BODY = "kafka.body.ctrMsg.noneBody";
//	public static final String PROP_ENABLE_FILE_LOG = "kafka.onFailure.enableFileLog";
//	public static final String CHANNEL_HEADER_NAME_TCID = "tcId";
//	public static final String CHANNEL_HEADER_NAME_TCID_SRNO = "tcIdSrno";
//	public static final String CHANNEL_HEADER_NAME_USERID = "userId";
//	public static final String CHANNEL_HEADER_NAME_MSG_LIST = "msgList";
//	public static final String CHANNEL_HEADER_NAME_MSG_CD = "msgCd";
//	public static final String CHANNEL_HEADER_NAME_MSG_TP = "msgTp";
//	public static final String CHANNEL_HEADER_NAME_MSG = "msg";
//	public static final String CHANNEL_HEADER_NAME_CLIENT_IP = "clntIpad";
//	public static final String CHANNEL_HEADER_NAME_SCREEN_ID = "scrnId";
//	public static final String CHANNEL_HEADER_NAME_DEVICE_ID_VALUE = "mchrIdfVal";
//	public static final String CHANNEL_HEADER_NAME_MEDIA_KIND_CD = "mdKdcd";
//	public static boolean KAFKA_LOG_ENABLED = true;
//
//	public static String prevBootstrapServers = "";
//
//	static KafkaProducer<String, String> producer = null;
//
//	// 거래 로그 Count
//	private int logCount;
//
//	// 에러 로그 Count
//	private int errCount;
//
//	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//
//	private static String topicName = "logs-transaction_api-nwn";
//	private static String logSolutionId = "APIM";
//	private static String logName = "API GW";
//	private static int bodyMaxSize = 1048576; // 1MB
//	private static String bodyCtrMsgOverMaxSize = "통합 로그 기록 길이 제한 초과";
//	private static String bodyCtrMsgMultipart = "Multipart 로그";
//	private static String bodyCtrMsgSkipBody = "로그적재 제외 API";
//	private static String bodyCtrMsgNoneBody = "logData 내용을 기록하지 않습니다.";
//	private static String bootstrapServers = null;
//	static {
//		reloadBootstrapServers();
//	}
//
//	@Override
//	public int logCount() {
//		return logCount;
//	}
//
//	private static void reloadBootstrapServers() {
//		PropManager propManager = PropManager.getInstance();
//		String instName = System.getProperty(com.eactive.eai.common.server.Keys.SERVER_KEY);
//		String instNamePrefix = StringUtils.defaultIfBlank(
//				propManager.getProperty(HttpClientAdapterServiceSupport.PROP_GROUP_NAME_EXT_ROUTING,
//						HttpClientAdapterServiceSupport.PROP_NAME_DR_INSTNAME_PREFIX),
//				HttpClientAdapterServiceSupport.DEFAULT_DR_INSTNAME_PREFIX);
//		if (StringUtils.startsWith(instName, instNamePrefix)) {
//			bootstrapServers = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BOOTSTRAP_SERVERS_DR);
//		} else {
//			bootstrapServers = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BOOTSTRAP_SERVERS);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_TOPIC_NAME))) {
//			topicName = propManager.getProperty(Keys.EAI_LOGINFO, PROP_TOPIC_NAME);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_HEADER_LOG_SOLUTION_ID))) {
//			logSolutionId = propManager.getProperty(Keys.EAI_LOGINFO, PROP_HEADER_LOG_SOLUTION_ID);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_HEADER_LOG_NAME))) {
//			logName = propManager.getProperty(Keys.EAI_LOGINFO, PROP_HEADER_LOG_NAME);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_MAX_SIZE))) {
//			String maxSizeStr = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_MAX_SIZE);
//			if (NumberUtils.isParsable(maxSizeStr)) {
//				bodyMaxSize = NumberUtils.toInt(maxSizeStr);
//			}
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_OVER_MAX_SIZE))) {
//			bodyCtrMsgOverMaxSize = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_OVER_MAX_SIZE);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_MULTIPART))) {
//			bodyCtrMsgMultipart = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_MULTIPART);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_SKIP_BODY))) {
//			bodyCtrMsgSkipBody = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_SKIP_BODY);
//		}
//
//		if (StringUtils.isNotBlank(propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_NONE_BODY))) {
//			bodyCtrMsgNoneBody = propManager.getProperty(Keys.EAI_LOGINFO, PROP_BODY_CTR_MSG_NONE_BODY);
//		}
//
//		if (logger.isInfoEnabled()) {
//			logger.info("BootstrapServerInfos reloaded: " + bootstrapServers);
//			logger.info("bodyMaxSize: " + bodyMaxSize);
//		}
//	}
//
//	@Override
//	public int errCount() {
//		return errCount;
//	}
//
//	@Override
//	public void resetCount() {
//		logCount = 0;
//		errCount = 0;
//	}
//
//	@Override
//	public void log(EAIMessage message, Properties prop) throws EAILogException {
//		++logCount;
//		String svcTsmtUsgTp = message.getSvcTsmtUsgTp();
//		int logPssSno = message.getLogPssSno();
//
//		String guidLogPrefix = "KAFKALogTransactionLogger] GUID["
//				+ message.getMapper().getGuid(message.getStandardMessage()) + "] UUID[" + message.getSvcOgNo() + "] ";
//
//		try {
//			// Direct KAFKA Logging
//			String logType = "KAFKA";
//			String setLogType = PropManager.getInstance().getProperty("LOG_TYPE");
//			if (setLogType != null) {
//				logType = setLogType;
//			}
//
//			if ("KAFKA".equals(logType)) {
//				insertLog(message, prop);
//			} else {
//				String fileLogYn = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, PROP_ENABLE_FILE_LOG);
//				if (StringUtils.equalsIgnoreCase(fileLogYn, "N")) {
//					logger.warn("LOG_TYPE(Properties) is not set to 'KAFKA'.");
//				} else {
//					EAIFileLogger.getInstance().setLog(message, prop);
//				}
//			}
//			// ---------------------------------------------------->
//			// ITSM ERROR Log 전송
//			// 템플릿만 남겨두고, 나머지는 사이트에 맞게 수정 필요함.
//			// ---------------------------------------------------->
//			boolean itsmEnabled = false;
//			if ((itsmEnabled) && !MessageUtil.checkRspErrCd(message.getRspErrCd())) {
//				if (logger.isDebug()) {
//					logger.debug(guidLogPrefix + " ITSM Error Message Notify! ");
//				}
//				if ((EAIMessageKeys.SYNC_SVC.equals(svcTsmtUsgTp) && logPssSno == 400)
//						|| (EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp) && (logPssSno == 200 || logPssSno == 400))) {
//					String itsmErrorAdapterName = "";
//					itsmErrorAdapterName = PropManager.getInstance().getProperty("ITSM_CONFIG",
//							"ADAPTER_GROUP_NAME_ERROR"); /* Properties 추가 및 어뎁터 등록 */
//					if (logger.isDebug()) {
//						logger.debug(
//								guidLogPrefix + " ITSM ERROR Send Message Adapter Name[" + itsmErrorAdapterName + "]");
//					}
//
//					if (itsmErrorAdapterName != null && itsmErrorAdapterName.length() > 0) {
//						byte[] itsmSMSMessage = getItsmSMSMesage(message); /* ITSM 전송 메시지 포맷 결정 */
//						Properties itsmProp = new Properties();
//						callAdapter(itsmErrorAdapterName, itsmProp, itsmSMSMessage);
//					}
//				}
//			}
//		} catch (Exception e) {
//			if (logger.isError())
//				logger.error(guidLogPrefix + " KAFKALogTransactionLogger Send ERROR " + e.getMessage(), e);
//			errCount++;
//		}
//	}
//
//	private static KafkaProducer<String, String> getKafkaProducer() {
//		String reloadYn = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, PROP_CONFIG_REQUIRED_RELOAD);
//		if (StringUtils.equalsIgnoreCase(reloadYn, "Y")) {
//			reloadBootstrapServers();
//			if (!StringUtils.equals(prevBootstrapServers, bootstrapServers)) {
//				if (producer != null) {
//					producer.close();
//					producer = null;
//				}
//			}
//		}
//
//		if (producer == null) {
//			Properties configs = new Properties();
//			configs.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
//			configs.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
//			configs.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
//			String maxBlockMs = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, PROP_MAX_BLOCK_MS);
//			configs.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, NumberUtils.toInt(maxBlockMs, 3000));
//			String maxRequestSize = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, PROP_MAX_REQUEST_SIZE);
//			configs.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, NumberUtils.toInt(maxRequestSize, 1572864));
//			String bufferMemory = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, PROP_BUFFER_MEMORY);
//			configs.put(ProducerConfig.BUFFER_MEMORY_CONFIG, NumberUtils.toInt(bufferMemory, 50331648));
//			configs.put(ProducerConfig.ACKS_CONFIG, "1"); // Leader Partition 까지 저장이 정상이면 리턴
//			producer = new KafkaProducer<>(configs);
//
//			prevBootstrapServers = bootstrapServers;
//
//			if (logger.isInfoEnabled()) {
//				logger.info("KafkaProducer created....");
//			}
//		}
//
//		return producer;
//	}
//
////	public static void insertLog(EAIMessage eaiMessage, Properties prop) throws EAILogException {
////		logger.debug("=================================================================");
////		logger.debug("=================================================================");
////		System.out.println("===========================================================");
////		System.out.println("===========================================================");
////		try {
////			String logData = makeFullLogData(eaiMessage, prop);
////			logger.debug(":::" + logData);
////			System.out.println(":::" + logData);
////		} catch (Exception e) {
////			e.printStackTrace();
////		}
////		System.out.println("===========================================================");
////		logger.debug("=================================================================");
////	}
//
//	@SuppressWarnings("unused")
//	public static void insertLog(EAIMessage eaiMessage, Properties prop) throws EAILogException {
//		String guid = eaiMessage.getMapper().getGuid(eaiMessage.getStandardMessage());
//		String guidLogPrefix = "DBLogTransactionLogger] GUID[" + guid + "] UUID[" + eaiMessage.getSvcOgNo() + "] ";
//		try {
////			if (EAIDBLogControl.isEnable()) { ///////////
//			if (KAFKA_LOG_ENABLED) {
//				try {
//					String key = guid + "-" + eaiMessage.getLogPssSno();
//					ProducerRecord<String, String> record = new ProducerRecord<String, String>(topicName, key,
//							makeFullLogData(eaiMessage, prop));
//					// RecordMetadata metadata = getKafkaProducer().send(record).get();
//					getKafkaProducer().send(record);
//				} catch (InterruptedException | ExecutionException e) {
//					logger.error(guidLogPrefix + " send KAFKA ERROR. - " + e.getMessage(), e);
//					logger.error("bootstrapServers= " + bootstrapServers);
//
//					producer.close();
//					producer = null;
//
////					// DB Connection Error일 경우에만 설정하도록 수정
////					if ("ConnectionError".equals(e.getMessage())) {
////						EAIDBLogControl.setEnable(false); ///////////
////					}
//
//					// file log
//					doFileLogOrNot(eaiMessage, prop);
//					throw e;
//				} catch (Exception e) {
//					logger.error(guidLogPrefix + " send KAFKA ERROR.. - " + e.getMessage(), e);
//
//					// file log
//					doFileLogOrNot(eaiMessage, prop);
//					throw e;
//				}
//			} else {
//				// file log
//				doFileLogOrNot(eaiMessage, prop);
//			}
//		} catch (Exception e) {
//			if (logger.isError())
//				logger.error(guidLogPrefix + " insertLog ERROR. - " + e.getMessage(), e);
//			throw new EAILogException("insertLog ERROR." + e.getMessage());
//		}
//	}
//
//	private static void doFileLogOrNot(EAIMessage eaiMessage, Properties prop) throws Exception {
//		String fileLogYn = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, PROP_ENABLE_FILE_LOG);
//		if (StringUtils.equalsIgnoreCase(fileLogYn, "N")) {
//			if (logger.isWarnEnabled()) {
//				logger.warn(PROP_ENABLE_FILE_LOG + " = N (Skipped file logging)");
//			}
//		} else {
//			EAIFileLogger.getInstance().setLog(eaiMessage, prop);
//		}
//	}
//
//	@SuppressWarnings("unchecked")
//	private static String makeFullLogData(EAIMessage message, Properties prop) throws Exception {
//		JSONObject elkLogHeader = makeElkLogHeader(message, prop);
//		JSONObject solutionLogHeader = makeSolutionLogHeader(message, prop);
//		JSONObject logData = makeLogData(message, prop, elkLogHeader);
//
//		JSONObject rootObject = new JSONObject();
//		rootObject.put("elkLogHeader", elkLogHeader);
//		rootObject.put("solutionLogHeader", solutionLogHeader);
//		rootObject.put("logData", logData);
//
//		return rootObject.toJSONString();
//	}
//
//	@SuppressWarnings("unchecked")
//	private static JSONObject makeLogData(EAIMessage message, Properties prop, JSONObject elkLogHeader)
//			throws Exception {
//		JSONObject logData = new JSONObject();
//
//		String logType = PropManager.getInstance().getProperty("BIZ_LOG_TYPE");
//		if (StringUtils.equalsAny(logType, "ALL", "HEADER")) {
//			Object headersObj = getHttpHeaderInfo(message, prop);
//			if (headersObj != null) {
//				logData.put("httpHeaders", headersObj);
//			}
//		}
//
//		logData.put("bizData", getBizData(message, prop, elkLogHeader));
//
//		return logData;
//	}
//
//	@SuppressWarnings("unchecked")
//	private static JSONObject makeSolutionLogHeader(EAIMessage message, Properties prop) throws Exception {
//		JSONObject solutionLogHeader = new JSONObject();
//		solutionLogHeader.put("bizCode", message.getBwkCls());
//		solutionLogHeader.put("msgRcvTime", DatetimeUtil.getCurrentTime(message.getMsgRcvTm()));
//		solutionLogHeader.put("msgPssTime", DatetimeUtil.getCurrentTime(message.getMsgPssTm()));
//		solutionLogHeader.put("serverName", EAIServerManager.getInstance().getLocalServerName());
//		solutionLogHeader.put("svcCode", message.getEAISvcCd());
//		solutionLogHeader.put("svcName", message.getEAISvcDesc());
//		solutionLogHeader.put("uuid", message.getSvcOgNo());
//		solutionLogHeader.put("inboundAdapter", message.getSngSysItfTp());
//		ServiceMessage svcMsg = message.getCurrentSvcMsg();
//		solutionLogHeader.put("outboundAdapter", svcMsg.getPsvSysItfTp());
//
//		String inboundMethod = (String) message.getStandardMessage()
//				.getExtProperty(HttpAdapterServiceKey.INBOUND_METHOD);
//		solutionLogHeader.put("httpMethod", StringUtils.defaultString(inboundMethod));
//
//		String inboundPath = (String) message.getStandardMessage().getExtProperty(HttpAdapterServiceKey.INBOUND_URI);
//		solutionLogHeader.put("pathUrl", StringUtils.defaultString(inboundPath));
//
//		int logPssSno = message.getLogPssSno();
//		if (logPssSno == 100) {
//			solutionLogHeader.put("httpStatus", "");
//		}
//		if (logPssSno == 400) {
//			String status = (String) message.getStandardMessage().getExtProperty(HttpAdapterServiceBypass.HTTP_STATUS);
//			solutionLogHeader.put("httpStatus", StringUtils.defaultString(status));
//		}
//
//		// log level 'E' or 'F'
//		if ("E".equals(message.getRspErrCd().substring(1, 2)) || "F".equals(message.getRspErrCd().substring(1, 2))) {
//			solutionLogHeader.put("rspErrCode", message.getRspErrCd());
//			solutionLogHeader.put("rspErrMsg", StringUtil.chunkString(message.getRspErrMsg(), 1000));
//		} else {
//			solutionLogHeader.put("rspErrCode", "");
//			solutionLogHeader.put("rspErrMsg", "");
//		}
//
//		return solutionLogHeader;
//	}
//
//	@SuppressWarnings("unchecked")
//	private static JSONObject makeElkLogHeader(EAIMessage message, Properties prop) throws Exception {
//		JSONObject elkLogHeader = new JSONObject();
//
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
//		long msgPssTm = message.getMsgPssTm();
//		if (msgPssTm <= 0) {
//			msgPssTm = System.currentTimeMillis();
//		}
//		elkLogHeader.put("timeStamp", sdf.format(new Date(msgPssTm)));
//		elkLogHeader.put("logSolutionId", logSolutionId);
//		elkLogHeader.put("logName", logName);
//		elkLogHeader.put("logSrno", message.getLogPssSno());
//		long msgRcvTm = message.getMsgRcvTm();
//		if (msgRcvTm > 0) {
//			elkLogHeader.put("trxElapsedTime", msgPssTm - msgRcvTm);
//		} else {
//			elkLogHeader.put("trxElapsedTime", 0);
//		}
//		EAIServerManager serverManager = EAIServerManager.getInstance();
//		String serverName = serverManager.getLocalServerName();
//		elkLogHeader.put("nodeIp", serverManager.getEAIServer(serverName).getAddress());
//		elkLogHeader.put("nodeHostName", serverManager.getEAIServer(serverName).getHostName());
//		elkLogHeader.put("wasInstId", serverName);
//		JSONObject channelHeader = (JSONObject) message.getStandardMessage()
//				.getExtProperty(StandardMessageCoordinatorWooriWON.CHNNEL_HEADER_JSON_OBJECT);
//		if (channelHeader != null) {
//			String tcId = (String) channelHeader.get(CHANNEL_HEADER_NAME_TCID);
//			if (StringUtils.isBlank(tcId)) {
//				int logPssSno = message.getLogPssSno();
//				if (logPssSno == 400 || logPssSno == 300) {
//					// 404, 503 에러등 channel header가 없을때
//					tcId = message.getMapper().getGuid(message.getStandardMessage());
//				}
//			}
//			elkLogHeader.put("tcId", tcId);
//			elkLogHeader.put("tcIdSrno", channelHeader.get(CHANNEL_HEADER_NAME_TCID_SRNO));
//			elkLogHeader.put("userId", channelHeader.get(CHANNEL_HEADER_NAME_USERID));
//
//			JSONArray msgList = (JSONArray) channelHeader.get(CHANNEL_HEADER_NAME_MSG_LIST);
//			String trxErrMsgCd = "";
//			String trxMsgTPs = "";
//			String trxMsgs = "";
//			if (msgList != null && msgList.size() > 0) {
//				for (int i = 0; i < msgList.size(); i++) {
//					if (i > 0) {
////						trxMsgCds += ", ";
//						trxMsgTPs += ", ";
//						trxMsgs += ", ";
//					}
//
//					JSONObject object = (JSONObject) msgList.get(i);
//					trxMsgTPs += StringUtils.defaultString((String) object.get(CHANNEL_HEADER_NAME_MSG_TP));
//					trxMsgs += StringUtils.defaultString((String) object.get(CHANNEL_HEADER_NAME_MSG));
//					if ("ERROR".equals(StringUtils.defaultString((String) object.get(CHANNEL_HEADER_NAME_MSG_TP)))) {
//						trxErrMsgCd = StringUtils.defaultString((String) object.get(CHANNEL_HEADER_NAME_MSG_CD));
//					}
//				}
//			}
//			elkLogHeader.put("trxErrMsgCd", trxErrMsgCd);
//			elkLogHeader.put("trxMsgTP", trxMsgTPs);
//			elkLogHeader.put("trxMsg", trxMsgs);
//			elkLogHeader.put("clntIpad", channelHeader.get(CHANNEL_HEADER_NAME_CLIENT_IP));
//			elkLogHeader.put("scrnId", channelHeader.get(CHANNEL_HEADER_NAME_SCREEN_ID));
//			elkLogHeader.put("mchrIdfVal", channelHeader.get(CHANNEL_HEADER_NAME_DEVICE_ID_VALUE));
//			elkLogHeader.put("mdKdcd", channelHeader.get(CHANNEL_HEADER_NAME_MEDIA_KIND_CD));
//		}
//
//		if (!MessageUtil.checkRspErrCd(message.getRspErrCd())) {
//			try {
//				// 거래통제, 유량제어에 의한 에러는 저장하지 않도록 한다.
//				if (!StringUtils.equalsAny(message.getRspErrCd(), EAIMessageKeys.EAI_BLOCKED_CODE,
//						EAIMessageKeys.EAI_BLOCKED_CODE_BY_ALLLOWD, EAIMessageKeys.EAI_INFLOW_BLOCKED_CODE)) {
//					elkLogHeader.put("trxMsgTP", "ERROR");
//					elkLogHeader.put("trxMsg", StringUtil.chunkString(message.getRspErrMsg(), 500));
//				}
//			} catch (Exception ex) {
//				logger.warn(ex.getMessage());
//			}
//		}
//
//		return elkLogHeader;
//	}
//
//	private static Object getHttpHeaderInfo(EAIMessage message, Properties prop) {
//		int logPssSno = message.getLogPssSno();
//		if (logPssSno == 200 || logPssSno == 300) { // 현재 100,400만 지원
//			return null;
//		}
//
//		Object headerJson = null;
//
//		if (logPssSno == 100) {
//			headerJson = assignHeaders(
//					(Properties) message.getStandardMessage().getExtProperty(HttpAdapterServiceKey.INBOUND_HEADER));
//		}
//
//		if (logPssSno == 400) {
//			Properties outboundResHeaders = (Properties) message.getStandardMessage()
//					.getExtProperty(HttpAdapterServiceKey.OUTBOUND_RESPONSE_HEADERS);
//			if (outboundResHeaders != null) {
//				headerJson = assignHeaders(outboundResHeaders);
//			}
//		}
//
//		return headerJson;
//	}
//
//	private static String getHttpHeaderValue(EAIMessage message, Properties prop, String key) {
//		int logPssSno = message.getLogPssSno();
//		Properties headerProp = null;
//		if (logPssSno == 100 || logPssSno == 200) {
//			headerProp = (Properties) message.getStandardMessage().getExtProperty(HttpAdapterServiceKey.INBOUND_HEADER);
//		} else if (logPssSno == 300 || logPssSno == 400) {
//			headerProp = (Properties) message.getStandardMessage()
//					.getExtProperty(HttpAdapterServiceKey.OUTBOUND_RESPONSE_HEADERS);
//		}
//
//		return HttpClientAdapterServiceBypass.getIgnoreCaseProp(headerProp, key);
//	}
//
//	@SuppressWarnings("unchecked")
//	private static Object assignHeaders(Properties prop) {
//		if (prop == null) {
//			return null;
//		}
//
//		JSONObject headersJson = new JSONObject();
//		try {
//			for (Entry<Object, Object> e : prop.entrySet()) {
//				String key = (String) e.getKey();
//				
//				if (StringUtils.equalsIgnoreCase(key, HttpHeaders.SET_COOKIE)) {
//					String[] setCookieValues = (String[]) e.getValue();
//					if (setCookieValues != null && setCookieValues.length > 0) {
//						headersJson.put(key, setCookieValues);
//					}
//					continue;
//				}
//				
//				String value = (String) e.getValue();
//
//				if (StringUtils.equalsIgnoreCase(key, HttpAdapterServiceBypass.HTTP_STATUS)) {
//					continue;
//				}
//
//				if (StringUtils.isNotBlank(value)) {
//					headersJson.put(key, value);
//				}
//			}
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//		}
//
//		return headersJson;
//	}
//
//	@SuppressWarnings("unchecked")
//	private static Object getBizData(EAIMessage message, Properties prop, JSONObject elkLogHeader) throws Exception {
//		String logType = PropManager.getInstance().getProperty("BIZ_LOG_TYPE");
//		if (StringUtils.equalsAny(logType, "HEADER", "NONE")) {
//			elkLogHeader.put("logMsg", bodyCtrMsgNoneBody);
//			return null;
//		}
//
//		// 개별메시지
//		String bizMsg = message.getStandardMessage().getBizData();
//
//		ServiceMessage svcMsg = message.getCurrentSvcMsg();
//		String bizMsgStr = "";
//
//		// transformer 적용
//		String svcTsmtUsgTp = message.getSvcTsmtUsgTp(); // 기동 Syunc/Async
//		String psvItfTp = svcMsg.getPsvItfTp(); // 수동 Syunc/Async
//		int logPssSno = message.getLogPssSno();
//		String rspErrCd = message.getRspErrCd();
//
//		int svcLogLvl = message.getSvcLogLvl();
//		boolean loggingBizData = true;
//		Object bwkData = null;
//
//		// 특정거래에 대해 업무데이터를 저외함.
//		if (svcLogLvl > 3) {
//			loggingBizData = false;
//			bwkData = bodyCtrMsgSkipBody;
//			elkLogHeader.put("logMsg", bodyCtrMsgSkipBody);
//		}
//		if (logger.isWarn())
//			logger.warn("KAFKALogTransactionLogger] loggingBizData - " + loggingBizData);
//
//		// 복합거래인 경우 2X1,3X1 -> 200, 2X2,3X2 -> 300 처럼 처리한다.
//		if ((logPssSno > 200 && logPssSno < 300) || (logPssSno > 300 && logPssSno < 400)) {
//			if ((logPssSno % 2) == 1) {
//				logPssSno = 200;
//			} else {
//				logPssSno = 300;
//			}
//		}
//
//		if (loggingBizData) {
////			// multipart 처리
////			try {
////				String contentType = getHttpHeaderValue(message, prop, HttpHeaders.CONTENT_TYPE);
////				if (StringUtils.startsWithIgnoreCase(contentType, MediaType.MULTIPART_FORM_DATA_VALUE)
////						&& StringUtils.isNotBlank(bizMsg)) {
////					MultipartBodyParser parser = new MultipartBodyParser(message.getStandardMessage().getBizDataBytes(),
////							contentType, message.getStandardMessage().getBizDataCharset());
////					ObjectMapper objectMapper = new ObjectMapper();
////					bizMsg = objectMapper.writeValueAsString(parser.getParameters());
////				}
////			} catch (Exception e) {
////				bizMsg = "[MultiPart Data]..";
////				logger.error("MultiPart Data logging error:" + e.getMessage());
////			}
//
//			// multipart, maxSize check
//			String contentType = getHttpHeaderValue(message, prop, HttpHeaders.CONTENT_TYPE);
//			if (StringUtils.startsWithIgnoreCase(contentType, MediaType.MULTIPART_FORM_DATA_VALUE)) {
//				bizMsg = bodyCtrMsgMultipart;
//				elkLogHeader.put("logMsg", bodyCtrMsgMultipart);
//			} else {
//				if (bizMsg != null && bodyMaxSize > 0) {
//					if (message.getStandardMessage().getBizDataBytes().length > bodyMaxSize) {
//						bizMsg = bodyCtrMsgOverMaxSize;
//						elkLogHeader.put("logMsg", bodyCtrMsgOverMaxSize);
//					}
//				}
//			}
//
//			// ---------------------------------------------------
//			// LogMasking 을 위해 변환이 등록된 경우에만
//			// 변환을 통해 처리하도록 수정
//			// ---------------------------------------------------
//			boolean isMasked = false;
//			boolean isMasking = false;
//
//			// 변환이 등록된 경우
//			if ("1".equals(svcMsg.getCnvEn())) {
//				TransformManager manager = TransformManager.getManager();
//				Transform info = null;
//				Layout l = null;
//
//				// AA - 요청변환에서
//				if (EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp) && EAIMessageKeys.ASYNC_SVC.equals(psvItfTp)) {
//					info = manager.getTransform(svcMsg.getCnvMsgID()); // 요청변환메시지ID명
//				}
//				// AA이 아닌 경우
//				// - 100, 200 요청변환에서
//				// - 300, 400 응답변환에서
//				else {
//					if (logPssSno == 100 || logPssSno == 200) {
//						info = manager.getTransform(svcMsg.getCnvMsgID()); // 요청변환메시지ID명
//					} else {
//						if (rspErrCd.equals(EAIMessageKeys.BWK_ERRMSG_CODE)) { // 업무에러(RIBEAI999999)
//							info = manager.getTransform(svcMsg.getErrRspCnvMsgID()); // 오류응답변환메시지ID명
//							if (info == null) {
//								info = manager.getTransform(svcMsg.getBsRspCnvMsgID()); // 기본응답변환메시지ID명
//							}
//						} else if (MessageUtil.checkRspErrCd(rspErrCd)) {
//							info = manager.getTransform(svcMsg.getBsRspCnvMsgID()); // 기본응답변환메시지ID명
//						}
//					}
//				}
//
//				// 등록된 변환이 있는 경우
//				if (info != null) {
//					if (logger.isInfo())
//						logger.info("KAFKALogTransactionLogger] Masking Log Message - " + message.getEAISvcCd());
//
//					// 변환은 등록되어 있으나 레이아웃정보가 삭제된 경우
//					// 정삭적인 Case 가 아님.
//					try {
//						if (logPssSno == 100 || logPssSno == 300 || logPssSno == 900)
//							l = info.getSourceLayout(0);
//						else
//							l = info.getTargetLayout();
//					} catch (Exception e) {
//						if (logger.isInfo())
//							logger.info("KAFKALogTransactionLogger] Layout not set");
//					}
//
//					// Layout 에 Mask 필드가 없는 경우 SKIP 하도록 한다.
//					if (l != null) {
//						try {
//							Item root = l.getRootItem();
//							isMasking = root.existMask();
//						} catch (Exception e) {
//							if (logger.isWarn())
//								logger.info("KAFKALogTransactionLogger] Check Masking field Error - " + e.getMessage());
//							isMasking = false;
//						}
//						if (logger.isInfo())
//							logger.info("KAFKALogTransactionLogger] Message has Masking field [" + l.getName() + "][ "
//									+ isMasking + "]");
//					}
//
//					if (isMasking) {
//						try {
//							bizMsgStr = LogMessageUtil.makeMaskData(message, bizMsg, l, logPssSno, "", svcTsmtUsgTp,
//									psvItfTp);
//							isMasked = true;
//						} catch (Exception e) {
//							if (logger.isWarn())
//								logger.warn("KAFKALogTransactionLogger] LogMasking Error - " + e.getMessage(), e);
//							isMasked = false;
//						}
//					} else {
//						if (logger.isInfo())
//							logger.info("KAFKALogTransactionLogger] Masking is unnecessary - Skip Masking ");
//
//						isMasked = false;
//					}
//				} else {
//					if (logger.isInfo())
//						logger.info("KAFKALogTransactionLogger]  Transform Not Found - Masking Unable");
//					isMasked = false;
//				}
//				// Masking check END
//			}
//
//			if (!isMasked) {
//				if (bizMsg == null) {
//					if (logger.isInfo())
//						logger.info("KAFKALogTransactionLogger] Message is NULL");
//					bizMsgStr = "";
//				} else {
//					if (logger.isInfo())
//						logger.info("KAFKALogTransactionLogger] Message is String Type");
//					bizMsgStr = bizMsg;
//				}
//			}
//
//			if (bizMsgStr == null) {
//				bizMsgStr = "";
//			}
//
//			// 암호화
//			Charset hexaCharset = Charset.forName("euc-kr");
//			if ("Y".equalsIgnoreCase(EncryptionManager.getInstance().getEncryptYN())) {
//				try {
//					bwkData = HexaConverter.bytesToHexa(bizMsgStr.getBytes(hexaCharset));
//				} catch (Exception e) {
//					logger.error("KAFKALogTransactionLogger] bizMsgStr encryption Error - " + e.getMessage());
//				}
//			} else {
//				try {
//					AdapterManager adapterManager = AdapterManager.getInstance();
//					AdapterGroupVO srcAdapterGrpVO = adapterManager.getAdapterGroupVO(message.getSngSysItfTp());
//					String srcAdapterMsgType = srcAdapterGrpVO.getMessageType();
//					if (StringUtils.equals(srcAdapterMsgType, MessageType.JSON)) {
//						bwkData = JSONValue.parseWithException(bizMsgStr);
//					} else {
//						bwkData = bizMsgStr;
//					}
//				} catch (Exception e) {
//					if (logger.isWarnEnabled()) {
//						logger.warn(e.getMessage());
//					}
//					bwkData = bizMsgStr;
//				}
//			}
//		} // 업무데이터 로깅을 할 경우에만 END loggingBizData
//
//		return bwkData;
//	}
//
//	private byte[] callAdapter(String adapterGroupName, Properties prop, Object message) throws java.lang.Exception {
//		byte[] resBytes;
//		try {
//
//			ElinkAdapterFactory factory = ElinkAdapterFactory.newInstance();
//			ElinkAdapter adapter = null;
//			adapter = factory.getElinkAdapter(com.eactive.eai.adapter.Keys.TYPE_NET2);
//
//			if (prop == null) {
//				prop = new Properties();
//			}
//			if (prop.getProperty("ADAPTER_GROUP_NAME") == null) {
//				prop.setProperty("ADAPTER_GROUP_NAME", adapterGroupName);
//			}
//			resBytes = (byte[]) adapter.callService(adapterGroupName, prop, message, prop);
//		} catch (Exception e) {
//			logger.error("callSocketAdapter error", e);
//			// throw new Exception(ExceptionUtil.getErrorCode(e, SOCK_CONTROL_ERROR));
//			throw e;
//		}
//		return resBytes;
//	}
//
//	private byte[] getItsmSMSMesage(EAIMessage eaimessage) {
//		byte[] itsmSMSMessage = null;
//		StringBuilder sb = new StringBuilder();
//		try {
//			// make message from EAIMessage
//			sb.append(eaimessage.getEAISvcCd());
//			itsmSMSMessage = sb.toString().getBytes();
//		} catch (Exception e) {
//			itsmSMSMessage = sb.toString().getBytes();
//		}
//		return itsmSMSMessage;
//	}
//}