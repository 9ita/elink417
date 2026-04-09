package com.eactive.eai.inbound.processor;


import java.nio.charset.Charset;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

import com.eactive.eai.adapter.*;
import com.eactive.eai.adapter.Keys;
import com.eactive.eai.common.bizkey.BizKeyManager;
import com.eactive.eai.common.bizkey.BizKeyVO;
import com.eactive.eai.common.logger.*;
import com.eactive.eai.common.messagekey.MessageKeyManager;
import com.eactive.eai.common.messagekey.MessageKeyVO;
import com.eactive.eai.common.util.BizKeyExtractor;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.inbound.action.ActionFactory;
import com.eactive.eai.inbound.action.RequestAction;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.common.routing.GWRemoteProxyClient;
import com.eactive.eai.common.routing.RouteKeys;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.control.HttpSender;
import com.eactive.eai.control.SocketSender;

public class GWRequestProcessor extends RequestProcessorSupport {

	static final String OUTBOUND_ADAPTER_GROUP_NAME = "OUTBOUND_ADAPTER_GROUP_NAME";
	static final String GW_UUID = "GW_UUID";
	static final String GW_ISSYNC = "GW_ISSYNC";
	static final String GW_MSGKEY = "GW_MSGKEY";
	static final String GW_TRACEKEY = "GW_TRACEKEY";
	static final String PAIR_ADAPTER = "PAIR_ADAPTER";
	static final String PAIR_ADAPTER_HEADER_PREFIX = "PA_";
	static Logger logger = Logger.getLogger(Logger.LOGGER_SIFT);

	static final String DEFAULT_ENCODE = "EUC-KR";
	
