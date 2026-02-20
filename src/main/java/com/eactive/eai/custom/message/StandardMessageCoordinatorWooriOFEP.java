package com.eactive.eai.custom.message;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import com.eactive.eai.adapter.Keys;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.common.monitor.EAIServiceMonitor;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.MessageUtil;
import com.eactive.eai.inbound.error.InboundErrorKeys;
import com.eactive.eai.inbound.processor.ProcessVO;
import com.eactive.eai.message.StandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.manager.StandardMessageManager;
import com.eactive.eai.message.service.DefaultStandardMessageCoordinator;
import com.eactive.eai.message.service.InterfaceMapper;
import com.ext.eai.common.stdmessage.STDMessageKeys;

public class StandardMessageCoordinatorWooriOFEP extends DefaultStandardMessageCoordinator {
	public static final String RES_CODE = "res_code";
	public static final String RES_MSG = "res_msg";

	@Override
	public void coordinateAfterParsing(StandardMessage standardMessage, Object paramObject, Properties prop) {
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();

		// 당타발 구분(1|2)
		if (paramObject instanceof ProcessVO) {
			// 표준일 경우 무조건 당발(1)로 설정
			if (StringUtils.equals(((ProcessVO) paramObject).getStdMsgTypeCode(), Keys.IF_STANDARD)) {
				standardMessage.setEaiDirection(STDMessageKeys.DIRECTION_EX);
				mapper.setInExDivision(standardMessage, STDMessageKeys.DIRECTION_EX);
			}
		}

		// 글로벌ID 진행일련번호
		setShHedrGlblIdPrgSrno(standardMessage);

		// 메시지부 메인메시지 목록 비활성화
		if (StringUtils.equals(mapper.getSendRecvDivision(standardMessage), STDMessageKeys.SEND_RECV_CD_RECV)) {
			StandardItem mainMsgCntItem = standardMessage.findItem("STD_Message.MSG.MAIN_MSG_INF_REPT_CN");
			StandardItem msgMsgListItem = standardMessage.findItem("STD_Message.MSG._MSG_LIST");
			if (mainMsgCntItem != null && msgMsgListItem != null) {
				if (NumberUtils.toInt(mainMsgCntItem.getValue(), -1) == 0) {
					msgMsgListItem.setHidden(true);
					msgMsgListItem.setSize(0);
				}
			}
		}
	}

