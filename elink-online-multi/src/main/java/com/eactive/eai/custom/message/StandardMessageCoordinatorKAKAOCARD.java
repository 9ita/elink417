package com.eactive.eai.custom.message;

import java.util.Iterator;
import java.util.Properties;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.AdapterPropManager;
import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.UUIDGenerator;
import com.eactive.eai.inbound.error.InboundErrorKeys;
import com.eactive.eai.inbound.processor.ProcessVO;
import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceKey;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.MessageUtil;
import com.eactive.eai.custom.stderrorcode.ChannelErrorCodeManager;
import com.eactive.eai.custom.stderrorcode.ChannelErrorCodeVO;
import com.eactive.eai.custom.stderrorcode.StdErrorCodeManager;
import com.eactive.eai.custom.stderrorcode.StdErrorCodeVO;
import com.eactive.eai.message.StandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.manager.StandardMessageManager;
import com.eactive.eai.message.service.DefaultStandardMessageCoordinator;
import com.eactive.eai.message.service.InterfaceMapper;
import com.ext.eai.common.stdmessage.STDMessageErrorKeys;
import com.ext.eai.common.stdmessage.STDMessageKeys;

public class StandardMessageCoordinatorKAKAOCARD extends DefaultStandardMessageCoordinator implements KAKAOCARDKEY {
   static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
   //private static int defaultTimeout = 30; 

