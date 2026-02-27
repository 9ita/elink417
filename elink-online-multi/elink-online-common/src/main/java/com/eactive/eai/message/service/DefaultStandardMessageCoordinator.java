package com.eactive.eai.message.service;

import java.util.Properties;

import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.message.EAIMessageKeys;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.UUIDGenerator;
import com.eactive.eai.inbound.processor.ProcessVO;
import com.eactive.eai.message.StandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.manager.StandardMessageManager;
import com.ext.eai.common.stdmessage.STDMessageKeys;
import org.apache.commons.lang3.StringUtils;

public class DefaultStandardMessageCoordinator implements StandardMessageCoordinator {
	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Override
	public void coordinateAfterParsing(StandardMessage standardMessage, Object paramObject, Properties prop) {
	}

	@Override
	public void coordinateAfterCreateMessageByRule(StandardMessage standardMessage, Object paramObject, Properties prop) {
		// guid 설정
		EAIServerManager eaiServerManager = EAIServerManager.getInstance();
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();
		mapper.setGuid(standardMessage, UUIDGenerator.getGUID(eaiServerManager.getSystemType()));
	}

	@Override
	public void coordinateInReturnObject(StandardMessage standardMessage) {
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();
		mapper.setSendRecvDivision(standardMessage, STDMessageKeys.SEND_RECV_CD_RECV);
	}

	@Override
	public void coordinateBeforeInboundErrorResponse(StandardMessage standardMessage) {
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();
		mapper.setSendRecvDivision(standardMessage, STDMessageKeys.SEND_RECV_CD_RECV);
	}

	@Override
	public boolean coordinateSetStandardMessageError(StandardMessage standardMessage, InterfaceMapper mapper,
			String errCode, String errMsg) {
		if (errCode != null) {
			mapper.setErrorCode(standardMessage, errCode);
		}
		if (errMsg != null) {
			mapper.setErrorMsg(standardMessage, errMsg);
		}		
		return true;
	}

	@Override
	public void coordinateAfterRestored(StandardMessage restoredMessage, StandardMessage responseMessage) {
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();
		mapper.setSendRecvDivision(restoredMessage, STDMessageKeys.SEND_RECV_CD_RECV);   
	}

	@Override
	public boolean coordinateIsWaitCheckForSync(StandardMessage responseMessage) {
		return false;
	}

	@Override
	public int coordinateForTimeoutCodeToValue(EAIMessage eaiMessage) {
		return eaiMessage.getCurrentSvcMsg().getTmoVl();
	}

	@Override
	public boolean coordinateValidation(StandardMessage standardMessage, ProcessVO vo) {
		return true;
	}

	@Override
	public void coordinateBeforeSendMsg(EAIMessage eaiMessage, Properties callProp) {

	}
	@Override
	public void coordinateRecvLogInfoForNonStandard(StandardMessage standardMessage,InterfaceMapper interfaceMapper) {
		// GUID SET
		interfaceMapper.nextGuidSeq(standardMessage);
		String guid = interfaceMapper.getGuid(standardMessage);
		String guidSeq = interfaceMapper.getGuidSeq(standardMessage);
		interfaceMapper.setGuid(standardMessage,
				guid + StringUtils.defaultString(StringUtils.leftPad(guidSeq, UUIDGenerator.GUID_SEQ_LENGTH, '0')));

		// 시스템구분
		interfaceMapper.setReqSysCode(standardMessage, EAIServerManager.getInstance().getSystemGubun());

		// 수신시각 설정
		interfaceMapper.setRecvTime(standardMessage, DatetimeUtil.getCurrentTimeMillis());
		// 전문응답구분
		interfaceMapper.setSendRecvDivision(standardMessage, STDMessageKeys.SEND_RECV_CD_RECV);
		// 처리결과
		String procsRsltDvcd = interfaceMapper.getResponseType(standardMessage);
		if (StringUtils.isBlank(procsRsltDvcd)) {
			interfaceMapper.setResponseType(standardMessage, STDMessageKeys.RESPONSE_TYPE_CODE_N);
		}
	}

	public String coordinateDBLog(String eaiLogType, EAIMessage message ){
		if ("PGUID".equals(eaiLogType)){
			return message.getMapper().getGuid(message.getStandardMessage());
		}else if ("ORGGUID".equals(eaiLogType)){
			return message.getMapper().getOrgGuid(message.getStandardMessage());
		}else{
			return "";
		}
	}

