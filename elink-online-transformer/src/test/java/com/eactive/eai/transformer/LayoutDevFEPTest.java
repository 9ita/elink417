package com.eactive.eai.transformer;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.transformer.engine.TransformEngine;
import com.eactive.eai.transformer.message.Message;
import com.eactive.eai.transformer.message.MessageFactory;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;


public class LayoutDevFEPTest extends TestCase {
	protected static Logger logger = Logger.getLogger("transformer");

	TransformEngine engine = null;
    
    
    public LayoutDevFEPTest(String name) {
        super(name);
    }

    public static Test suite() {
        /*
        * the dynamic way
        */
        return new TestSuite(LayoutDevFEPTest.class);
    }

    public void setUp() throws Exception {
        // 
        engine = TransformEngine.getInstance();

        if (!engine.isStarted()) {
            engine.start();
        } 
    }

    public void tearDown() throws Exception {
        //
    }
	public void test2Fep() throws Exception {
		//
		System.out.println("JSON int Test ==============================================================");
		//----------------------------------------------------------------------
		// source message 
		//----------------------------------------------------------------------
		String data ="{\"ADH_IDAS00020212_REQ\":{    \"TRNS_ID_S9\": \"\",    \"SYS_ID_S3\": \"BAS\",    \"TLGR_LEN_S5\": \"04133\",    \"DATA_DVSN_S1\": \"T\",    \"INSC_ID_S3\": \"971\",    \"BANK_DVSN_S2\": \"01\",    \"BANK_ID_S3\": \"071\",    \"TLGR_BYKD_CD_S4\": \"0200\",    \"DLNG_DVSN_CD_S6\": \"Y53100\",    \"SDRV_S1\": \"1\",    \"STAT_CD_S3\": \"000\",    \"RSPNS_CD_S3\": \"\",    \"TLGR_TRSM_YMD_S8\": \"20211020\",    \"TLGR_TRSM_HR_S6\": \"134457\",    \"BANK_TLGR_NO_S8\": \"00000002\",    \"INSC_TLGR_NO_S8\": \"\",    \"DLNG_OCRN_YMD_S8\": \"20211020\",    \"FULL_TLGR_CNT_S2\": \"01\",    \"NOW_TLGR_SEQ_NO_S2\": \"01\",    \"PRCR_TMNL_NO_S15\": \"\",    \"SYNC_ASYN_PRCS_DVSN_S1\": \"A\",    \"BRAN_NO_S4\": \"0015\",    \"BANK_ADD_DEF_S25\": \"\",    \"INSC_ADD_DEF_S30\": \"\",    \"JOB_DVSN_CD_S2\": \"01\",    \"RSDN_NO_S13\": \"1111111111111\",    \"CUST_NM_S60\": \"111111111111\",    \"ISTM_MAMT_S15\": \"000000000000000\",    \"ODIN_LBRR_CNT_S5\": \"00000\",    \"OPTN_DATAGRID\": [        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        },        {            \"OPTN_KEY_S20\": \"12345678901234567890\",            \"OPTN_VAL_S20\": \"12345678901234567890\"        }    ]}}";
		
		Message source = MessageFactory.getFactory().getMessage("ADH_IDAS00020212_REQ");
		System.out.println("data=\n" +data);
		source.setData(data);
		System.out.println(source);
		System.out.println(source.getData());
		
	} 

    
}
