<%@ page import="java.io.*, java.util.*"%>
<%@ page language="java" contentType="text/html;charset=UTF-8"%>

<%@ page import="com.eactive.eai.adapter.Keys"%>
<%@ page import="com.eactive.eai.adapter.ElinkAdapter"%>
<%@ page import="com.eactive.eai.adapter.ElinkAdapterFactory"%>
<%@ page import="com.eactive.eai.adapter.wca.data.WCAHeader"%>
<%@ page import="com.eactive.eai.adapter.wca.util.CodeCvrt"%>
<%@ page import="com.eactive.eai.adapter.wca.util.MyLog"%>
<%@ page import="com.eactive.eai.adapter.wca.util.MyUtil"%>
<%@ page import="com.eactive.eai.common.property.PropManager"%>
<%@ page import="com.eactive.eai.common.util.StringUtil"%>
<%@ page import="java.util.Properties"%>


<%
	ElinkAdapter adapter  = null;    
    MyLog			myLog = null;
    
    String sTestCode = "";
    int	nMassSerialNo = 9;
    
    // for test
    int nThreadId = 0, nTestCnt = 0;
    int				nSndLen;
    
    byte[] bWithdraw1 = {
	        (byte)0xE3,(byte)0xE7,(byte)0xC1,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF2,(byte)0x40,(byte)0xE3,(byte)0xF7,(byte)0xF2,(byte)0xF4,(byte)0xF7,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF7,(byte)0xE3,(byte)0xF2,(byte)0xE3,(byte)0xC8,(byte)0xF0,(byte)0xF0,
	        (byte)0x40,(byte)0x40,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF2,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF4,(byte)0xF5,(byte)0x40,(byte)0x40,(byte)0x80,(byte)0x80,(byte)0x81,(byte)0x80,(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0xC3,(byte)0xF0,
	        (byte)0xF0,(byte)0xF0,(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0x40,(byte)0x00,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
	        (byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0xF7,(byte)0xF2,(byte)0xF4,(byte)0xF7,(byte)0x1F,(byte)0xF0,(byte)0xF4,(byte)0xF0,
	        (byte)0xF8,(byte)0x1F,(byte)0xF0,(byte)0xF1,(byte)0x1F,(byte)0xF0,(byte)0x1F,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF1,(byte)0x1F,(byte)0xF0,(byte)0xF0,(byte)0x1F,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF1,
	        (byte)0xF0,(byte)0xF0,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x9D,(byte)0xA1,(byte)0x9D,(byte)0xA1,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,
	        (byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F	        
	};
	
	byte[] bWithdraw2 = {
	        (byte)0xE3,(byte)0xE7,(byte)0xC1,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF2,(byte)0x40,(byte)0xE3,(byte)0xF7,(byte)0xF2,(byte)0xF4,(byte)0xF7,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF7,(byte)0xE3,(byte)0xF2,(byte)0xE3,(byte)0xC8,(byte)0xF0,(byte)0xF0,
	        (byte)0x40,(byte)0x40,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF2,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF4,(byte)0xF5,(byte)0x40,(byte)0x40,(byte)0x80,(byte)0x80,(byte)0x81,(byte)0x80,(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0xC3,(byte)0xF0,
	        (byte)0xF5,(byte)0xF1,(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0x40,(byte)0x00,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
	        (byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0xF7,(byte)0xF2,(byte)0xF4,(byte)0xF7,(byte)0x1F,(byte)0xF0,(byte)0xF4,(byte)0xF0,
	        (byte)0xF8,(byte)0x1F,(byte)0xF0,(byte)0xF1,(byte)0x1F,(byte)0xF0,(byte)0x1F,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF1,(byte)0x1F,(byte)0xF0,(byte)0xF0,(byte)0x1F,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF1,
	        (byte)0xF0,(byte)0xF0,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x9D,(byte)0xA1,(byte)0x9D,(byte)0xA1,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,
	        (byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F	        
	};

	
	byte[] bSearch1 = {
			/* TRAN CODE */		(byte)0xE3,(byte)0xE7,(byte)0xC1,(byte)0xF0,(byte)0xF0,(byte)0xF2,(byte)0xF0,(byte)0xF4,
			/* BLANK */			(byte)0x40,
			/* �ܸ� ��ü */		(byte)0xE3,
			/* ���a�� */		(byte)0xF9,(byte)0xF2,(byte)0xF2,(byte)0xF9,
			/* ������ */		(byte)0xF0,(byte)0xF0,(byte)0xF0,
			/* ����ȣ */ 		(byte)0xF8,(byte)0xE3,(byte)0xF4,
			/* TERM CODE */		(byte)0xE3,(byte)0xC8,
			/* Serial No */ 	(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF8,		/* �׽�Ʈ �Ź� ä�� �ʿ� */
			/* ����a�� */    	(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
			/* ������� */		(byte)0xF0,(byte)0xF0,(byte)0xF0,
			/* ��ĺ��ڵ� */		(byte)0xF0,(byte)0xF2,
			/* �Է½ĺ��ڵ� */		(byte)0xF4,(byte)0xF0,(byte)0xF0,(byte)0xF9,
			/* OP No */			(byte)0xF4,(byte)0xF5,(byte)0x40,(byte)0x40,
			/* ��Ȳ�÷��� */		(byte)0x80,(byte)0x80,(byte)0x81,(byte)0x80,
			/* Reserved */ 		(byte)0x40,(byte)0x40,
			/* PF Key */		(byte)0xF0,
			
			/* ??? */
			(byte)0xC3,(byte)0xF0,(byte)0xF0,(byte)0xF2,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,
			(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0x40,(byte)0x00,(byte)0x40,(byte)0x40,(byte)0x40,
			(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
			(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
			(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
			(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,
			(byte)0x00,(byte)0x00,
			
			/* ���¹�ȣ */		
			(byte)0xF9,(byte)0xF2,(byte)0xF2,(byte)0xF9,(byte)0x1F,
			(byte)0xF0,(byte)0xF1,(byte)0xF1,(byte)0xF4,(byte)0xF1,(byte)0xF1,(byte)0xF6, (byte)0xF5,
			
			/* ??? */
			(byte)0x1F,(byte)0x1F,(byte)0x1F
	};
	
	/*��й�ȣ : 1004 */
	byte[] bSearch2 = {
	        /* TRAN CODE */		(byte)0xE3,(byte)0xE7,(byte)0xC1,(byte)0xD4,(byte)0xD3,(byte)0xE3,(byte)0xF0,(byte)0xF4,
	        /* BLANK */			(byte)0x40,
	        /* �ܸ� ��ü */		(byte)0xE3,
	        /* ���a�� */		(byte)0xF9,(byte)0xF2,(byte)0xF2,(byte)0xF9,
	        /* ������ */		(byte)0xF0,(byte)0xF0,(byte)0xF0,
	        /* ����ȣ */ 		(byte)0xF8,(byte)0xE3,(byte)0xF4,
	        /* TERM CODE */		(byte)0xE3,(byte)0xC8,
	        /* Serical No */ 	(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF6,		/* �׽�Ʈ �Ź� ä�� �ʿ� */
	        /* ����a�� */    	(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
	        /* ������� */		(byte)0xF0,(byte)0xF0,(byte)0xF0,
	        /* ��ĺ��ڵ� */		(byte)0xF0,(byte)0xF1,
	        /* �Է½ĺ��ڵ� */		(byte)0xF4,(byte)0xF0,(byte)0xF0,(byte)0xF9,
	        /* OP No */			(byte)0xF4,(byte)0xF5,(byte)0x40,(byte)0x40,
	        /* ��Ȳ�÷��� */		(byte)0x88,(byte)0x80,(byte)0x80,(byte)0x80,
	        /* Reserved */ 		(byte)0x00,(byte)0x01,
	        /* PF Key */		(byte)0x40	        
	};

	byte[] bDeposit1 = {
	        (byte)0xE3,(byte)0xE7,(byte)0xC1,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF1,(byte)0x40,(byte)0xE3,(byte)0xF7,(byte)0xF2,(byte)0xF4,(byte)0xF7,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF7,(byte)0xE3,(byte)0xF2,(byte)0xE3,(byte)0xC8,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF4,(byte)0x40,(byte)0x40,
	        (byte)0x40,(byte)0x40,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF1,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF4,(byte)0xF5,(byte)0x40,(byte)0x40,(byte)0x80,(byte)0x80,(byte)0x81,(byte)0x80,(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0xC3,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF0,
	        (byte)0xF0,(byte)0xF0,(byte)0x40,(byte)0x40,(byte)0xF0,(byte)0x40,(byte)0x00,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,
	        (byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x40,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0x00,(byte)0xF7,(byte)0xF2,(byte)0xF4,(byte)0xF7,(byte)0x1F,(byte)0xF0,(byte)0xF4,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF3,(byte)0xF9,
	        (byte)0xF8,(byte)0x1F,(byte)0xF0,(byte)0x1F,(byte)0xF0,(byte)0xF0,(byte)0x1F,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF1,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0xF0,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,
	        (byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x9C,(byte)0x61,(byte)0x9C,(byte)0x61,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F,(byte)0x1F                    	        
	};
	
	// �ڷ���ŷ Ÿ�� ��ü �ŷ� : ��� �ŷ��� �׽��� �ϱ� '�� ������
	String sTelBank = "TBS680224123672210040120041005172233600000001      TEL05100000       EF2005062861382594102740  1004201002028776398   0000000010000";
    

		try
        {

            System.out.println("callService started....");            
	    
						byte[] pHeaderBuff = makeWSAHeader(sTestCode);

						byte[] pSndBuff = null;
						byte[] pRcvBuff = null;
						byte[] pSerialNo= null;
						byte[] pCvrtSerialNo = null;
						
						pSndBuff = new byte[pHeaderBuff.length + bSearch1.length];	        
						System.arraycopy(pHeaderBuff, 0, pSndBuff, 0, pHeaderBuff.length);
						System.arraycopy(bSearch1, 0, pSndBuff, WCAHeader.WCA_HEADER_LEN, bSearch1.length);
						
						// �� �Ϸ� ��ȣ ��d
						nMassSerialNo++;
						pSerialNo = MyUtil.getLenBuff(nMassSerialNo, 4);
						pCvrtSerialNo = CodeCvrt.cvrtKsc2Ebc(pSerialNo);
						System.arraycopy(pCvrtSerialNo, 0, pSndBuff, WCAHeader.WCA_HEADER_LEN + 22, 4);
						
						nSndLen = pSndBuff.length;
			

							
						// 
            ElinkAdapterFactory factory = ElinkAdapterFactory.newInstance();            
            adapter = factory.getElinkAdapter(Keys.TYPE_SNA);            
            if (adapter == null)
            {
                System.out.println("adapter is null");    
            }
						
            WCAHeader header = new WCAHeader(pHeaderBuff.length, pHeaderBuff);

            Properties prop = new Properties();
            prop.setProperty("TRAN_KEY", header.getKey());
            prop.setProperty("ADAPTER_GRP_NAME", "SNAAdapter_HOST_OUT");
            prop.setProperty("ADAPTER_NAME", "SNAAdapter{HOST}");
            /*
            prop.setProperty("LU_NAME", header.getTSName());
            prop.setProperty("TRAN_MODE", String.valueOf(header.getMode()));
            prop.setProperty("DATA_TYPE", header.getStatus());
            */
            prop.setProperty("LU_NAME", " ");
            prop.setProperty("TRAN_MODE", "N");
            prop.setProperty("DATA_TYPE", "ND");
            
            byte[] ret = (byte[] )adapter.callService("SNAAdapter_HOST_OUT", prop,  bSearch1, new Properties() );
           
        }
        catch(Exception e)
        {
            //logger.error("callService>", e);
            //e.printStackTrace();
             throw new Exception(e);
        }

%>


<%
out.println("aaa");
%>
<html>
    <head>
        <title>
            웹 애플리케이션 페이지
        </title>
    </head>
    <body>
        <p>
            새 웹 애플리케이션 페이지
        </p>
    </body>
</html>


<%!
 public byte[] makeWSAHeader(String sTestCode) {

        byte[] 	pBuff = null;
        int		nIdx = 0;

        try {
            pBuff = new byte[WCAHeader.WCA_HEADER_LEN];
            
		    // Key Data
		    String strUid = new java.rmi.server.UID().toString();
		    //myLog.logMsg(MyLog.DEBUG, "Key = " + strUid);
		    
		    String pKeyStr = MyUtil.rightPadString(strUid, WCAHeader.LEN_TRAN_KEY, " ");            
		    System.arraycopy(pKeyStr.getBytes(), 0, pBuff, 0, WCAHeader.LEN_TRAN_KEY); 
		    nIdx += WCAHeader.LEN_TRAN_KEY;
		    
		    // TS Type
		    //pBuff[nIdx] = 'A'; nIdx++;
		    
		    // TS Name
		    String sLuName = null;

		    if(sTestCode.equals("SA-P-6")) {		// Pooled LU - Response Mode
		        sLuName = "";
		    }
		    else if(sTestCode.equals("SA-P-7")) {	// Pooled LU - Non Response Mode
		        sLuName = "";
		    }		        
		    else if(sTestCode.equals("SA-P-9")) {	// Dedicate LU - Reponse Mode
		        sLuName = "T922984";
		    }
		    else if(sTestCode.equals("SA-P-12")) {	// Dedicate LU - �뷮 �ŷ� (vȸ �ŷ�)
		        sLuName = "T922984";
		    }
		    else if(sTestCode.equals("SA-P-16")) {	// Pooled LU - BID  (�ڷ���ŷ ������)
		        sLuName = "";
		    }
		    else {
		        sLuName = "";
		    }		   
		    
		    // System.arraycopy("            ".getBytes(), 0, pBuff, nIdx, 12); nIdx += 12;
		    // System.arraycopy(  "TRE1002     ".getBytes(), 0, pBuff, nIdx, 12); nIdx += 12;
		    System.arraycopy(sLuName.getBytes(), 0, pBuff, nIdx, sLuName.length()); nIdx += sLuName.length();
		    for(int i = 0; i < (8 - sLuName.length()); i++) {
		        pBuff[nIdx] = (byte)0x00;
		        nIdx++;
		    }
		    
		    if(sTestCode.equals("SA-P-6")) {		// Pooled LU - Response Mode    
			    // Mode
			    pBuff[nIdx] = (byte)(WCAHeader.TRAN_MODE_RESPONSE).charAt(0); nIdx++;
		    }
		    else if(sTestCode.equals("SA-P-7")) {	// Pooled LU - Non Response Mode
			    // Mode
			    pBuff[nIdx] = (byte)(WCAHeader.TRAN_MODE_NONRESPONSE).charAt(0); nIdx++;
		    }		        
		    else if(sTestCode.equals("SA-P-9")) {	// Dedicate LU - Reponse Mode
			    // Mode
			    pBuff[nIdx] = (byte)(WCAHeader.TRAN_MODE_RESPONSE).charAt(0); nIdx++;
		    }   
		    else if(sTestCode.equals("SA-P-16")) {	// Dedicate LU - BID (�ڷ���ŷ ������)
		        pBuff[nIdx] = (byte)(WCAHeader.TRAN_MODE_NONRESPONSE).charAt(0); nIdx++;
		    }
		    else {
			    // Mode
			    pBuff[nIdx] = (byte)(WCAHeader.TRAN_MODE_RESPONSE).charAt(0); nIdx++;
		    }		    
		    
		    // Status 
		    System.arraycopy("ND".getBytes(), 0, pBuff, nIdx, 2); nIdx += 2;
		    
		    return pBuff;
        }
        catch(Exception e) {
            System.out.println("makeSoftLinkHeader> Error :" + e.toString());
            return null;
        }
    }     
%>