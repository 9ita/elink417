package com.eactive.eai.rms.ext.mmi;

public interface MMIParserKey {
	public static String KBSTANDARD             = "K";
	//어댑터 위치                                    
	public static String SRC                    = "SRC";
	public static String TGT                    = "TGT";
	public static String RES_SRC                = "RES_SRC";
	                                            
	//interface 관련                              
	public static String ATTRINFO               = "attrinfo";
	public static String MMI_IF_ID              = "mmi_if_id";
	public static String VER                    = "ver";
	public static String INTERFACE_TYPE         = "interface_type";
	public static String APP_CD                 = "app_cd";
	public static String SYS_INF_CD             = "sys_inf_cd";
	public static String SYS_INF_NM             = "sys_inf_nm";
	public static String RES_INF_CD             = "res_inf_cd";
	public static String EAI_SYS_DSTCD          = "eai_sys_dstcd";//내외부구분코드	
	public static String INF_TYPE               = "inf_type";   //1:취급(당발) 2:개벌(타발) 대외거래만 들어옮
	                                            
	public static String SRC_SYS_ID             = "src_sys_id";
	public static String TRG_SYS_ID             = "trg_sys_id";
	public static String RES_SRC_SYS_ID         = "res_src_sys_id";
                                                
	public static String SRC_SYS_TYPE             = "src_sys_type";
	public static String TRG_SYS_TYPE             = "trg_sys_type";
	//                                          
	public static String EXTHE01INFO            = "exthe01info";
	public static String EAI_SVC_NAME           = "eai_svc_name";
	public static String FLOW_CTRL_ROUT_NAME    = "flow_ctrl_rout_name";	
                                                
	//                                          
	public static String EXTHS01INFO            = "exths01info";
	public static String BZWK_SVC_KEY_NAME      = "bzwk_svc_key_name";
	public static String COMMON_OGTRAN_RSTR_YN  = "common_ogtran_rstr_yn";

	//
	public static String MSGINFO                = "msginfo";
	public static String MSG_FLD_START_SITU_VAL = "msg_fld_start_situ_val";
	public static String MSG_FLD_LEN            = "msg_fld_len";	
	
	public static String RESTOPTION             = "restOption";
	public static String DEPLOY_ID              = "deploy_id";
	
	public static String STD_ERR_MPNG           = "std_err_mpng";//표준 에러코드 사용여부

	//공통
	public static String ID                     = "id";
	public static String DESC                   = "desc";
	public static String DEFAULT                = "default";
	
	//layout관련
	public static String EAI_LAYOUT_CODE        = "eai_layout_code";
	public static String EAI_APP_CODE           = "eai_app_code";
	public static String TYPE                   = "type";
	public static String LEN                    = "len";
	public static String SCALE                  = "scale";
	public static String ROWCOUNT               = "rowcount";
	public static String LOG_KEY                = "log_key";
	public static String TRAN_KEY               = "tran_key";
	public static String NO                     = "no";
	public static String DEPTH                  = "depth";	
	public static String MAX_CNT                = "max_cnt";
	public static String MASK                   = "mask";
	public static String CONVERT                = "convert";
	public static String DISPLAY                = "display";
	
	//변환
	public static String INPUTMAP               = "Inputmap";
	public static String FROM                   = "from";
	public static String TO                     = "to";
	public static String LINK                   = "link";
	public static String COLIDX                 = "colidx";
	public static String FUNC                   = "func";
	public static String MPNG_SEQ               = "mpng_seq";
	
	//layout 항목 종류
	public static String GROUP                  = "GROUP";
	public static String GRID                   = "GRID";
	public static String FLD                    = "FLD";
	public static String COLUMN                 = "COLUMN";
	public static String ATTR                   = "ATTR";
	
	//삭제관련
	//public static String MMI_IF_ID            = "mmi_if_id";
	public static String MMI_IO_ID              = "mmi_io_id";
	public static String INTERFACE              = "Interface";
	public static String FORMAT                 = "Format";
	public static String DELETE_INFO            = "Delete_info";
	public static String MODID                  = "modid";
	

}