	@Override
	public void coordinateAfterCreateMessageByRule(StandardMessage standardMessage, Object paramObject,
			Properties prop) {
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();
		EAIServerManager eaiServerManager = EAIServerManager.getInstance();
		ProcessVO processVo = (ProcessVO) paramObject;

		// 글로벌ID
		String guid = GUIDGeneratorWooriOFEP.getGUID();
		mapper.setGuid(standardMessage, guid);

		// 원글로벌ID
		if (StringUtils.isBlank(mapper.getOrgGuid(standardMessage))) {
			mapper.setOrgGuid(standardMessage, guid);
		}

		// 글로벌ID 진행일련번호
		setShHedrGlblIdPrgSrno(standardMessage);

		// 기관코드
		if (StringUtils.isBlank(mapper.getInstCode(standardMessage))) {
			mapper.setInstCode(standardMessage, processVo.getInAdapterOsidInstiNo());
		}

		// 환경정보구분코드
		setItemValueIfBlank(standardMessage, "STD_Message.SH_HEDR.ENV_INF_DSCD", getSysOprtEnvDvcd(eaiServerManager));

		// 인터페이스시스템 노드번호
		StandardItem intfSysNodeNoItem = standardMessage.findItem("STD_Message.SH_HEDR.INTF_SYS_NODE_NO");
		if (intfSysNodeNoItem != null && StringUtils.isBlank(intfSysNodeNoItem.getValue())) {
			String instId = eaiServerManager.getInstId(); // fepOnlSvr21 -> 21
			if (instId != null && instId.length() == 2) {
				intfSysNodeNoItem.setValue(String.format("F0%s0%s", instId.substring(0, 1), instId.substring(1, 2)));
			}
		}

		// 전문요청일시
		if (StringUtils.isBlank(mapper.getRecvTime(standardMessage))) {
			mapper.setRecvTime(standardMessage, DatetimeUtil.getCurrentTimeMillis());
		}

		// 조작자번호
		if (StringUtils.isBlank(mapper.getUserId(standardMessage))) {
			// --> "8" + 매체코드 앞 4자리 + "001"
			StandardItem mdKdcdItem = standardMessage.findItem("STD_Message.SH_HEDR.MD_KDCD");
			if (mdKdcdItem != null && StringUtils.isNotBlank(mdKdcdItem.getValue())) {
				String oprNo = "8" + StringUtils.left(mdKdcdItem.getValue(), 4) + "001";
				mapper.setUserId(standardMessage, oprNo);
			} else {
				mapper.setUserId(standardMessage, "80000001");
			}
		}

		// ETI 데이터종류코드
		if (StringUtils.equals(mapper.getSendRecvDivision(standardMessage), STDMessageKeys.SEND_RECV_CD_SEND)) {
			setItemValueIfBlank(standardMessage, "STD_Message.ETI.DAT_KDCD", "ETI");
		}

		// ETI 그룹 활성화
		StandardItem stdEtiHeaderItem = standardMessage.findItem("STD_Message.ETI");
		StandardItem stdEtiHeaderDatKdcdItem = standardMessage.findItem("STD_Message.ETI.DAT_KDCD");
		if (stdEtiHeaderItem != null && stdEtiHeaderDatKdcdItem != null) {
			if (StringUtils.equals(stdEtiHeaderDatKdcdItem.getValue(), "ETI")) {
				stdEtiHeaderItem.setHidden(false);
				stdEtiHeaderItem.setSize(1);
			} else {
				stdEtiHeaderItem.setHidden(true);
				stdEtiHeaderItem.setSize(0);
			}
		}

		// DATA 그룹 활성화
		StandardItem dataItem = standardMessage.findItem("STD_Message.DATA");
		if (dataItem != null) {
			dataItem.setHidden(false);
			dataItem.setSize(1);
		}

		// DATA 데이터종류코드
		if (StringUtils.equals(mapper.getSendRecvDivision(standardMessage), STDMessageKeys.SEND_RECV_CD_SEND)) {
			setItemValueIfBlank(standardMessage, "STD_Message.DATA.DAT_KDCD", "DTI");
		}
	}

