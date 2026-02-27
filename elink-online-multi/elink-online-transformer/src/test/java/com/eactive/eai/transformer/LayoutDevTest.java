package com.eactive.eai.transformer;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.engine.Transformer;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class LayoutDevTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public LayoutDevTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(LayoutDevTest.class);
    }

    public void setUp() throws Exception {
        // 변환 초기화
        engine = TransformEngine.getInstance();

        if (!engine.isStarted()) {
            engine.start();
        } 
    }

    public void tearDown() throws Exception {
        //
    }
	public void atest1Mcc() throws Exception {
		//기억 안남
		System.out.println("JSON int Test ==============================================================");
      //----------------------------------------------------------------------
      // source message 생성
      //----------------------------------------------------------------------
//		String data ="{\"EAI_EITTCBK00000001_REQ2\":{\"tracekey1\":\"00000\",\"grid1Count\":1,\"trancode1\":\"0200\",\"trancode2\":\"800\",\"grid1\":[{\"data2\":\"data2\",\"data1\":\"data1\"}],\"tracekey2\":\"{{index}}\",\"bizkey1\":\"bizkey1\",\"add1\":\"add1\",\"bizkey2\":\"bizkey2\"}}              ";
		String data ="{\"ADE_TDAS00020543_RES\":{\"REG_DVSN_S1\":\"1\",\"OGDP_YM\":\"202001\",\"INQ_PAGENO\":1,\"INQ_PAGEPERCNT\":0,\"INQ_PAGEDVSN\":\"\",\"GRID_ROWCNT\":2,\"GRID_DATAGRID\":[{\"CTRT_CURY_CD\":\"EUR\",\"MM_SDR_PRC\":1.245880,\"YR_SDR_PRC\":1.227600},{\"CTRT_CURY_CD\":\"USD\",\"MM_SDR_PRC\":1.376950,\"YR_SDR_PRC\":1.422000}]}}              ";
		
      Message source = MessageFactory.getFactory().getMessage("ADE_TDAS00020543_RES");
      System.out.println("data=\n" +data);
      source.setData(data);
      System.out.println(source);
      System.out.println(source.getData());

	} 
	public void atest2Fep() throws Exception {
		System.out.println("JSON int Test ==============================================================");
		//----------------------------------------------------------------------
		// source message 생성
		//----------------------------------------------------------------------
		String data ="{\"ADH_IDAS00020212_REQ\":{    \"TRNS_ID_S9\": \"\",    \"SYS_ID_S3\": \"BAS\",    \"TLGR_LEN_S5\": \"04133\",    \"DATA_DVSN_S1\": \"T\",    \"INSC_ID_S3\": \"971\",    \"BANK_DVSN_S2\": \"01\",    \"BANK_ID_S3\": \"071\",    \"TLGR_BYKD_CD_S4\": \"0200\",    \"DLNG_DVSN_CD_S6\": \"Y53100\",    \"SDRV_S1\": \"1\",    \"STAT_CD_S3\": \"000\",    \"RSPNS_CD_S3\": \"\",    \"TLGR_TRSM_YMD_S8\": \"20211020\",    \"TLGR_TRSM_HR_S6\": \"134457\",    \"BANK_TLGR_NO_S8\": \"00000002\",    \"INSC_TLGR_NO_S8\": \"\",    \"DLNG_OCRN_YMD_S8\": \"20211020\",    \"FULL_TLGR_CNT_S2\": \"01\",    \"NOW_TLGR_SEQ_NO_S2\": \"01\",    \"PRCR_TMNL_NO_S15\": \"\",    \"SYNC_ASYN_PRCS_DVSN_S1\": \"A\",    \"BRAN_NO_S4\": \"0015\",    \"BANK_ADD_DEF_S25\": \"\",    \"INSC_ADD_DEF_S30\": \"\",    \"JOB_DVSN_CD_S2\": \"01\",    \"RSDN_NO_S13\": \"1111111111111\",    \"CUST_NM_S60\": \"111111111111\",    \"ISTM_MAMT_S15\": \"000000000000000\",    \"ODIN_LBRR_CNT_S5\": \"00000\",    \"OPTN_DATAGRID\": [        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        }    ]}}";
		
		Message source = MessageFactory.getFactory().getMessage("ADH_IDAS00020212_REQ");
		System.out.println("data=\n" +data);
		source.setData(data);
		System.out.println(source);
		System.out.println(source.getData());
		
	} 
	public void atest3Mcc() throws Exception {
		//Group 여러개중에 1개만 셋팅. 오류내용 : 셋팅오류 발생
		System.out.println("JSON int Test ==============================================================");
		//----------------------------------------------------------------------
		// source message 생성
		//----------------------------------------------------------------------
		String data ="{\"CEH_SATM00020213_REQ\":{  \"INPTCOMN_DATAGROUP\":{\"DEPS_ACCT_EPWD\":\"\",\"GIVE_AMT\":\"230000\",\"CHEK_ROWCNT\":1,\"CHEK_DATAGRID\":[{\"CHEK_NKND_CD\":\"13\",\"PBLCN_NOSH_I3\":2,\"CHEK_BGNG_NO\":\"00000002\",\"CHEK_AMT\":\"200000\"}],\"DLNG_EXCN_NO\":\"\",\"TRSF_DLNG_AMT\":0,\"BKCK_GIVE_AMT_B15\":\"200000\"}}}";
//		String data ="{\"CEH_SATM00020213_REQ\":{  \"INPTCOMN_DATAGROUP\":{\"DEPS_ACCT_EPWD\":\"\",\"GIVE_AMT\":\"230000\",\"CHEK_ROWCNT\":1,\"CHEK_DATAGRID\":[{\"CHEK_NKND_CD\":\"13\",\"PBLCN_NOSH_I3\":2,\"CHEK_BGNG_NO\":\"00000002\",\"CHEK_AMT\":\"200000\"}],\"DLNG_EXCN_NO\":\"\",\"TRSF_DLNG_AMT\":0,\"BKCK_GIVE_AMT_B15\":\"200000\"},\"INPT588402_DATAGROUP\" : {\"ZPAY_DLNG_DVSN_CD\":\"1\"},}}";
		
		Message source = MessageFactory.getFactory().getMessage("CEH_SATM00020213_REQ");
		System.out.println("data=\n" +data);
		source.setData(data);
		System.out.println(source);
		System.out.println(source.getData());
		
	} 
	public void test4Mcc() throws Exception {
		//마지막에 배열의 {} 일경우. 오류내용 : INQ_DATAGRID 없어졌음.
		System.out.println("JSON int Test ==============================================================");
		//----------------------------------------------------------------------
		// source message 생성
		//----------------------------------------------------------------------
		String data ="{\"ATK_TDAS00021995_RES\":{\"CUST_NM_S60\":\"SLQMbGtGCvwjW2scw\\/GYeU==\",\"INQ_PAGEDVSN\":\"N\",\"INQ_PAGENO\":1,\"INQ_PAGEPERCNT\":40,\"INQ_DATACNT\":23,\"INQ_ROWCNT\":23,\"INQ_DATAGRID\":[{\"OTPT_PRCS_CLUS_NM1_S100\":\"[고객정보]\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"이용자ID\",\"OTPT_PRCS_CN1_S100\":\"WANG1234\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"고객명\",\"OTPT_PRCS_CN1_S100\":\"SLQMbGtGCvwjW2scw\\/GYeU==\",\"OTPT_PRCS_CLUS_NM2_S100\":\"고객구분\",\"OTPT_PRCS_CN2_S100\":\"01 : 개인내국인\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"고객번호\",\"OTPT_PRCS_CN1_S100\":\"110258666\",\"OTPT_PRCS_CLUS_NM2_S100\":\"실명번호\",\"OTPT_PRCS_CN2_S100\":\"qHqB0iYFmqe2NtD5hWnlpU==\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"이메일\",\"OTPT_PRCS_CN1_S100\":\"DhM3qI\\/hlkL8q3TfndJfqE==@99\",\"OTPT_PRCS_CLUS_NM2_S100\":\"장애여부\",\"OTPT_PRCS_CN2_S100\":\"0:없음\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"전화번호\",\"OTPT_PRCS_CN1_S100\":\"031-ZVcNygHgzfCV591oa90X9+==-rOEoOF6Z2W8\\/WrtnMpbQzU==\",\"OTPT_PRCS_CLUS_NM2_S100\":\"휴대폰번호\",\"OTPT_PRCS_CN2_S100\":\"010-eiR3PXgFZGcDTJYxd8MMv+==-rOEoOF6Z2W8\\/WrtnMpbQzU==\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\" \",\"OTPT_PRCS_CN1_S100\":\" \",\"OTPT_PRCS_CLUS_NM2_S100\":\" \",\"OTPT_PRCS_CN2_S100\":\" \"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"[약정내용]\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"채널구분\",\"OTPT_PRCS_CN1_S100\":\"23\",\"OTPT_PRCS_CLUS_NM2_S100\":\"약정상태\",\"OTPT_PRCS_CN2_S100\":\"3 : 인증서미등록\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"1일이체한도\",\"OTPT_PRCS_CN1_S100\":\"100,000,000\",\"OTPT_PRCS_CLUS_NM2_S100\":\"1회이체한도\",\"OTPT_PRCS_CN2_S100\":\"100,000,000\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"입금계좌지정서비스약정여부\",\"OTPT_PRCS_CN1_S100\":\" 미약정\",\"OTPT_PRCS_CLUS_NM2_S100\":\"이체한도승인고객\",\"OTPT_PRCS_CN2_S100\":\" 미승인\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"출금계좌등록 및 계좌해지방법\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"최종로그인일자\",\"OTPT_PRCS_CN1_S100\":\"2021-12-07\",\"OTPT_PRCS_CLUS_NM2_S100\":\"최종로그인시각\",\"OTPT_PRCS_CN2_S100\":\"09:50:07\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"일시정지사유\",\"OTPT_PRCS_CLUS_NM2_S100\":\"최종이체일자\",\"OTPT_PRCS_CN2_S100\":\"2021-12-07\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\" \",\"OTPT_PRCS_CN1_S100\":\" \",\"OTPT_PRCS_CLUS_NM2_S100\":\" \",\"OTPT_PRCS_CN2_S100\":\" \"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"[보안매체정보]\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"보안매체종류\",\"OTPT_PRCS_CN1_S100\":\"\",\"OTPT_PRCS_CLUS_NM2_S100\":\"보안매체상태\",\"OTPT_PRCS_CN2_S100\":\"0 : 정상\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"보안매체일련번호\",\"OTPT_PRCS_CN1_S100\":\"901003256\",\"OTPT_PRCS_CLUS_NM2_S100\":\"OTP업체명\",\"OTPT_PRCS_CN2_S100\":\"019 : null\"},{\"OTPT_PRCS_CLUS_NM1_S100\":\" \",\"OTPT_PRCS_CN1_S100\":\" \",\"OTPT_PRCS_CLUS_NM2_S100\":\" \",\"OTPT_PRCS_CN2_S100\":\" \"},{\"OTPT_PRCS_CLUS_NM1_S100\":\"[최초약정정보]\",\"OTPT_PRCS_CN1_S100\":\" \",\"OTPT_PRCS_CLUS_NM2_S100\":\" \",\"OTPT_PRCS_CN2_S100\":\" \"},{\"OTPT_PRCS_CLUS_NM1_S100\":\" \",\"OTPT_PRCS_CN1_S100\":\" \",\"OTPT_PRCS_CLUS_NM2_S100\":\" \",\"OTPT_PRCS_CN2_S100\":\" \"},{},{\"OTPT_PRCS_CLUS_NM1_S100\":\"이용PC사전등록여부\"}]}}";
		
		Message source = MessageFactory.getFactory().getMessage("ATK_TDAS00021995_RES");
		System.out.println("data=\n" +data);
		source.setData(data);
		
		Transformer transformer = engine.getTransformer();
		Message target = transformer.transform("TRANSFORM_ATK_MUTMDAS00021394S1_RES", new Message[] { source });
		System.out.println(target.toString());
		
	} 
    
}
