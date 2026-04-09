package com.eactive.eai.message.service;

import java.util.Properties;

import com.eactive.eai.common.logger.EAILogSupport;
import com.eactive.eai.common.logger.MsgType;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.inbound.processor.ProcessVO;
import com.eactive.eai.message.StandardMessage;

/**
 * 
 */
public interface StandardMessageCoordinator {

	/**
	 * 전달된 표준메시지 파싱후 후처리
	 * 
	 * @param standardMessage
	 * @param paramObject
	 */
	public void coordinateAfterParsing(StandardMessage standardMessage, Object paramObject, Properties prop);

	/**
	 * 비표준 메시지일경우 Rule정보로부터 표준메시지 생성후 후처리
	 * 
	 * @param standardMessage
	 * @param prop
	 */
	public void coordinateAfterCreateMessageByRule(StandardMessage standardMessage, Object paramObject, Properties prop);
	
	/**
	 * 표준 메시지일경우 ReturnObject 에서 처리
	 * 
	 * @param standardMessage
	 */
	public void coordinateInReturnObject(StandardMessage standardMessage);

	/**
	 * 인바운드에러에서 표준전문 오류응답주기전
	 * 
	 * @param standardMessage
	 */
	public void coordinateBeforeInboundErrorResponse(StandardMessage standardMessage);

	/**
	 * 표준전문 에러 셋팅 및 
	 *   응답이 true 일경우 업무데이터에 오류메시지 설정 (현재 JSON만 컨트롤) 
	 *   응답이 false일경우 업무데이터에 null처리
	 * 
	 * @param standardMessage
	 * @param mapper
	 * @param errCode
	 * @param errMsg
	 * @return
	 */
	public boolean coordinateSetStandardMessageError(StandardMessage standardMessage, InterfaceMapper mapper,
			String errCode, String errMsg);

	/**
	 * 표준전문 복원후
	 * 
	 * @param restoredMessage
	 * @param responseMessage
	 */
	public void coordinateAfterRestored(StandardMessage restoredMessage, StandardMessage responseMessage);
	
	/**
	 * 표준전문 복원후
	 * 
	 * @param responseMessage
	 * @return
	 */
	public boolean coordinateIsWaitCheckForSync(StandardMessage responseMessage);
	
	/**
	 * Timeout 값
	 * 
	 * @param eaiMessage
	 * @return 타임아웃값
	 */
	public int coordinateForTimeoutCodeToValue(EAIMessage eaiMessage);
	
	/**
	 * 표준전문 validation
	 * @param standardMessage
	 * @param vo
	 * @return
	 */
	public boolean coordinateValidation(StandardMessage standardMessage, ProcessVO vo);

	public void coordinateBeforeSendMsg(EAIMessage eaiMessage, Properties callProp) ;

	//응답받고 표준전문이 아닌경우 셋팅
	public void coordinateRecvLogInfoForNonStandard(StandardMessage standardMessage,InterfaceMapper interfaceMapper) ;
	
	//EALogDAO에서 값을 넣을때 분기하기 위해
	public String coordinateDBLog(String type, EAIMessage message );

	public String coordinateB2BService(EAIMessage eaiMessage, String extBizCode,String instCd);
	public String coordinateB2BServiceResponse(EAIMessage eaiMessage, String extBizCode,String instCd);

	public void coordinateTranStart1(EAIMessage eaiMessage);
	public void coordinateTranEnd1(EAIMessage eaiMessage);
	public void coordinateTranStart2(EAIMessage eaiMessage);
	public void coordinateTranEnd2(EAIMessage eaiMessage);

	public void coordinateFlowControlSetGuid(EAIMessage reqEaiMessage,EAIMessage resEaiMessage, String outboundAdapterMsgPtrnCd );

	public MsgType checkStandardLoggingType(String svcTsmtUsgTp, String psvItfTp, MsgType src, MsgType tgt, int logPssSno);
}