	@Override
	public boolean coordinateSetStandardMessageError(StandardMessage standardMessage, InterfaceMapper mapper,
			String errCode, String errMsg) {
		String siteErrCode = null;
		String siteErrMessage = null;
		if (errCode != null) {
			siteErrCode = MessageUtil.getTobeCode(errCode, true);
			if (siteErrCode == null) {
				siteErrCode = errCode;
			}

			siteErrMessage = MessageUtil.getTobeMessage(errCode);
			if (siteErrMessage == null) {
				siteErrMessage = errMsg;
			}
		}

		// 응답 http staus code 기반으로 errCode 설정
		String httpStatus = standardMessage.getHttpStatus();
		if (StringUtils.startsWith(httpStatus, "4")) {
			siteErrCode = "9" + httpStatus;
		} else if (StringUtils.startsWith(httpStatus, "5")) {
			siteErrCode = "9400";
		}
		
		if (siteErrCode != null && !siteErrCode.isEmpty()) {
			standardMessage.setSiteResCode(siteErrCode);
		}
		if (siteErrMessage != null && !siteErrMessage.isEmpty()) {
			standardMessage.setSiteResMsg(siteErrMessage);
		}

		setShHedrGlblIdPrgSrno(standardMessage);

		// 응답결과구분코드
		// N=정상, E=오류, C=대상시스템연결오류, O=타임아웃, F=시스템오류
		StandardItem rspRstDscdItem = standardMessage.findItem("STD_Message.SH_HEDR.RSP_RST_DSCD");
		if (rspRstDscdItem != null) {
			if (EAIServiceMonitor.getInstance().isTimeOutCodes(errCode)) {
				rspRstDscdItem.setValue("O");
			} else {
				rspRstDscdItem.setValue("E");
			}
		}

		StandardItem stdEtiHeaderItem = standardMessage.findItem("STD_Message.ETI");
		if (stdEtiHeaderItem != null) {
			stdEtiHeaderItem.setHidden(true);
			stdEtiHeaderItem.setSize(0);
		}
		StandardItem stdEtoHeaderItem = standardMessage.findItem("STD_Message.ETO");
		if (stdEtoHeaderItem != null) {
			stdEtoHeaderItem.setHidden(true);
			stdEtoHeaderItem.setSize(0);
		}

		// 메시지부 활성화(오류)
		StandardItem msgHeaderItem = standardMessage.findItem("STD_Message.MSG");
		if (msgHeaderItem != null) {
			if (StringUtils.equals(mapper.getSendRecvDivision(standardMessage), STDMessageKeys.SEND_RECV_CD_RECV)) {
				msgHeaderItem.setHidden(false);
				msgHeaderItem.setSize(1);

				setItemValue(standardMessage, "STD_Message.MSG.DAT_KDCD", "ERM");

				StandardItem mainMsgInfReptCnItem = standardMessage.findItem("STD_Message.MSG.MAIN_MSG_INF_REPT_CN");
				if (mainMsgInfReptCnItem != null) {
					int mainMsgCnt = NumberUtils.toInt(mainMsgInfReptCnItem.getValue(), 0);
					StandardItem msgMsgListItem = standardMessage.findItem("STD_Message.MSG._MSG_LIST");
					if (msgMsgListItem != null) {
						if (mainMsgCnt == 0) {
							mainMsgInfReptCnItem.setValue("01");
							msgMsgListItem.setSize(1);
							setItemValue(standardMessage, "STD_Message.MSG._MSG_LIST[0].MSG_CD",
									StringUtils.left(siteErrCode, 10));
							if (StringUtils.startsWith(errMsg, "[")) {
								setItemValue(standardMessage, "STD_Message.MSG._MSG_LIST[0].MAIN_MSG_TXT",
										StringUtils.left(siteErrMessage, 66));
								setItemValue(standardMessage, "STD_Message.MSG._MSG_LIST[0].MAIN_MSG_ADD_TXT",
										StringUtils.left(errMsg, 66));
							} else {
								setItemValue(standardMessage, "STD_Message.MSG._MSG_LIST[0].MAIN_MSG_TXT",
										StringUtils.left(errMsg, 66));
							}
						} else {
							msgMsgListItem.setSize(mainMsgCnt);
						}
					}
				}
			} else {
				msgHeaderItem.setHidden(true);
				msgHeaderItem.setSize(0);
			}
		}

		// DATA부 비활성화
		StandardItem dataItem = standardMessage.findItem("STD_Message.DATA");
		if (dataItem != null) {
			dataItem.setHidden(true);
			dataItem.setSize(0);
		}

		return false; // true 일경우 업무데이터에 오류메시지 설정 (현재 JSON만 컨트롤), false일경우 업무데이터에 null처리
	}

