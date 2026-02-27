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
			
			byte[] pHeaderBuff = makeWSAHeader("");
                
                
			 WCAHeader header = new WCAHeader(pHeaderBuff.length, pHeaderBuff);
			 System.out.println(header.toString());

                
			String sKey = header.getKey();
			
//			String sTSName = header.getTSName();
			String sMode = String.valueOf(header.getMode());
//			String sStatus = header.getStatus();

			System.out.println(header.toString());			

			WCAHeader header2 = new WCAHeader();

            header.setKey(sKey);
//            header.setTSName(sTSName);
            header.setMode(sMode);
//            header.setStatus(sStatus);

			System.out.println("2222\n" + header.toString());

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
            //e.printStackTrace();
            return null;
        }
    }    
    
%>