	protected Object hookup(Object message, Properties prop, long msgRcvTm) throws Exception {
		boolean isError = false;
		String errMsg ="";
		String uuid = DatetimeUtil.getCurrentTimeMillis() + "-" + UUID.randomUUID().toString();
		String inboundAdapterGroupName = prop.getProperty(Processor.ADAPTER_GROUP_NAME);
		logger.debug("GWRequestProcessor] uuid:{}, inboundAdapterGroupName: {}", inboundAdapterGroupName,uuid);
		
		AdapterManager adapterManager = AdapterManager.getInstance();
		AdapterGroupVO inboundAdptGrpVO = adapterManager.getAdapterGroupVO(inboundAdapterGroupName);

		String inboundEncode = inboundAdptGrpVO.getMessageEncode();
		if (StringUtils.isBlank(inboundEncode)){
			inboundEncode = DEFAULT_ENCODE;
		}
		String inboundEaiBizCode = inboundAdptGrpVO.getEaiBizCode();
		String inboundAdapterName = prop.getProperty(Processor.ADAPTER_NAME);
		AdapterVO inboundAdapterVO = inboundAdptGrpVO.getAdapterVO(inboundAdapterName);
		boolean isSync = isSync(inboundAdptGrpVO,inboundAdapterVO); //inbound 와 outbound가 같아야됨
		// 1. 메시지키 추출 - RequestAction 실행
		String msgKey ="";
		if(StringUtils.isNotBlank(inboundAdptGrpVO.getRefClass())) {
			try {
				MessageKeyManager manager = MessageKeyManager.getInstance();
				MessageKeyVO messageKeyVO = manager.getMessageKey(inboundAdapterGroupName+ "I");
				if (messageKeyVO != null){
					RequestAction action = ActionFactory.createAction(inboundAdptGrpVO.getRefClass());
					action.setAdapterInfo(inboundAdapterGroupName, inboundAdapterName, prop);
					String[] keys = action.perform(message);
					msgKey = String.join(",",keys);
					if (logger.isDebug()) logger.debug(uuid + " : Rule을 통해 추출 MessageKey [" + msgKey + "]");
				}
			}
			catch(Exception ex) {
				logger.info("fail msg key");
			}
		}
		// 2. 추적관리필드 추출
		String traceKey = "";
		try {
			BizKeyManager manager = BizKeyManager.getInstance();
			BizKeyVO bizKey = manager.getBizKey(inboundEaiBizCode+"TR");
			if(bizKey != null) {
				traceKey = BizKeyExtractor.getBizKeyValue(inboundEaiBizCode, null, message);
				if (logger.isDebug()) logger.debug(uuid + " : Rule을 통해 추출 TraceKey [" + traceKey + "]");
			}
		} catch(Exception e) {
			logger.info("fail trace key");
		}

		adapterLog(new GatewayLogVO(inboundEaiBizCode, uuid,"100", inboundAdapterGroupName,"RECV", inboundEncode, "", msgKey, traceKey),message ); // inbound 수신 - 100

		AdapterPropManager adapterPropManager = AdapterPropManager.getInstance();
		Properties inboundProp = adapterPropManager.getProperties(inboundAdapterVO.getPropGroupName());

        String transactionId = null;
        String instanceId = EAIServerManager.getInstance().getLocalServerName();

		//set pair adapter
        String pairAdapter = inboundProp.getProperty(PAIR_ADAPTER);
        if (StringUtils.isNotBlank(inboundAdptGrpVO.getPairAdapterYn()) && "1".equals(inboundAdptGrpVO.getPairAdapterYn())
				&& StringUtils.isNoneBlank(pairAdapter)) {
        	transactionId = PAIR_ADAPTER_HEADER_PREFIX + UUID.randomUUID().toString().substring(0, 7);
        	GWSessionManager.getInstance().adapterIn(transactionId, pairAdapter);
        	logger.debug("GWRequestProcessor] uuid:{}, transactionId|pairAdapter: {}, {}", uuid,transactionId, pairAdapter);
		}
        
		//set use same session
        String sessionId = prop.getProperty("SESSION_ID");
        if (StringUtils.isNotBlank(sessionId)) {
			transactionId = sessionId;
        	logger.debug("GWRequestProcessor] uuid:{},transactionId|sessionId: {}", uuid,sessionId);
        }
		Object resObject = null;
		GWErrorVO errorVo = null;
		try {
			//get Outbound Adapter Group
			String outboundAdapterGroupName = inboundAdptGrpVO.getLinkedAdapterGroup();
			AdapterGroupVO outboundAdptGrpVO = adapterManager.getAdapterGroupVO(outboundAdapterGroupName);
			if (outboundAdptGrpVO == null) {
				errMsg = "Cannot found the outbound adater group(" + outboundAdapterGroupName + ")";
				errorVo = new GWErrorVO(inboundEaiBizCode, inboundAdapterGroupName, "SEND", "EUC-KR", errMsg);
				throw new GWException(errorVo,errMsg);
			}

			String outboundEaiBizCode = outboundAdptGrpVO.getEaiBizCode();
			String outboundEncode = outboundAdptGrpVO.getMessageEncode();
			if (StringUtils.isBlank(outboundEncode)){
				outboundEncode = DEFAULT_ENCODE;
			}

			String outboundAdapterType = outboundAdptGrpVO.getType();    //HTT, HTC, NET

			//response header
			String responseTransactionId = prop.getProperty(HttpClientAdapterServiceKey.TRANSACTION_ID);
			String responseInstanceId = prop.getProperty(HttpClientAdapterServiceKey.INSTANCE_ID);
			if (StringUtils.isNotBlank(responseTransactionId) && StringUtils.isNotBlank(responseInstanceId)) {
				if (!responseInstanceId.equals(instanceId)) {
					logger.warn("GWRequestProcessor] uuid, intanceId not matched.[{}<{}>], call Remote Proxy", uuid, outboundAdapterGroupName, responseTransactionId);
					resObject = callRemoteProxy(uuid, isSync, message, outboundAdapterGroupName, responseTransactionId, responseInstanceId, msgKey, traceKey);

					return resObject;
				}

				if (!GWSessionManager.getInstance().isExists(responseTransactionId)) {
					logger.error("GWRequestProcessor] uuid:{}, No matched transactionId[{}], at {}", uuid, responseTransactionId, responseInstanceId);
					throw new Exception("No matched transactionId.[" + responseTransactionId + "]");
				}

				logger.debug("GWRequestProcessor] uuid:{}, responseTransactionId: {}", uuid,responseTransactionId);
			}

			AdapterVO adptVO = outboundAdptGrpVO.nextAdapterVO();
			// 가용 Adapter가 없는 경우
			if (adptVO == null) {
				logger.warn("GWRequestProcessor] uuid:{}, No adapters available.[{}], call Remote Proxy", uuid,outboundAdapterGroupName);
				try {
					resObject = callRemoteProxy(uuid, isSync, message, outboundAdapterGroupName, msgKey, traceKey);
				}catch (Exception e){
					errorVo = new GWErrorVO(inboundEaiBizCode,inboundAdapterGroupName,"RECV",inboundEncode,e.getMessage());
					throw new GWException(errorVo,e.getMessage());
				}
			} else {
				Properties outboundProp = adapterPropManager.getProperties(adptVO.getPropGroupName());

				Properties tempProp = new Properties();
				tempProp.setProperty(com.eactive.eai.adapter.Keys.CHARSET_KEY_OUT,
						StringUtils.defaultIfBlank(outboundAdptGrpVO.getMessageEncode(), Charset.defaultCharset().name()));

				adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"200", outboundAdapterGroupName, "SEND", outboundEncode, "", msgKey, traceKey ), message);//outbound 송신 - 200


				try {
					if (outboundAdapterType.equals(Keys.TYPE_HTTP) || outboundAdapterType.equals(Keys.TYPE_HTTP_CUSTOM)) {
						tempProp.setProperty(Keys.OUT_ADAPTER_GROUP_NAME, outboundAdapterGroupName);

						//set header
						if (StringUtils.isNotBlank(pairAdapter) || StringUtils.isNotBlank(sessionId)) {
							String adapterHeader = "{ \"" + HttpClientAdapterServiceKey.TRANSACTION_ID + "\", \"" + transactionId + "\" },"
									+ "{ \"" + HttpClientAdapterServiceKey.INSTANCE_ID + "\", \"" + instanceId + "\" }";
							tempProp.put(HttpClientAdapterServiceKey.ADAPTER_HEADER, adapterHeader);
						}

						//set pair adapter
						if (StringUtils.isNotBlank(responseTransactionId) && responseTransactionId.startsWith(PAIR_ADAPTER_HEADER_PREFIX)) {
							tempProp.setProperty(Keys.OUT_ADAPTER_NAME, GWSessionManager.getInstance().getAdapter(responseTransactionId));
							GWSessionManager.getInstance().adapterOut(responseTransactionId);
							;
						} else {
							tempProp.setProperty(Keys.OUT_ADAPTER_NAME, adptVO.getName());
						}

						resObject = HttpSender.callService(outboundAdapterGroupName, outboundProp, message, tempProp);
					} else if (outboundAdapterType.equals(Keys.TYPE_NET2)) {
						tempProp.setProperty(Keys.OUT_ADAPTER_GROUP_NAME, outboundAdapterGroupName);

						//set pair adapter
						if (StringUtils.isNotBlank(responseTransactionId) && responseTransactionId.startsWith(PAIR_ADAPTER_HEADER_PREFIX)) {
							tempProp.setProperty(Keys.OUT_ADAPTER_NAME, GWSessionManager.getInstance().getAdapter(responseTransactionId));
							GWSessionManager.getInstance().adapterOut(responseTransactionId);
							;
						} else {
							tempProp.setProperty(Keys.OUT_ADAPTER_NAME, adptVO.getName());
							//set session
							if (StringUtils.isNotBlank(responseTransactionId)) {
								tempProp.setProperty(HttpClientAdapterServiceKey.TRANSACTION_ID, responseTransactionId);
							}
						}

						resObject = SocketSender.callService(outboundAdapterGroupName, outboundProp, message, tempProp);
					}
				} catch (Exception e) {
					logger.warn("GW.Sender] callService " + e.getMessage(), e);
					isError = true;
					errMsg = e.getMessage();
					resObject = "";
//					resObject = callRemoteProxy(uuid,message, outboundAdapterGroupName);
				}

				if (isSync || isError) {
					adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"300", outboundAdapterGroupName, "RECV", outboundEncode, errMsg, msgKey, traceKey), resObject);//outbound 수신 - 300
				}else{
					if (!isSync && (outboundAdapterType.equals(Keys.TYPE_HTTP) || outboundAdapterType.equals(Keys.TYPE_HTTP_CUSTOM))){
						adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"201", outboundAdapterGroupName, "RECV", outboundEncode, errMsg, msgKey, traceKey), resObject);//async 시간 - 299
					}
				}
			}

			if (isSync) {
				adapterLog(new GatewayLogVO(inboundEaiBizCode, uuid,"400", inboundAdapterGroupName, "SEND", inboundEncode, errMsg, msgKey, traceKey), resObject); //inbound 송신 - 400
			}
		}catch(GWException e){
			GWErrorVO errorVo1 = e.getExceptionVo();
			adapterLog(new GatewayLogVO(errorVo1.getEaiBizCode(), uuid,"900", errorVo1.getAdapter(), errorVo1.getIo(), errorVo1.getEncode(), errorVo1.getErrMsg(), msgKey, traceKey), "");
			resObject = errorVo1.getErrMsg();
		}catch(Exception e){
			adapterLog(new GatewayLogVO("UNKNOW", uuid,"900", inboundAdapterName, "UNKOWN", "EUC-KR", e.getMessage(),msgKey, traceKey), "");
			resObject = e.getMessage();
		}
		if (!isSync){
			resObject = null;
		}
		return resObject;
	}
	public static Object callService(Object message, Properties callProp) throws Exception {
		boolean isError = false;
		String errMsg ="";
        String outboundAdapterGroupName = callProp.getProperty(OUTBOUND_ADAPTER_GROUP_NAME);
        String transactionId = callProp.getProperty(HttpClientAdapterServiceKey.TRANSACTION_ID);
        String uuid = callProp.getProperty(GW_UUID);
		boolean isSync =true;
		try{
			isSync = Boolean.parseBoolean(callProp.getProperty(GW_ISSYNC));
		}catch (Exception e){

		}
		String msgKey = callProp.getProperty(GW_MSGKEY);
		String traceKey = callProp.getProperty(GW_TRACEKEY);

        logger.debug("GWRequestProcessor.callService] uuid:{},transactionId: {}", uuid,transactionId);
        
        AdapterManager adapterManager = AdapterManager.getInstance();
        AdapterGroupVO outboundAdptGrpVO = adapterManager.getAdapterGroupVO(outboundAdapterGroupName);
		String outboundEaiBizCode = outboundAdptGrpVO.getEaiBizCode();
		String outboundEncode = outboundAdptGrpVO.getMessageEncode();
		if (StringUtils.isBlank(outboundEncode)){
			outboundEncode = DEFAULT_ENCODE;
		}
		String outboundAdapterType = outboundAdptGrpVO.getType();	//HTT, HTC, NET
		
		AdapterVO adptVO = outboundAdptGrpVO.nextAdapterVO();
		// 가용 Adapter가 없는 경우
		if (adptVO == null) {
			errMsg =  "No adapters available.[" + outboundAdapterGroupName + "]";
			adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"200", outboundAdapterGroupName, "SEND", outboundEncode, errMsg, msgKey, traceKey), message);//outbound 송신 - 200
			if(isSync) {
				adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"300", outboundAdapterGroupName, "RECV", outboundEncode, errMsg, msgKey, traceKey), null);//outbound 수신 - 300
			}
			throw new Exception("GWRequestProcessor] uuid:"+uuid+", "+errMsg);
		}

        Object resObject = null;
		AdapterPropManager manager = AdapterPropManager.getInstance();
		Properties outboundProp = manager.getProperties(adptVO.getPropGroupName());
		Properties tempProp = new Properties();
		tempProp.setProperty(com.eactive.eai.adapter.Keys.CHARSET_KEY_OUT,
				StringUtils.defaultIfBlank(outboundAdptGrpVO.getMessageEncode(), Charset.defaultCharset().name()));

		adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"200", outboundAdapterGroupName, "SEND", outboundEncode, "", msgKey, traceKey), message);//outbound 송신 - 200

		try {
			if (outboundAdapterType.equals(Keys.TYPE_HTTP) || outboundAdapterType.equals(Keys.TYPE_HTTP_CUSTOM)) {
				tempProp.setProperty(Keys.OUT_ADAPTER_GROUP_NAME, outboundAdapterGroupName);

				//set pair adapter
				if (StringUtils.isNotBlank(transactionId) && transactionId.startsWith(PAIR_ADAPTER_HEADER_PREFIX)) {
					tempProp.setProperty(Keys.OUT_ADAPTER_NAME, GWSessionManager.getInstance().getAdapter(transactionId));
					GWSessionManager.getInstance().adapterOut(transactionId);
					;
				} else {
					tempProp.setProperty(Keys.OUT_ADAPTER_NAME, adptVO.getName());
				}

				resObject = HttpSender.callService(outboundAdapterGroupName, outboundProp, message, tempProp);
			} else if (outboundAdapterType.equals(Keys.TYPE_NET2)) {
				tempProp.setProperty(Keys.OUT_ADAPTER_GROUP_NAME, outboundAdapterGroupName);

				//set pair adapter
				if (StringUtils.isNotBlank(transactionId) && transactionId.startsWith(PAIR_ADAPTER_HEADER_PREFIX)) {
					tempProp.setProperty(Keys.OUT_ADAPTER_NAME, GWSessionManager.getInstance().getAdapter(transactionId));
					GWSessionManager.getInstance().adapterOut(transactionId);
					;
				} else {
					tempProp.setProperty(Keys.OUT_ADAPTER_NAME, adptVO.getName());
					//set session
					if (StringUtils.isNotBlank(transactionId)) {
						tempProp.setProperty(HttpClientAdapterServiceKey.TRANSACTION_ID, transactionId);
					}
				}

				resObject = SocketSender.callService(outboundAdapterGroupName, outboundProp, message, tempProp);
			}
		}catch (Exception e){
			isError =true;
			errMsg = e.getMessage();
			resObject = e.getMessage();
		}

		if (isSync || isError) {
			adapterLog(new GatewayLogVO(outboundEaiBizCode, uuid,"300", outboundAdapterGroupName, "RECV", outboundEncode, errMsg, msgKey, traceKey), resObject);//outbound 수신 - 300
		}
		
		return resObject;
	}
	
    public static String getLogMessage(Object obj) {
    	String message = null;
    	int size = 0;
    	if(obj instanceof byte[]) {
    	    message = new String((byte[]) obj);
    	    size = ((byte[]) obj).length;
    	}
    	else if(obj instanceof String) {
    	    message = (String) obj;
//    	    size = (((String) obj).getBytes()).length;
    	    size = ((String) obj).length();
    	}
    	
        StringBuffer logMessage = new StringBuffer();
        logMessage.append("size[" + size + "], message[" + message + "]");

    	return logMessage.toString();
    }
    
    public String getRemoteCallUrl(String instanceId) {
        EAIServerManager mgr = EAIServerManager.getInstance();
        EAIServerVO server, backupSvr = null;
        if (instanceId == null) {
        	server = mgr.getEAIServer(mgr.getLocalServerName());
        	backupSvr = mgr.getEAIServer(server.getFailoverSvr());
        } else {
        	backupSvr = mgr.getEAIServer(instanceId);
        }
        
        
        StringBuffer urlBuf = new StringBuffer();
        urlBuf.append(EAIServerVO.IIOP_PROTOCOL).append("://");
        urlBuf.append(backupSvr.getAddress()).append(":");
        urlBuf.append(backupSvr.getRmiPort());
            
    	return urlBuf.toString();
    }
    
    public Object callRemoteProxy(String uuid,boolean isSync, Object message, String outboundAdapterGroupName, String msgKey, String traceKey) throws Exception {
    	return callRemoteProxy(uuid, isSync, message, outboundAdapterGroupName, null, null, msgKey, traceKey);
    }
	
	private Object callRemoteProxy(String uuid, boolean isSync, Object message, String outboundAdapterGroupName, String responseTransactionId, String responseInstanceId, String msgKey, String traceKey) throws Exception {
    	Properties callProp = new Properties();
    	callProp.setProperty(RouteKeys.REMOTE_CALL_URL, getRemoteCallUrl(responseInstanceId));
    	callProp.setProperty(OUTBOUND_ADAPTER_GROUP_NAME, outboundAdapterGroupName);
    	callProp.setProperty(GW_UUID, uuid);
    	callProp.setProperty(GW_ISSYNC, Boolean.toString(isSync));
    	callProp.setProperty(GW_MSGKEY, msgKey);
    	callProp.setProperty(GW_TRACEKEY, traceKey);
    	if (responseTransactionId != null)
    		callProp.setProperty(HttpClientAdapterServiceKey.TRANSACTION_ID, responseTransactionId);
    	
    	Object resObject = null;
    	
//    	try {
    		resObject = GWRemoteProxyClient.callProxyBean(message, callProp);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
    	
    	return resObject;
	}
	private static void adapterLog(GatewayLogVO vo, Object data) throws EAILogException {
		MDC.put(Logger.DISCRIMINATOR, vo.getAdapterGroupName());
		logger.info("<"+vo.getIo()+"> uuid ["+vo.getUuid()+"]" + getLogMessage(data));
		logger.debug(CommonLib.getDumpMessage(data));
		MDC.remove(Logger.DISCRIMINATOR);
		try {
			GwDBLogTransactionLogger.insertLog(vo, System.currentTimeMillis(), data);
		}catch (Exception e){
			logger.error("GwDBLogTransactionLogger logging error " + e.getMessage() ,e);
		}

		GwAdditionalLoggerManager manager = GwAdditionalLoggerManager.getInstance();
		List<GwAdditionalLogger> list = manager.getGwAddtionLoggerList();
		for(GwAdditionalLogger gwAdditional : list) {
			try {
				gwAdditional.log(vo, System.currentTimeMillis(), data);
			}catch(Exception e) {
				logger.error("GwAddtionLogger logging error = " + gwAdditional.getClass() + "",e);
			}
		}
	}
	private boolean isSync(AdapterGroupVO adptGrpVO, AdapterVO adapterVO){
		AdapterPropManager adapterPropManager = AdapterPropManager.getInstance();
		Properties adapterProp = adapterPropManager.getProperties(adapterVO.getPropGroupName());
		String type = adptGrpVO.getType();
		if ("HTT".equals(type) || "HTC".equals(type)){
			return "SYNC".equals(adapterProp.getProperty("RESPONSE_TYPE"));
		}else if ("NET".equals(type)){
			return "SYNC".equals(adapterProp.getProperty("response.type"));
		}else if ("RST".equals(type)){
			return true;
		}
		return false;
	}
}