	@Override
	public void coordinateRecvLogInfoForNonStandard(StandardMessage standardMessage, InterfaceMapper mapper) {
//		// GUID SET
//		mapper.nextGuidSeq(standardMessage);
//		String guid = mapper.getGuid(standardMessage);
//		String guidSeq = mapper.getGuidSeq(standardMessage);
//		mapper.setGuid(standardMessage,
//				guid + StringUtils.defaultString(StringUtils.leftPad(guidSeq, UUIDGenerator.GUID_SEQ_LENGTH, '0')));

		// 시스템구분
		mapper.setReqSysCode(standardMessage, EAIServerManager.getInstance().getSystemGubun());

//		// 수신시각 설정
//		mapper.setRecvTime(standardMessage, DatetimeUtil.getCurrentTimeMillis());

		// 전문응답구분
		mapper.setSendRecvDivision(standardMessage, STDMessageKeys.SEND_RECV_CD_RECV);

		// 처리결과
		String procsRsltDvcd = mapper.getResponseType(standardMessage);
		if (StringUtils.isBlank(procsRsltDvcd)) {
			mapper.setResponseType(standardMessage, STDMessageKeys.RESPONSE_TYPE_CODE_N);
		}

		setShHedrGlblIdPrgSrno(standardMessage);

		// 응답결과구분코드
		// N=정상, E=오류, C=대상시스템연결오류, O=타임아웃, F=시스템오류
		setItemValueIfBlank(standardMessage, "STD_Message.SH_HEDR.RSP_RST_DSCD", "N");

		// ETO 데이터종류코드
		setItemValueIfBlank(standardMessage, "STD_Message.ETO.DAT_KDCD", "ETO");

		// ETO 그룹 활성화
		StandardItem stdEtoHeaderItem = standardMessage.findItem("STD_Message.ETO");
		StandardItem stdEtiHeaderItem = standardMessage.findItem("STD_Message.ETI");
		StandardItem stdEtoHeaderDatKdcdItem = standardMessage.findItem("STD_Message.ETO.DAT_KDCD");
		if (stdEtoHeaderItem != null && stdEtoHeaderDatKdcdItem != null) {
			if (StringUtils.equals(stdEtoHeaderDatKdcdItem.getValue(), "ETO")) {
				stdEtoHeaderItem.setHidden(false);
				stdEtoHeaderItem.setSize(1);

				// 대외업무코드
				StandardItem stdEtiHeaderFrotIscdItem = standardMessage.findItem("STD_Message.ETI.FROT_ISCD");
				if (stdEtiHeaderFrotIscdItem != null) {
					setItemValueIfBlank(standardMessage, "STD_Message.ETO.FROT_ISCD",
							stdEtiHeaderFrotIscdItem.getValue());
				}

				// 대외기관코드
				StandardItem stdEtiHeaderFrotBzcdItem = standardMessage.findItem("STD_Message.ETI.FROT_BZCD");
				if (stdEtiHeaderFrotBzcdItem != null) {
					setItemValueIfBlank(standardMessage, "STD_Message.ETO.FROT_BZCD",
							stdEtiHeaderFrotBzcdItem.getValue());
				}

				if (stdEtiHeaderItem != null) {
					stdEtiHeaderItem.setHidden(true);
					stdEtiHeaderItem.setSize(0);
				}
			} else {
				stdEtoHeaderItem.setHidden(true);
				stdEtoHeaderItem.setSize(0);
			}
		}

		// 메시지부 활성화(정상)
		StandardItem msgHeaderItem = standardMessage.findItem("STD_Message.MSG");
		if (msgHeaderItem != null) {
			if (StringUtils.equals(mapper.getSendRecvDivision(standardMessage), STDMessageKeys.SEND_RECV_CD_RECV)) {
				msgHeaderItem.setHidden(false);
				msgHeaderItem.setSize(1);

				StandardItem msgDatKdcdItem = standardMessage.findItem("STD_Message.MSG.DAT_KDCD");
				if (msgDatKdcdItem != null) {
					msgDatKdcdItem.setValue("NRM");
				}

				StandardItem mainMsgInfReptCnItem = standardMessage.findItem("STD_Message.MSG.MAIN_MSG_INF_REPT_CN");
				if (mainMsgInfReptCnItem != null) {
					mainMsgInfReptCnItem.setValue("00");
				}

				StandardItem msgMsgListItem = standardMessage.findItem("STD_Message.MSG._MSG_LIST");
				if (msgMsgListItem != null) {
					msgMsgListItem.setHidden(true);
					msgMsgListItem.setSize(0);
				}
			} else {
				msgHeaderItem.setHidden(true);
				msgHeaderItem.setSize(0);
			}
		}

		// DATA 그룹 활성화
		StandardItem dataItem = standardMessage.findItem("STD_Message.DATA");
		if (dataItem != null) {
			dataItem.setHidden(false);
			dataItem.setSize(1);
		}

		// data.datKdcd
		if (StringUtils.equals(mapper.getSendRecvDivision(standardMessage), STDMessageKeys.SEND_RECV_CD_RECV)) {
			setItemValue(standardMessage, "STD_Message.DATA.DAT_KDCD", "DTO");
		}
	}