   @Override
   public void coordinateAfterParsing(StandardMessage standardMessage, Object paramObject, Properties prop) {
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      //표준에서 들어올때 표준전문의 값을 header에 셋팅
      //표준전문 to prop 
      if (EAIServerManager.getInstance().isFEP()) {
         StandardItem gwSesnId = standardMessage.findItem(CARD_GW_SESSION_ID);//transactionId
         StandardItem gwNodeNo = standardMessage.findItem(CARD_GW_INSTANCE_ID);//instanceId
         if (gwSesnId != null && gwNodeNo != null && StringUtils.isNotBlank(gwSesnId.getValue()) && StringUtils.isNotBlank(gwNodeNo.getValue())) {
            prop.put(HttpClientAdapterServiceKey.TRANSACTION_ID, gwSesnId.getValue());
            prop.put(HttpClientAdapterServiceKey.INSTANCE_ID, gwNodeNo.getValue());
         }
      }

      // REST용 전달값 중 api_path 이후의 값을 표준전문 API_PATH에 셋팅
      // 우선순위 변경 hugo 2024-06-10
      // 1.표준전문 API_PATH , 2.URL 주소

      String adapterApiPath = prop.getProperty(HttpAdapterServiceKey.API_PATH);
      String serviceId = mapper.getServiceId(standardMessage);
      String standardApiPath ="";
      if (StringUtils.isNotBlank(adapterApiPath) ) {
         String adapterExtUri = prop.getProperty(HttpAdapterServiceKey.INBOUND_EXTURI);
         /*
          * apiPath 나머지를 추출하기 위해서
          * 예) 어댑터에 설정되어 있는 API_PATH = /api/cts
          *     어댑터에 들어온 INBOUND_EXTURI = /api/cts/cmb/api/user/custom
          *     표준전문에 셋팅하고 싶은값 /cmb/api/user/custom
          */
         standardApiPath = adapterExtUri.replaceAll(adapterApiPath, "");
         if (!standardApiPath.startsWith("/")) {
            standardApiPath = standardApiPath + "/";
         }
      }
      //API경로명에 셋팅
      if (StringUtils.isBlank(serviceId) && standardApiPath.length() > 1){
         mapper.setServiceId(standardMessage,standardApiPath);
      }

      //최초API경로명 - 값이 없을경우에 셋팅한다.
      StandardItem frstApiPathNm = standardMessage.findItem(CARD_FRST_API_PATH_NM);//FRST_API_PATH_NM
      if (frstApiPathNm != null && StringUtils.isBlank(frstApiPathNm.getValue())){
         frstApiPathNm.setValue(mapper.getServiceId(standardMessage));
      }

      //아래로직은 표준전문에서 요청일때 MESSAGE부가 안보이고 응답일때 MESSAGE부 보이게 설정
      String sendRecvDivision = mapper.getSendRecvDivision(standardMessage);
      StandardItem msg = standardMessage.findItem(CARD_MESSAGE);
      if (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_SEND)) {
         msg.setHidden(true);
         msg.setSize(0);
      }
      if (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_RECV)) {
         msg.setHidden(false);
         msg.setSize(1);
      }

      //mci이고 요청 거래시에 설정 인스턴스ID설정
      EAIServerManager server = EAIServerManager.getInstance();
      if (server != null && server.isMCI() && (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_SEND))) {
         //인스턴스ID설정
         String instCode = mapper.getInstCode(standardMessage);
         String localServer = server.getLocalServerName();
         if (instCode != null && localServer != null) {
            mapper.setInstCode(standardMessage, localServer);
         }
         //타임아웃값이 없을경우 default값 설정
         String timeout = mapper.getTimeout(standardMessage);

         int defaultTimeout = getDefaultTimeout();
         if (StringUtils.isBlank(timeout)) {
            mapper.setTimeout(standardMessage, Integer.toString(defaultTimeout));
         }else {
            try {
               Integer.parseInt(timeout);
            }catch(Exception e) {
               mapper.setTimeout(standardMessage, Integer.toString(defaultTimeout));
            }
         }
      }
      //TODO 표준전문 메시지 설정해야됨
      //표준전문에 메시지 부에 값이 있을경우 처리
      if (!msg.isHidden()) {
         String errmsg = mapper.getErrorMsg(standardMessage);
         if (StringUtils.isBlank(errmsg)) {
            String errCode = mapper.getErrorCode(standardMessage);
            if (StringUtils.isNotBlank(errCode)) {
               StdErrorCodeManager manager = StdErrorCodeManager.getInstance();
               StdErrorCodeVO vo = manager.getSTDErrorCode(errCode);
               if (vo != null) {
                  mapper.setErrorMsg(standardMessage, vo.getErrMsg());
                  if (server != null && server.isMCI()) {
                     String type = mapper.getChannelDetailCd(standardMessage);
                     //채널오류코드 셋팅
                     ChannelErrorCodeManager cmanager = ChannelErrorCodeManager.getInstance();
                     ChannelErrorCodeVO cvo = cmanager.getChannelErrorCode(errCode+"_"+type);
                     if (cvo != null) {
                        mapper.setErrorMsg(standardMessage, cvo.getErrMsg());
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   //비표준처리
   public void coordinateAfterCreateMessageByRule(StandardMessage standardMessage, Object paramObject, Properties prop) {
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      //비표준에서 들어올때 header값을 표준전문에 셋팅
      //prop to 표준전문
      if (EAIServerManager.getInstance().isFEP()) {
         String trandactionId = prop.getProperty(HttpClientAdapterServiceKey.TRANSACTION_ID);
         String instanceId = prop.getProperty(HttpClientAdapterServiceKey.INSTANCE_ID);
         if (StringUtils.isNotBlank(trandactionId) && StringUtils.isNotBlank(instanceId)) {
            StandardItem gwSesnId = standardMessage.findItem(CARD_GW_SESSION_ID);//transactionId
            if (gwSesnId != null) {
               gwSesnId.setValue(trandactionId);
            }
            StandardItem gwNodeNo = standardMessage.findItem(CARD_GW_INSTANCE_ID);//instanceId
            if (gwNodeNo != null) {
               gwNodeNo.setValue(instanceId);
            }
         }
      }

      //비표준에서 들어올경우 최초API경로명이 없을경우 셋팅
      String apiPathNm = mapper.getServiceId(standardMessage);
      StandardItem frstApiPathNm = standardMessage.findItem(CARD_FRST_API_PATH_NM);
      if (frstApiPathNm != null && StringUtils.isBlank(frstApiPathNm.getValue()) && StringUtils.isNotBlank(apiPathNm) ) {
         frstApiPathNm.setValue(apiPathNm);
      }

      EAIServerManager eaiServerManager = EAIServerManager.getInstance();

      //HEADER.GUID설정
      mapper.setGuid(standardMessage,GUIDGeneratorKAKAOCARD.getGUID(getSendSystemCode(eaiServerManager)));

      //HEADER.FMSG_REQ_RES_DSTCD 전문요청응답구별코드 : 표준전문값

      //HEADER.FRST_TRNM_IPAD 최초전송IP주소
      mapper.setFirstReqIp(standardMessage, "0.0.0.0");

      // HEADER.FRST_TRNM_BZ_SYS_CD 최초전송업무시스템코드
      StandardItem frstTrnmBzSysCd = standardMessage.findItem(CARD_FRST_TRNM_BZ_SYS_CD);
      if (frstTrnmBzSysCd != null ) {
         frstTrnmBzSysCd.setValue(getSendSystemCode(eaiServerManager));
      }
      // HEADER.TRNM_BZ_SYS_CD 전송업무시스템코드
      StandardItem trnmBzSysCd = standardMessage.findItem(CARD_TRNM_BZ_SYS_CD);
      if (trnmBzSysCd != null ) {
         trnmBzSysCd.setValue(getSendSystemCode(eaiServerManager));
      }
      // HEADER.SYS_ENV_DSTCD 시스템운영환경구분코드
      String operationEnv = mapper.getOperationEnv(standardMessage);
      if (StringUtils.isBlank(operationEnv)) {
         mapper.setOperationEnv(standardMessage, getSysOprtEnvDvcd(eaiServerManager));
      }

//      //HEADER.GNRZ_TMOT_TM 총괄타임아웃시간
//      StandardItem gnrzTmotTm = standardMessage.findItem("HEADER.GNRZ_TMOT_TM");
//      if (gnrzTmotTm != null ) {
//         gnrzTmotTm.setValue("180");
//      }
//
//      //HEADER.TX_TMOT_TM 거래타임아웃시간
//      mapper.setTimeout(standardMessage, "060");

      /////////////COMMON//////////////////////////////////////
//      //COMMON.GROUP_CMP_CD 그룹회사코드
//      StandardItem groupCmpCd = standardMessage.findItem("COMMON.GRP_CM_CD");
//      if (groupCmpCd != null ) {
//         groupCmpCd.setValue("090");
//      }

//      // COMMON.TX_TYPE_DVCD 거래유형구분코드
//      StandardItem txTypeDvcd = standardMessage.findItem("COMMON.TX_TYPE_DVCD");
//      if (txTypeDvcd != null ) {
//         txTypeDvcd.setValue("O");
//      }
//      //COMMON.TX_SYNC_DVCD 거래동기화구분코드   // 여기서 할께 아닌거 같음
//      StandardItem txSyncDvcd = standardMessage.findItem("COMMON.TX_SYNC_DVCD");
//      if (txSyncDvcd != null ) {
//         txSyncDvcd.setValue("S");
//      }
      //API경로	API_PATH : 내부표준전문값
      //원거래복원여부	OTX_RSTR_YN : 내부표준전문값

//      //COMMON.TX_BRCD 거래부점코드
//      StandardItem txBrcd = standardMessage.findItem("COMMON.TX_BRCD");
//      if (txBrcd != null ) {
//         txBrcd.setValue("0000");
//      }
//      //COMMON.RLTR_BRCD 실거래부점코드
//      StandardItem rltrBrcd = standardMessage.findItem("COMMON.RLTR_BRCD");
//      if (rltrBrcd != null ) {
//         rltrBrcd.setValue("0000");
//      }
//      //채널유형코드	CHNL_TYCD  : 내부표준전문값
//      StandardItem chmlTycd = standardMessage.findItem("COMMON.CHNL_TYCD");
//      if (chmlTycd != null ) {
//         chmlTycd.setValue("E");
//      }
//      //채널세부분류코드	CHNL_DTLS_CLCD : 내부표준전문값
//      StandardItem chnlDtlsClcd = standardMessage.findItem("COMMON.CHNL_DTLS_CLCD");
//      if (chnlDtlsClcd != null ) {
//         chnlDtlsClcd.setValue("E");
//      }

      //영업일자	BZOP_DT
      StandardItem bzopDt = standardMessage.findItem(CARD_BZOP_DT);
      if (bzopDt != null ) {
         bzopDt.setValue(DatetimeUtil.getFormattedDate("yyyyMMdd"));
      }

//      //COMMON.TLRNO 텔러번호
//      StandardItem tlrno = standardMessage.findItem("COMMON.TLRNO");
//      if (tlrno != null ) {
//         tlrno.setValue("000000");
//      }

      //거래일자연장여부	TX_DT_EXTNS_YN ?
//      StandardItem txDtExtnsYn = standardMessage.findItem("COMMON.TX_DT_EXTNS_YN");
//      if (txDtExtnsYn != null ) {
//         txDtExtnsYn.setValue("N");
//      }

      //COMMON.TX_DT 거래일자
      StandardItem txDt = standardMessage.findItem(CARD_TX_DT);
      if (txDt != null ) {
         txDt.setValue(DatetimeUtil.getFormattedDate("yyyyMMdd"));
      }
      //COMMON.TX_TIME 거래시각
      StandardItem txTm = standardMessage.findItem(CARD_TX_TIME);
      if (txTm != null ) {
         txTm.setValue(DatetimeUtil.getFormattedDate("HHmmssSSS"));
      }
      //시스템일자	SYS_DT
      //시스템시각	SYS_TIME

      //COMMON.FMSG_REQ_DT 전문요청일자
      StandardItem fmsgReqDt = standardMessage.findItem(CARD_FMSG_REQ_DT);
      if (fmsgReqDt != null ) {
         fmsgReqDt.setValue(DatetimeUtil.getFormattedDate("yyyyMMdd"));
      }
      //COMMON.FMSG_REQ_TIME 전문요청시각
      StandardItem fmsgReqTime = standardMessage.findItem(CARD_FMSG_REQ_TIME);
      if (fmsgReqTime != null ) {
         fmsgReqTime.setValue(DatetimeUtil.getFormattedDate("HHmmssSSS"));
      }

      //아래로직은 표준전문에서 요청일때 MESSAGE부가 안보이고 응답일때 MESSAGE부 보이게 설정
      String sendRecvDivision = mapper.getSendRecvDivision(standardMessage);
      StandardItem msg = standardMessage.findItem(CARD_MESSAGE);
      if (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_SEND)) {
         msg.setHidden(true);
         msg.setSize(0);
      }
      if (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_RECV)) {
         msg.setHidden(false);
         msg.setSize(1);
      }

      //TODO 표준전문 메시지 설정해야됨
      //응답일경우 MESSAGE부에 정상 메시지 헤더를 설정하기 위해서
      if (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_RECV)) {
         //StandardItem outputAtrbCd = standardMessage.findItem(MESSAGE_OUT_ATRB_CD);//출력속성코드
         //outputAtrbCd.setValue("0");

         mapper.setErrorCode(standardMessage, STDMessageErrorKeys.SUCCESS_CODE_VALUE);
         mapper.setErrorMsg(standardMessage, STDMessageErrorKeys.SUCCESS_MSG_VALUE);
         mapper.setResponseType(standardMessage, STDMessageKeys.RESPONSE_TYPE_CODE_N);
      }
   }
   @Override
   public void coordinateInReturnObject(StandardMessage standardMessage) {
      //아래로직은 표준전문에서 응답일때 MESSAGE부가 보이게 하기위해서
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      mapper.setSendRecvDivision(standardMessage, STDMessageKeys.SEND_RECV_CD_RECV);
      StandardItem msg = standardMessage.findItem(CARD_MESSAGE);
      msg.setHidden(false);
      msg.setSize(1);
   }

   @Override
   public void coordinateBeforeInboundErrorResponse(StandardMessage standardMessage) {
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      mapper.setSendRecvDivision(standardMessage, STDMessageKeys.SEND_RECV_CD_RECV);
      StandardItem msg = standardMessage.findItem(CARD_MESSAGE);
      msg.setHidden(false);
      msg.setSize(1);
   }

   @Override
   public boolean coordinateSetStandardMessageError(StandardMessage standardMessage, InterfaceMapper mapper,
                                                    String errCode, String errMsg) {
      String siteErrCode = null;
      String siteErrMessage = null;
      if(errCode != null) {
         siteErrCode = MessageUtil.getTobeCode(errCode);
         siteErrMessage = MessageUtil.getTobeMessage(errCode);
      }

      String sendRecvDivision = mapper.getSendRecvDivision(standardMessage);
      if (StringUtils.equals(sendRecvDivision, STDMessageKeys.SEND_RECV_CD_RECV)) {
         StandardItem msg = standardMessage.findItem(CARD_MESSAGE);
         msg.setHidden(false);
         msg.setSize(1);
      }

      //StandardItem outputAtrbCd = standardMessage.findItem(MESSAGE_OUT_ATRB_CD);//출력속성코드
      //outputAtrbCd.setValue("1");

      if (siteErrCode != null) {
         mapper.setErrorCode(standardMessage, siteErrCode);
      }else if (errCode != null) {
         mapper.setErrorCode(standardMessage, errCode);
      }

      if (siteErrMessage != null) {
         mapper.setErrorMsg(standardMessage, siteErrMessage);
      }else if (errMsg != null){
         mapper.setErrorMsg(standardMessage, errMsg);
      }

      StandardItem outputMsgDesc = standardMessage.findItem(CARD_OUT_MSG_DESC);//출력메시지설명
      if (errMsg != null){
         outputMsgDesc.setValue(errMsg);
      }
      mapper.setResponseType(standardMessage, STDMessageKeys.RESPONSE_TYPE_CODE_E);

      StandardItem errCdItem = standardMessage.findItem(CARD_ERR_CD);
      if (errCdItem != null){
         if (siteErrCode != null) {
            errCdItem.setValue(siteErrCode);
         }else if (errCode != null) {
            errCdItem.setValue(errCode);
         }
      }
      StandardItem errSysCdItem = standardMessage.findItem(CARD_ERR_BZ_SYS_CD);
      if (errSysCdItem != null) {
         EAIServerManager eaiServerManager = EAIServerManager.getInstance();
         errSysCdItem.setValue(eaiServerManager.getSystemType());
      }
      return false;

   }

   @Override
   //복원시
   public void coordinateAfterRestored(StandardMessage dbMessage, StandardMessage responseMessage) {
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      String interfaceId = mapper.getInterfaceId(responseMessage);
      mapper.setInterfaceId(dbMessage, interfaceId);

      String sendRecvDivision = mapper.getSendRecvDivision(responseMessage);
      mapper.setSendRecvDivision(dbMessage, sendRecvDivision);

      String inExDivision = mapper.getInExDivision(responseMessage);
      mapper.setInExDivision(dbMessage, inExDivision);

      String recoverYn = mapper.getRecoverYn(responseMessage);
      mapper.setRecoverYn(dbMessage, recoverYn);

      //복원시 처리결과수신 서비스코드를 서비스코드에 셋팅한다.
      //처리결과수신값이 없을경우 원거래 서비스ID를 셋팅한다.
      String returnServiceId = mapper.getReturnServiceId(dbMessage);
      if (StringUtils.isBlank(returnServiceId)){
         returnServiceId = mapper.getServiceId(dbMessage);
      }
      mapper.setServiceId(dbMessage, returnServiceId);

      //표준전문 메시지 관련 설정
      String dbSendRecvDivision = mapper.getSendRecvDivision(dbMessage);
      StandardItem msg = dbMessage.findItem(CARD_MESSAGE);
      if ( StringUtils.equals(dbSendRecvDivision, STDMessageKeys.SEND_RECV_CD_SEND)) {
         msg.setHidden(true);
         msg.setSize(0);
      }
      if (StringUtils.equals(dbSendRecvDivision, STDMessageKeys.SEND_RECV_CD_RECV)) {
         msg.setHidden(false);
         msg.setSize(1);
      }
      //응답일경우 MESSAGE부 정상설정
      if (StringUtils.equals(dbSendRecvDivision, STDMessageKeys.SEND_RECV_CD_RECV)) {
         //StandardItem outputAtrbCd = dbMessage.findItem(MESSAGE_OUT_ATRB_CD);//출력속성코드
         //outputAtrbCd.setValue("0");

         mapper.setErrorCode(dbMessage, STDMessageErrorKeys.SUCCESS_CODE_VALUE);//출력메시지코드
         mapper.setErrorMsg(dbMessage, STDMessageErrorKeys.SUCCESS_MSG_VALUE);//출력메시지내용
         mapper.setResponseType(dbMessage, STDMessageKeys.RESPONSE_TYPE_CODE_N);
      }
   }
   @Override
   public boolean coordinateIsWaitCheckForSync(StandardMessage responseMessage) {
      StandardItem outputMesgTycd = responseMessage.findItem(CARD_OUT_FMSG_TYCD);
      if (outputMesgTycd != null && StringUtils.equals(outputMesgTycd.getValue(), "9")) {
         return true;
      }

      return false;
   }
   @Override
   public int coordinateForTimeoutCodeToValue(EAIMessage eaiMessage) {
      //앞에 로직에서 변경했기 때문에 거래타임아웃시간 으로 timeout 설정
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      StandardMessage standardMessage = eaiMessage.getStandardMessage();
      String timeout = mapper.getTimeout(standardMessage);
      int resultTimeout = getDefaultTimeout();

      if (!StringUtils.isBlank(timeout)) {
         try {
            resultTimeout = Integer.parseInt(timeout);
         }catch(Exception e) {
         }
      }
      return resultTimeout;
   }
   private int getDefaultTimeout() {
      PropManager manager = PropManager.getInstance();
      int defaultTimeout = 30;
      try {
         String sdefaultTimeout = manager.getProperty("KAKAO_CARD", "DEFAULT_TIMEOUT", Integer.toString(defaultTimeout));
         defaultTimeout = Integer.parseInt(sdefaultTimeout);
      }catch(Exception e) {

      }
      return defaultTimeout;
   }
   @Override
   public boolean coordinateValidation(StandardMessage standardMessage, ProcessVO vo) {
      //RECEAIIRP110	인터페이스 ({1}) 에 표준전문 항목 ({2}) 의 값이 없습니다.
      //RECEAIIRP120	인터페이스 ({1}) 에 표준전문 항목 ({2}) 의 값을 확인하세요.

      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      String interfaceId = mapper.getInterfaceId(standardMessage);

      //여기는 존재여부
      String guid = mapper.getGuid(standardMessage);
      if (StringUtils.isBlank(guid)){
         return setProcessVO(vo,"RECEAIIRP110",interfaceId,"GUID",null,InboundErrorKeys.IN_ERROR);
      }
      String guidSeq = mapper.getGuidSeq(standardMessage);
      if (StringUtils.isBlank(guidSeq)){
         return setProcessVO(vo,"RECEAIIRP110",interfaceId,"GUID",null,InboundErrorKeys.IN_ERROR);
      }
      String sendRecv = mapper.getSendRecvDivision(standardMessage);
      if (StringUtils.isBlank(sendRecv)){
         return setProcessVO(vo,"RECEAIIRP110",interfaceId,"FMSG_REQ_DVCD",null,InboundErrorKeys.IN_ERROR);
      }
      String inEx = mapper.getInExDivision(standardMessage);
      if (StringUtils.isBlank(inEx)){
         return setProcessVO(vo,"RECEAIIRP110",interfaceId,"IOSD_DVCD",null,InboundErrorKeys.IN_ERROR);
      }

      //여기서 부터 유효값
      if (guid.length() + guidSeq.length() != 36){
         return setProcessVO(vo,"RECEAIIRP120",interfaceId,"GUID", guid + guidSeq,InboundErrorKeys.IN_ERROR);
      }
      if (!("S".equals(sendRecv) || "R".equals(sendRecv))){
         return setProcessVO(vo,"RECEAIIRP120",interfaceId,"FMSG_REQ_DVCD",sendRecv,InboundErrorKeys.IN_ERROR);
      }
      if (!("1".equals(inEx) || "2".equals(inEx))){
         return setProcessVO(vo,"RECEAIIRP120",interfaceId,"IOSD_DVCD",inEx,InboundErrorKeys.IN_ERROR);
      }
      return true;
   }
   private boolean setProcessVO(ProcessVO vo, String errorCode, String interfaceId, String key, String value, String ErrTypeCode){
      vo.setRspErrorCode(errorCode);
      if (value == null){
         vo.setRspErrorMsg(ExceptionUtil.make(vo.getRspErrorCode(), new String[]{interfaceId,key}));
      }else{
         vo.setRspErrorMsg(ExceptionUtil.make(vo.getRspErrorCode(), new String[]{interfaceId,key,value}));
      }
      vo.setErrTypeCode(ErrTypeCode);
      return false;
   }
   @Override
   public void coordinateBeforeSendMsg(EAIMessage eaiMessage, Properties callProp) {
      StandardMessageManager standardManager = StandardMessageManager.getInstance();
      InterfaceMapper mapper = standardManager.getMapper();
      EAIServerManager server = EAIServerManager.getInstance();
      StandardMessage standardMessage = eaiMessage.getStandardMessage();
      if (server != null && server.isMCI()) { //MCI 일경우 - 거래타임아웃시간 과 총괄타임아웃시간 을 같은값으로 셋팅 , 값이 없을경우 Default값
         StandardItem gnrzTmotTm = standardMessage.findItem(CARD_GNRZ_TMOT_TM);

         if (gnrzTmotTm != null){
            if (!StringUtils.isBlank(gnrzTmotTm.getValue())){
               mapper.setTimeout(standardMessage,gnrzTmotTm.getValue());
            }else{
               int defaultTimeout = getDefaultTimeout();
               String padingTimeout = StringUtils.leftPad(Integer.toString(defaultTimeout),6,"0");
               gnrzTmotTm.setValue(padingTimeout);
               mapper.setTimeout(standardMessage,padingTimeout);
            }
         }
      }else { //MCI 이외일 경우 처리 (어댑터에 있는 타임아웃기준)
         String outboundAdapterGroupName = eaiMessage.getCurrentSvcMsg().getPsvSysItfTp();
         AdapterGroupVO outboundAdapterGvo = AdapterManager.getInstance().getAdapterGroupVO(outboundAdapterGroupName);
         AdapterPropManager pManager = AdapterPropManager.getInstance();
         int iTimeout = 0;
         String adapterTimeout = "";
         for (Iterator<AdapterVO> it = outboundAdapterGvo.getAdapters(); it.hasNext(); ) {
            AdapterVO vo = it.next();
            Properties prop = pManager.getProperties(vo.getPropGroupName());
            //HTTP TIMEOUT은 ms 단위 / NET timeout 은 초단위
            if ("HTT".equals(outboundAdapterGvo.getType()) || "RST".equals(outboundAdapterGvo.getType())) {
               adapterTimeout = prop.getProperty("HTTP_TIME_OUT");
            } else if ("NET".equals(outboundAdapterGvo.getType())) {
               adapterTimeout = prop.getProperty("timeout");
               if (StringUtils.isNotBlank(adapterTimeout)){
                  adapterTimeout = adapterTimeout +"000";
               }
            }
            if (StringUtils.isBlank(adapterTimeout)){ //default 값 셋팅
               adapterTimeout = Integer.toString(getDefaultTimeout() * 1000);
            }

            try {
               int t = Integer.parseInt(adapterTimeout);
               if (iTimeout < t) {
                  iTimeout = t;
               }
            } catch (Exception e) {
            }
         }
         mapper.setTimeout(standardMessage, StringUtils.leftPad(Integer.toString(iTimeout), 6, "0"));
      }
   }
   @Override
   public void coordinateRecvLogInfoForNonStandard(StandardMessage standardMessage,InterfaceMapper interfaceMapper) {
      // GUID SET
      //interfaceMapper.nextGuidSeq(standardMessage);
      String guid = interfaceMapper.getGuid(standardMessage);
      String guidSeq = interfaceMapper.getGuidSeq(standardMessage);
      interfaceMapper.setGuid(standardMessage,
              guid + StringUtils.defaultString(StringUtils.leftPad(guidSeq, UUIDGenerator.GUID_SEQ_LENGTH, '0')));

      // 시스템구분
      //interfaceMapper.setReqSysCode(standardMessage, EAIServerManager.getInstance().getSystemGubun());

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
   public String coordinateDBLog(String type, EAIMessage message ){
      if ("PGUID".equals(type)){
         return message.getMapper().getGuid(message.getStandardMessage());
      }else if ("ORGGUID".equals(type)){
         return message.getMapper().getGuid2(message.getStandardMessage());
      }else{
         return "";
      }
   }
   private String getSysOprtEnvDvcd(EAIServerManager eaiServerManager) {
      String result = "";
      if (eaiServerManager.isPEAIServer()) { // 운영
         result = "R";
      } else if (eaiServerManager.isDEAIServer()) { // 개발
         result = "D";
      } else if (eaiServerManager.isSEAIServer()) { // 테스트/검증
         result = "T";
      }
      return result;
   }
   private String getSendSystemCode(EAIServerManager eaiServerManager) {
      String result = "";
      if (eaiServerManager.isMCI()) { // MCI
         result = "CIC";
      } else if (eaiServerManager.isEAI()) { // EAI
         result = "CEI";
      } else if (eaiServerManager.isFEP()) { // FEP
         result = "CFP";
      }
      return result;
   }
}