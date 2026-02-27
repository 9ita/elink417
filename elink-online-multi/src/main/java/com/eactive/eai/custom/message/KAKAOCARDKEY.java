package com.eactive.eai.custom.message;


public interface KAKAOCARDKEY {

	//MessageMapperKAKAOCARD
    public static String CARD_GUID                     = "HEADER.GUID";
    public static String CARD_FMSG_REQ_DVCD            = "HEADER.FMSG_REQ_DVCD";
    public static String CARD_FRST_TRNM_BZ_SYS_CD      = "HEADER.FRST_TRNM_BZ_SYS_CD";
    public static String CARD_TRNM_BZ_SYS_CD           = "HEADER.TRNM_BZ_SYS_CD";//전송업무시스템코드
    public static String CARD_GNRZ_TMOT_TM             = "HEADER.GNRZ_TMOT_TM";
    public static String CARD_TX_TMOT_TM               = "HEADER.TX_TMOT_TM";
    public static String CARD_LNK_GUID                 = "HEADER.LNK_GUID";


    public static String CARD_FRST_API_PATH_NM         = "COMMON.FRST_API_PATH_NM";//최초API경로명
    public static String CARD_CHNL_TYCD                = "COMMON.CHNL_TYCD";
    public static String CARD_CHNL_DTLS_CLCD           = "COMMON.CHNL_DTLS_CLCD";
    public static String CARD_BZOP_DT                  = "COMMON.BZOP_DT";//영업일자
    public static String CARD_TX_DT                    = "COMMON.TX_DT";//거래일자
    public static String CARD_TX_TIME                  = "COMMON.TX_TIME";
    public static String CARD_SYS_TIME                 = "COMMON.SYS_TIME";
    public static String CARD_FMSG_REQ_DT              = "COMMON.FMSG_REQ_DT";//전문요청일자
    public static String CARD_FMSG_REQ_TIME            = "COMMON.FMSG_REQ_TIME";//전문요청시각
    public static String CARD_OUT_FMSG_TYCD            = "COMMON.OUT_FMSG_TYCD";//출력전문유형코드
    public static String CARD_ERR_CD                   = "COMMON.ERR_CD";//오류코드
    public static String CARD_ERR_BZ_SYS_CD            = "COMMON.ERR_BZ_SYS_CD";//오류업무시스템코드

    public static String CARD_SESSION_ID               = "INTERFACE_COMMON.MCI_SESN_ID";
    public static String CARD_INSTANCE_ID              = "INTERFACE_COMMON.MCI_INSTNC_ID";
    public static String CARD_GW_SESSION_ID            = "INTERFACE_COMMON.GTWY_SESN_ID";
    public static String CARD_GW_INSTANCE_ID           = "INTERFACE_COMMON.GTWY_INSTNC_ID";

    public static String CARD_MESSAGE                  = "MESSAGE";//메시지부
    public static String CARD_OUT_MSG_CD               = "MESSAGE.OUT_MSG_CD";
    public static String CARD_OUT_MSG_DESC             = "MESSAGE.OUT_MSG_DESC";//출력메시지설명


    ////////여기서 부터 뱅크/////////////////
	public static String BANK_GUID                     = "Header.GUID";
	public static String BANK_FRST_TRNM_SYS_CD         = "Header.FRST_TRNM_SYS_CD";
	public static String BANK_MESG_DMAN_DVCD           = "Header.MESG_DMAN_DVCD";
	public static String BANK_GNRZ_TMOT_TKTM           = "Header.GNRZ_TMOT_TKTM";
	public static String BANK_TX_TMOT_TKTM             = "Header.TX_TMOT_TKTM";
	public static String BANK_CHNL_TYCD                = "Common.CHNL_TYCD";
	public static String BANK_CHNL_DTLS_CLCD           = "Common.CHNL_DTLS_CLCD";
	public static String BANK_PROCS_RSLT_DVCD          = "Common.PROCS_RSLT_DVCD";
	public static String BANK_TX_TIME                  = "Common.TX_TIME";
	public static String BANK_SYS_TIME                 = "Common.SYS_TIME";

	public static String BANK_MSG             		   = "Message";
	public static String BANK_MSG_HEDR_KNCD            = "Message.MSG_HEDR_KNCD";
	public static String BANK_MSG_HEDR_LEN    		   = "Message.MSG_HEDR_LEN";
	public static String BANK_OUTPUT_ATRB_CD           = "Message.OUTPUT_ATRB_CD";
	public static String BANK_OUTPUT_MSG_CD            = "Message.OUTPUT_MSG_CD";
	public static String BANK_OUTPUT_MSG_CTNT          = "Message.OUTPUT_MSG_CTNT";
	public static String BANK_OUTPUT_MSG_DESC          = "Message.OUTPUT_MSG_DESC";
	public static String BANK_OUTPUT_MSG_NCNT 		   = "Message.OUTPUT_MSG_NCNT";
	public static String BANK_MSGERROR_OUTPUT_MSG_CD   = "Message.MSGERROR[0].OUTPUT_MSG_CD";
	public static String BANK_MSGERROR_OUTPUT_MSG_CTNT = "Message.MSGERROR[0].OUTPUT_MSG_CTNT";
	public static String BANK_MSGERROR_OUTPUT_MSG_DESC = "Message.MSGERROR[0].OUTPUT_MSG_DESC";
	public static String BANK_DATAPART                 = "DataPart";
	public static String BANK_DATA_HEDR_LEN   		   = "DataPart.DataHeader.DATA_HEDR_LEN";

}
