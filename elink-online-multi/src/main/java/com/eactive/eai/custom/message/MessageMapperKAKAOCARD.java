package com.eactive.eai.custom.message;

import com.eactive.eai.message.StandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.manager.StandardMessageManager;
import com.eactive.eai.message.mapper.DefaultMessageMapper;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

public class MessageMapperKAKAOCARD extends DefaultMessageMapper implements KAKAOCARDKEY {

	public StandardMessage mapFromSub(StandardMessage subMessage, StandardMessage orgStandardMessage) throws Exception {
        //당발 응답일때 CBS 추가
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		Map<String, String> mappingMap = standardManager.getVersionMap();
		StandardMessage standardMessage = null;

		if (orgStandardMessage == null) {
			standardMessage = standardManager.getStandardMessage();
		} else {
			standardMessage = orgStandardMessage;
		}
        // Sub -> Standard
		for (Map.Entry<String, String> entry : mappingMap.entrySet()) {
			map(subMessage, entry.getValue(), standardMessage, entry.getKey());
		}
        StandardItem standSendRecvItem = standardMessage.findItem(CARD_FMSG_REQ_DVCD);
        if (standSendRecvItem != null && "S".equals(standSendRecvItem.getValue()) ){
            //MSG에서 refPath 가 MSG하부에 있을때만 보정
            StandardItem msgItem = subMessage.findItem(BANK_MSG);
            if (msgItem != null && !msgItem.isHidden() && msgItem.getRefPath().startsWith(msgItem.getName())){
                standSendRecvItem.setValue("R");
            }
        }

        if (standSendRecvItem != null ){
            if ("S".equals(standSendRecvItem.getValue())) {  //타발요청
                //standardMessage로 변환시 GUID가 없을경우 표준전문 복제
                StandardItem standGuidItem = standardMessage.findItem(CARD_GUID);//카드 GUID
                if (standGuidItem != null ){
                    StandardItem subGuidItem = subMessage.findItem(BANK_GUID);//은행 GUID
                    if (subGuidItem != null){
                        standGuidItem.setValue(subGuidItem.getValue());
                        //STANDARD LNK_GUID 삭제로직
                        StandardItem standLnkGuidItem = standardMessage.findItem(CARD_LNK_GUID);//카드 LNK GUID
                        if (standLnkGuidItem != null){
                            standLnkGuidItem.setValue("");
                        }
                    }
                }
                //당발은 Default값 타발은 매핑
                map(subMessage, BANK_FRST_TRNM_SYS_CD, standardMessage, CARD_FRST_TRNM_BZ_SYS_CD);//최초전송시스템코드
                map(subMessage, BANK_CHNL_TYCD       , standardMessage, CARD_CHNL_TYCD);       //채널유형코드
                map(subMessage, BANK_CHNL_DTLS_CLCD  , standardMessage, CARD_CHNL_DTLS_CLCD);  //채널세부분류코드
            }else{ //당발응답
                //에러코드에 CBS 추가
                StandardItem outMsgCdItem = standardMessage.findItem(CARD_OUT_MSG_CD);
                if (outMsgCdItem != null && !outMsgCdItem.getValue().startsWith("CBS")) {
                    outMsgCdItem.setValue("CBS" + outMsgCdItem.getValue());
                }
                //GUID 와 LNK_GUID 의 33 자리가 같을경우 일련번호를 GUID에 복제한다.
                StandardItem guidItem = standardMessage.findItem(CARD_GUID);//카드GUID
                StandardItem lnkGuidItem = standardMessage.findItem(CARD_LNK_GUID);//카드LNK_GUID
                if (guidItem != null && lnkGuidItem != null && StringUtils.isNotBlank(guidItem.getValue())
                        && StringUtils.isNotBlank(lnkGuidItem.getValue()) && guidItem.getValue().length() >=33
                        && lnkGuidItem.getValue().length() >=33
                ){
                    String guid33 = guidItem.getValue().substring(0,33);
                    String lnkGuid33 = lnkGuidItem.getValue().substring(0,33);
                    if (guid33.equals(lnkGuid33)){
                        guidItem.setValue(lnkGuidItem.getValue());
                        //LNK_GUID 삭제
                        lnkGuidItem.setValue("");
                    }
                }
            }
        }
        setPad(subMessage, BANK_TX_TIME,standardMessage,CARD_TX_TIME,9);
        setPad(subMessage, BANK_SYS_TIME,standardMessage,CARD_SYS_TIME,9);

        setPad(subMessage, BANK_GNRZ_TMOT_TKTM,standardMessage,CARD_GNRZ_TMOT_TM,6);
        setPad(subMessage, BANK_TX_TMOT_TKTM,standardMessage,CARD_TX_TMOT_TM,6);

		return standardMessage;
	}