	@Override
	public String coordinateB2BService(EAIMessage eaiMessage, String extBizCode, String instCd) {
		return extBizCode+instCd;
	}
	@Override
	public String coordinateB2BServiceResponse(EAIMessage eaiMessage, String extBizCode, String instCd) {
		return instCd;
	}

	@Override
	public void coordinateTranStart1(EAIMessage eaiMessage) {

	}

	@Override
	public void coordinateTranEnd1(StandardMessage standardMessage, Properties prop) {

	}

	@Override
	public void coordinateTranStart2(EAIMessage eaiMessage) {

	}

	@Override
	public void coordinateTranEnd2(EAIMessage eaiMessage) {

	}

	@Override
	public void coordinateFlowControlSetGuid(EAIMessage reqEaiMessage,EAIMessage resEaiMessage, String outboundAdapterMsgPtrnCd) {

		String svcTsmtUsgTp = reqEaiMessage.getSvcTsmtUsgTp(); // 기동 호출방식
		String psvItfTp = reqEaiMessage.getCurrentSvcMsg().getPsvItfTp(); // 수동 호출방식
		InterfaceMapper mapper = resEaiMessage.getMapper();
		StandardMessage standardMessage = resEaiMessage.getStandardMessage();
		String guidLogPrefix = " GUID[" + mapper.getGuid(standardMessage) + "] UUID[" + reqEaiMessage.getSvcOgNo() + "] ";

//		if ((!(com.eactive.eai.adapter.Keys.IF_STANDARD.equals(outboundAdapterMsgPtrnCd))
//				&& !(EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp) && EAIMessageKeys.ASYNC_SVC.equals(psvItfTp)))
//				|| ((com.eactive.eai.adapter.Keys.IF_STANDARD.equals(outboundAdapterMsgPtrnCd))
//				&& (EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp)
//				&& EAIMessageKeys.SYNC_SVC.equals(psvItfTp)))) {
//		}

		boolean isOutboundStandardInterface = com.eactive.eai.adapter.Keys.IF_STANDARD.equals(outboundAdapterMsgPtrnCd);
		boolean isInboundAsync = EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp);
		boolean isOutboundAsync = EAIMessageKeys.ASYNC_SVC.equals(psvItfTp);
		boolean isOutBoundSync = EAIMessageKeys.SYNC_SVC.equals(psvItfTp);

		// 복잡한 조건을 단순화
		boolean condition1 = !isOutboundStandardInterface && !(isInboundAsync && isOutboundAsync);
		boolean condition2 = isOutboundStandardInterface && isInboundAsync && isOutBoundSync;

		if (condition1 || condition2) {
			String prcssRtdTranCd = mapper.getReturnServiceId(standardMessage);
			if (prcssRtdTranCd != null && prcssRtdTranCd.length() >= 14) {
				String telgmRecvTranCd = prcssRtdTranCd.substring(4, 14);
				mapper.setServiceId(standardMessage, telgmRecvTranCd);
			}else{
				if (logger.isInfo()) {
					logger.info(guidLogPrefix + "- PrcssRtdTranCd Length < 14 [" + prcssRtdTranCd + "]");
				}
			}
		}
		if (!(isInboundAsync && isOutboundAsync)
				&& (com.eactive.eai.adapter.Keys.IF_STANDARD.equals(reqEaiMessage.getStdMsgUsgCls()))
				&& (STDMessageKeys.RECOVER_YN_YES
				.equals(reqEaiMessage.getMapper().getRecoverYn(reqEaiMessage.getStandardMessage())))) {
			String reqOgtranGuIdNo = reqEaiMessage.getMapper().getOrgGuid(reqEaiMessage.getStandardMessage());
			mapper.setOrgGuid(standardMessage, reqOgtranGuIdNo);
			if (logger.isInfo()) {
				logger.info(guidLogPrefix + " OgtranGuIdNo 복원 " + reqEaiMessage.getSvcOgNo() + " OgtranGuIdNo ["
						+ mapper.getOrgGuid(standardMessage) + "]");
			}
		}
	}
	
	public static void setItemValue(StandardMessage standardMessage, String path, String value) {
		StandardItem item = standardMessage.findItem(path);
		if (item != null) {
			item.setValue(value);
		}
	}

	public static void setItemValueIfBlank(StandardMessage standardMessage, String path, String value) {
		StandardItem item = standardMessage.findItem(path);
		if (item != null && StringUtils.isBlank(item.getValue())) {
			item.setValue(value);
		}
	}
}