	@Override
	public boolean coordinateValidation(StandardMessage standardMessage, ProcessVO vo) {
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		InterfaceMapper mapper = standardManager.getMapper();
		String sr = mapper.getSendRecvDivision(standardMessage);

		StandardItem verItem = standardMessage.findItem("STD_Message.SH_HEDR.VER");
		if (verItem == null || StringUtils.isBlank(verItem.getValue())) {
			return setRequiredItemError(vo, "STD_Message.SH_HEDR.VER", sr);
		}

		StandardItem orgGlblIdItem = standardMessage.findItem("STD_Message.SH_HEDR.ORG_GLBL_ID");
		if (orgGlblIdItem == null || StringUtils.isBlank(orgGlblIdItem.getValue())) {
			return setRequiredItemError(vo, "STD_Message.SH_HEDR.ORG_GLBL_ID", sr);
		}

		StandardItem reqRspDscdItem = standardMessage.findItem("STD_Message.SH_HEDR.REQ_RSP_DSCD");
		if (reqRspDscdItem == null || StringUtils.isBlank(reqRspDscdItem.getValue())) {
			return setRequiredItemError(vo, "STD_Message.SH_HEDR.REQ_RSP_DSCD", sr);
		}

		StandardItem envInfDscdItem = standardMessage.findItem("STD_Message.SH_HEDR.ENV_INF_DSCD");
		if (envInfDscdItem == null || StringUtils.isBlank(envInfDscdItem.getValue())) {
			return setRequiredItemError(vo, "STD_Message.SH_HEDR.ENV_INF_DSCD", sr);
		}

		if (StringUtils.equals(sr, STDMessageKeys.SEND_RECV_CD_RECV)) {
			StandardItem msgDatKdcdItem = standardMessage.findItem("STD_Message.MSG.DAT_KDCD");
			if (msgDatKdcdItem == null || StringUtils.isBlank(msgDatKdcdItem.getValue())) {
				return setRequiredItemError(vo, "STD_Message.MSG.DAT_KDCD", sr);
			}

			StandardItem etoDatKdcdItem = standardMessage.findItem("STD_Message.ETO.DAT_KDCD");
			if (etoDatKdcdItem == null || StringUtils.isBlank(etoDatKdcdItem.getValue())) {
				return setRequiredItemError(vo, "STD_Message.ETO.DAT_KDCD", sr);
			}
		} else {
			StandardItem etiDatKdcdItem = standardMessage.findItem("STD_Message.ETI.DAT_KDCD");
			if (etiDatKdcdItem == null || StringUtils.isBlank(etiDatKdcdItem.getValue())) {
				return setRequiredItemError(vo, "STD_Message.ETI.DAT_KDCD", sr);
			}
		}

		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void coordinateTranEnd1(StandardMessage standardMessage, Properties prop) {
		if (prop == null) {
			return;
		}

		// StandarMessage의 code를 바탕으로 http_status 설정
		if (prop.get(HttpAdapterServiceKey.INBOUND_URI) != null) { // http 어댑터일때만 수행
			String resCode = "0000";
			String resMsg = "정상처리";

			StandardItem msgDatKdcdItem = standardMessage.findItem("STD_Message.MSG.DAT_KDCD");
			if (msgDatKdcdItem != null && StringUtils.equals(msgDatKdcdItem.getValue(), "NRM")) {
				standardMessage.setHttpStatus("200");
			} else {
				StandardItem msgCdItem = standardMessage.findItem("STD_Message.MSG._MSG_LIST[0].MSG_CD");
				if (msgCdItem != null && StringUtils.isNotBlank(msgCdItem.getValue())) {
					resCode = msgCdItem.getValue();
					if (StringUtils.equals(resCode, "9400")) {
						standardMessage.setHttpStatus("500");
					} else if (StringUtils.equals(resCode, "0000")) {
						standardMessage.setHttpStatus("200");
					} else if (StringUtils.startsWith(resCode, "93")) {
						standardMessage.setHttpStatus("200");
					} else if (StringUtils.equalsAny(resCode, "9201", "9202")) {
						standardMessage.setHttpStatus("403");
					} else if (StringUtils.equalsAny(resCode, "9404", "NONE")) {
						standardMessage.setHttpStatus("404");
					} else if (StringUtils.equals(resCode, "9405")) {
						standardMessage.setHttpStatus("405");
					} else if (StringUtils.equalsAny(resCode, "9001", "9002", "9003", "9004", "9005", "9006", "9007")) {
						standardMessage.setHttpStatus("400");
					}
				}

				StandardItem msgTxtItem = standardMessage.findItem("STD_Message.MSG._MSG_LIST[0].MAIN_MSG_TXT");
				if (msgTxtItem != null && StringUtils.isNotBlank(msgTxtItem.getValue())) {
					resMsg = msgTxtItem.getValue();
				}
			}

			Map<String, Object> outPropMap = (Map<String, Object>) prop
					.get(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP);
			if (outPropMap == null) {
				outPropMap = new HashMap<String, Object>();
				prop.put(HttpAdapterServiceKey.OUTBOUND_PROPERTY_MAP, outPropMap);
			}

			if (StringUtils.isNotBlank(standardMessage.getHttpStatus())) {
				outPropMap.put(HttpClient5AdapterServiceSupport.HTTP_STATUS, standardMessage.getHttpStatus());
			}

			outPropMap.put(RES_CODE, resCode);
			outPropMap.put(RES_MSG, resMsg);
		}
	}

	private boolean setRequiredItemError(ProcessVO vo, String path, String sr) {
		vo.setRspErrorCode("RECEAIIRP110");
		if (StringUtils.equals(sr, STDMessageKeys.SEND_RECV_CD_RECV)) {
			vo.setRspErrorMsg("중계시스템 오류가 발생했습니다.(표준전문 필수항목 확인 : " + path + ")");
		} else {
			vo.setErrTypeCode(InboundErrorKeys.IN_ERROR);
			vo.setRspErrorMsg("표준전문 필수항목 확인 : " + path);
		}
		return false;
	}

	private void setShHedrGlblIdPrgSrno(StandardMessage standardMessage) {
		StandardItem glblIdPrgSrnoItem = standardMessage.findItem("STD_Message.SH_HEDR.GLBL_ID_PRG_SRNO");
		if (glblIdPrgSrnoItem != null) {
			if (StringUtils.isBlank(glblIdPrgSrnoItem.getValue())) {
				glblIdPrgSrnoItem.setValue("0001");
			} else {
				int srno = NumberUtils.toInt(glblIdPrgSrnoItem.getValue());
				glblIdPrgSrnoItem.setValue(String.format("%04d", srno + 1));
			}
		}
	}

	public String getSysOprtEnvDvcd(EAIServerManager eaiServerManager) {
		String result = "";
		if (eaiServerManager.isPEAIServer()) { // 운영
			result = "P";
		} else if (eaiServerManager.isDEAIServer()) { // 개발
			result = "D";
		} else if (eaiServerManager.isSEAIServer()) { // 테스트/검증
			result = "T";
		}
		return result;
	}
}