	public StandardMessage convertToSub(StandardMessage standardMessage, StandardMessage subMessage) throws Exception {
        //응답일때 CBS 제거
		StandardMessageManager standardManager = StandardMessageManager.getInstance();
		if (subMessage == null) {
			subMessage = standardManager.getVersionMessage();
		}
		Map<String, String> mappingMap = standardManager.getVersionMap();

        // Standard -> Sub
		for (Map.Entry<String, String> entry : mappingMap.entrySet()) {
            map(standardMessage, entry.getKey(), subMessage, entry.getValue());
		}

        StandardItem subSendRecvItem = subMessage.findItem(BANK_MESG_DMAN_DVCD);
        if (subSendRecvItem != null){
            if("S".equals(subSendRecvItem.getValue())) { //당발요청
                //은행 GUID가 없을경우 카드GUID 셋팅
                StandardItem subGuidItem = subMessage.findItem(BANK_GUID);//은행GUID
                if (subGuidItem != null){
                    if (StringUtils.isBlank(subGuidItem.getValue())){
                        StandardItem standGuidItem = standardMessage.findItem(CARD_GUID);//카드 GUID
                        if (standGuidItem != null ){
                            subGuidItem.setValue(standGuidItem.getValue());
                        }
                    }
                }
            }else{//타발응답
                //은행GUID가 없으면 카드GUID 복제
                StandardItem subGuidItem = subMessage.findItem(BANK_GUID);//은행 GUID
                if (subGuidItem != null){
                    if (StringUtils.isBlank(subGuidItem.getValue())){
                        StandardItem standGuidItem = standardMessage.findItem(CARD_GUID);//카드 GUID
                        if (standGuidItem != null){
                            subGuidItem.setValue(standGuidItem.getValue());
                        }
                    }
                }

                //LNK_GUID => 뱅크 GUID 로 변경 시 seq 증가
                //StandardItem subGuidItem = subMessage.findItem(BANK_GUID);//은행GUID
                setSeqInc(subGuidItem); //seq 증가
                //당발은 Default값 타발은 매핑
                map(standardMessage, CARD_FRST_TRNM_BZ_SYS_CD, subMessage, BANK_FRST_TRNM_SYS_CD);//최초전송시스템코드
                map(standardMessage, CARD_CHNL_TYCD          , subMessage, BANK_CHNL_TYCD);       //채널유형코드
                map(standardMessage, CARD_CHNL_DTLS_CLCD     , subMessage, BANK_CHNL_DTLS_CLCD);  //채널세부분류코드


                StandardItem procsRsltDvcdItem = subMessage.findItem(BANK_PROCS_RSLT_DVCD); // 은행 처리결과구분코드
                StandardItem msgHedrKncdItem = subMessage.findItem(BANK_MSG_HEDR_KNCD); // 은행 메시지헤더종류코드
                StandardItem outputAtrbCdItem = subMessage.findItem(BANK_OUTPUT_ATRB_CD);  //은행 출력속성코드
                if (procsRsltDvcdItem != null && outputAtrbCdItem != null && msgHedrKncdItem != null){
                    if ("NR".equals(procsRsltDvcdItem.getValue())){
                        outputAtrbCdItem.setValue("0");
                        msgHedrKncdItem.setValue("NM");
                    }else if ("ER".equals(procsRsltDvcdItem.getValue())){
                        outputAtrbCdItem.setValue("1");
                        msgHedrKncdItem.setValue("EM");
                    }
                }


                //에러코드에 CBS제거 및 CBS로 시작하지 않을때 900002 로 셋팅
                StandardItem outMsgCdItem = subMessage.findItem(BANK_OUTPUT_MSG_CD);
                if (outMsgCdItem != null) {
                    if (outMsgCdItem.getValue().startsWith("CBS")) {
                        outMsgCdItem.setValue(outMsgCdItem.getValue().substring(3));
                    } else {
                        outMsgCdItem.setValue("900002");
                    }
                }
                //sub 로 갈때 하위 메시지 재구성
                StandardItem outMsgCdItem1 = subMessage.findItem(BANK_MSGERROR_OUTPUT_MSG_CD);
                if (outMsgCdItem1 != null) {
                    outMsgCdItem1.setValue(outMsgCdItem.getValue());
                }

                StandardItem outMsgCtntItem = subMessage.findItem(BANK_OUTPUT_MSG_CTNT);
                StandardItem outMsgCtntItem1 = subMessage.findItem(BANK_MSGERROR_OUTPUT_MSG_CTNT);
                if (outMsgCtntItem != null && outMsgCtntItem1 != null) {
                    outMsgCtntItem1.setValue(outMsgCtntItem.getValue());
                }

                StandardItem outMsgDescItem = subMessage.findItem(BANK_OUTPUT_MSG_DESC);
                StandardItem outMsgDescItem1 = subMessage.findItem(BANK_MSGERROR_OUTPUT_MSG_DESC);
                if (outMsgDescItem != null && outMsgDescItem1 != null) {
                    outMsgDescItem1.setValue(outMsgDescItem.getValue());
                }
            }
        }
        setPad(standardMessage,CARD_TX_TIME,subMessage, BANK_TX_TIME,8);
        setPad(standardMessage,CARD_SYS_TIME,subMessage, BANK_SYS_TIME,8);

        setPad(standardMessage,CARD_GNRZ_TMOT_TM,subMessage, BANK_GNRZ_TMOT_TKTM,3);
        setPad(standardMessage,CARD_TX_TMOT_TM,subMessage, BANK_TX_TMOT_TKTM,3);


        //타발응답일때 System에러일경우 DataHeader가 셋팅되어 들어오는경우 때문에 처리
        StandardItem procsRsltDvcdItem = subMessage.findItem(BANK_PROCS_RSLT_DVCD);
        if (procsRsltDvcdItem != null ){
            StandardItem dataPartItem = subMessage.findItem(BANK_DATAPART);
            if (procsRsltDvcdItem != null ){
                if (!"ER".equals(procsRsltDvcdItem.getValue())) {
                    dataPartItem.setHidden(false);
                    dataPartItem.setSize(1);
                }else {
                    dataPartItem.setHidden(true);
                    dataPartItem.setSize(0);
                }
            }
        }
		return subMessage;
	}
    private void setSeqInc(StandardItem subGuidItem){
        if (subGuidItem != null && subGuidItem.getValue().length() == 36){
            String guid = subGuidItem.getValue().substring(0,33);
            String seq = subGuidItem.getValue().substring(33);
            int iseq = 1;
            try{
                iseq = Integer.parseInt(seq);
            }catch(Exception e){

            }
            iseq ++;
            String rseq = StringUtils.leftPad(Integer.toString(iseq),3,"0");
            subGuidItem.setValue(guid+rseq);
        }
    }
    public void setPad(StandardMessage sourceMessage, String sourcePath, StandardMessage targetMessage,
                    String targetPath, int targetLength) {
        if (sourceMessage == null || org.apache.commons.lang3.StringUtils.isBlank(sourcePath) || targetMessage == null
                || org.apache.commons.lang3.StringUtils.isBlank(targetPath)) {
            return;
        }
        StandardItem sItem = sourceMessage.findItem(sourcePath);
        StandardItem tItem = targetMessage.findItem(targetPath);
        if (sItem != null && tItem != null) {
            if (StringUtils.isNotBlank(sItem.getValue())) {
                if (sItem.getValue().length() > targetLength){
                    tItem.setValue(sItem.getValue().substring(0,targetLength));
                }else{
                    tItem.setValue(StringUtils.rightPad(sItem.getValue(),targetLength,"0"));
                }

            }
        }
    }

}
