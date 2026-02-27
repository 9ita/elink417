<%
/*******************************************************************************
 * Project      : 국민은행 연합전자복권 서비스 구축
 * FileName     : writechoiceno.jsp
 * Author       : short11
 * Organization : uclick
 * Version      : 1.0
 * Comment      : 럭키넘버스 발권서버 HTTP 통신 모듈
 * Date Created : 2008.05.09
 * -----------------------------------------------------------------------------
 * Revison History
 * who            when             what
*******************************************************************************/
%><%@ page contentType="text/html; charset=utf-8" %><%-- <%@
page import="com.sf.xc3.XCUtil"%><%@ 
page import="com.sf.xc3.XC_v3" %> --%><%@ 
page import="com.eactive.eai.common.util.Logger" %><%@ 
page import="com.eactive.eai.adapter.RequestDispatcher" %><%@ 
page import="java.util.Properties" %><%@ 
page import="com.eactive.eai.common.property.PropManager" %><%@ 
page import="com.eactive.eai.common.server.EAIServerManager" %><%@ 
page import="com.eactive.eai.adapter.AdapterManager" %><%@ 
page import="com.eactive.eai.adapter.AdapterGroupVO" %><%@ 
page import="com.eactive.eai.adapter.AdapterVO" %><%@ 
page import="java.util.Properties" %><%@ 
page import="java.io.BufferedReader" %><%@ 
page import="java.io.FileReader" %><%@ 
page import="java.io.File" %><%@ 
page import="java.io.FileInputStream" %><%@ 
page import="java.io.BufferedInputStream" %><%@ 
page import="java.io.FileNotFoundException" %><%@ 
page import="java.io.IOException" %><%!
static final String XECURE_CONFIG_PATH      = "xecure.config.path"; 
static final String XECURE_TYPE             = "xecure.type"; 
static final String PARAMETER_MESSAGE       = "W01"; //URL 파리미터 이름


static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);  //Adapter Logger
%><%!
	private Properties loadXecureConfigFile(String filename) throws Exception {
		Properties prop = new Properties();
		BufferedReader br = new BufferedReader(new FileReader(filename));
		StringBuffer sb = new StringBuffer();
		String line = null;		
		while ((line = br.readLine()) != null) {
			if (line.matches("(Server|Client|Local) (Certificate File|Secret Key File|Password)[\\s]+=.+")) {
				String[] columns = line.split("=",2);
				prop.put(columns[0].trim(), columns[1].trim());
			}
		}		
		br.close();		
		return prop;
	}
	private byte[] readFile(String filename) throws FileNotFoundException, IOException	{
		File file = new File(filename);
		int fsize = (int)file.length();
		byte[] buffer = new byte[fsize];
		
		BufferedInputStream bis = null;
		FileInputStream fis = null;
		try {
			fis = new FileInputStream(filename);
			bis = new BufferedInputStream(fis);
			bis.read(buffer);
		}
		catch(Exception ex) {
			;
		}
		finally {
			try { if ( bis != null ) bis.close(); }
			catch(Exception e) {
				;
			}
			try { if ( fis != null ) fis.close(); }
			catch(Exception e) {
				;
			}
		}
		
		return buffer;
	}
%><%
  byte[] xc_local_cert       = null;
  byte[] xc_local_key        = null;
  String xc_local_password   = "";

  String xc_conf_path        = "";
  String xc_type             = "";

  String adapterGroupName    = null;
  String adapterName         = null;


	if (logger.isDebug()){
    	//logger.debug("writechoiceno.jsp] request.session ="+hs.getId());
		logger.debug("writechoiceno.jsp] sessionid ="+request.getRequestedSessionId());
	}

	String serverName = EAIServerManager.getInstance().getLocalServerName();
	String instid = "";
	if (serverName.matches("[A-Z]{3}_[A-Z]{4}[0-9]{4}")) {
		//instid = serverName.substring(8);
		instid = "i" + serverName.substring(9,10) + serverName.substring(11,12);
	}else if (serverName.matches("[A-Z]{6}_i[0-9]{2}")) {
		instid = "i" + serverName.substring(serverName.length()-2, serverName.length());
	}else if (serverName.matches("AdminServer")){
		instid = "0101";
	}
	
	if(adapterName == null)        adapterName = "_LOT_IN_HXC_SyS{LUCKY_KOLSCO_"+instid+"}"; 
	if(adapterGroupName == null)   adapterGroupName = "_LOT_IN_HXC_SyS{LUCKY_KOLSCO}"; 

	//setting
    AdapterManager adapterManager = AdapterManager.getInstance();
    AdapterGroupVO adptGrpVO = adapterManager.getAdapterGroupVO(adapterGroupName);  
    
    if (adptGrpVO == null){
    	return;
    }	
	
    String propGroupName = adptGrpVO.getAdapterVO(adapterName).getPropGroupName();
    
    PropManager propManager = PropManager.getInstance();
    xc_conf_path   = propManager.getProperty(propGroupName,XECURE_CONFIG_PATH);
	  if (xc_conf_path == null) {
			throw new Exception("'xecure.config.path' property does not exist in xecure config file - " + adapterName);
		}
		if (logger.isDebug()){
			logger.debug("writechoiceno.jsp] "+adapterName + " | 'xecure.config.path' - " + xc_conf_path);
		}    
    xc_type        = propManager.getProperty(propGroupName,XECURE_TYPE);
//	  if (xc_type == null) {
//			throw new Exception("'xecure.type' property does not exist in xecure config file - " + this.adapterName);
//		}
		if (logger.isDebug()){
			logger.debug("writechoiceno.jsp] "+adapterName + " | 'xecure.type' - " + xc_type);
		} 

    
    //conf file에서 local 값을 읽는다.
    
	  try {
			File file = new File(xc_conf_path);
			String certPath = file.getParentFile().getParentFile().getPath() + File.separator + "cert";

		  Properties prop = loadXecureConfigFile(xc_conf_path);
			/**
			 * local cert
			 */
		  String certFile = prop.getProperty("Local Certificate File");
		  if (certFile == null) {
				throw new Exception("'Local Certificate File' property does not exist in xecure config file - " + xc_conf_path);
			}
			xc_local_cert = readFile(certPath + File.separator + certFile);
			if (logger.isDebug()){
					logger.debug("writechoiceno.jsp] "+adapterName + " | load local cert file - " + certPath + File.separator + certFile);
			}
			if (xc_local_cert == null)
			  throw new Exception("'Local Certificate File' data does not exist - " + certPath + File.separator + certFile);
			
			/**
			 * local key
			 */
		  String keyFile = prop.getProperty("Local Secret Key File");
		  if (keyFile == null) {
				throw new Exception("'Local Secret Key File' property does not exist in xecure config file - " + xc_conf_path);
			}
			xc_local_key = readFile(certPath + File.separator + keyFile);
			if (logger.isDebug()){
					logger.debug("writechoiceno.jsp] "+adapterName + " | load local key file - " + certPath + File.separator + keyFile);
			}			
			if (xc_local_key == null)
			  throw new Exception("'Local Secret Key File' data does not exist - " + certPath + File.separator + keyFile);

			/**
			 * password
			 */
		  xc_local_password = prop.getProperty("Local Password");
		  if (xc_local_password == null) {
				throw new Exception("'Local Password' property does not exist in xecure config file - " + xc_conf_path);
			}
			if (logger.isDebug()){
					logger.debug("writechoiceno.jsp] "+adapterName + " | read password - *****");
			}			

    } catch (Exception e) {
    	throw e;
    }		    

		/* XC_v3 xc3_s =  null;
		HttpSession hs = request.getSession();
		xc3_s = (XC_v3)hs.getAttribute("XC");
		if (xc3_s !=null){
			xc3_s.msgShort();
			int ret = xc3_s.init(xc_local_password, xc_conf_path, 2);
			if ( ret < 0 ){
				throw new Exception("XecureConnect 초기화 실패 [errcode=" + ret + "]");
			}  
			
	
		}
		XCUtil UTIL = new XCUtil(); */    
    
    String recvData = request.getParameter(PARAMETER_MESSAGE);

		if (logger.isDebug()){
			logger.debug("writechoiceno.jsp] W01 = "+ recvData);
		}
    
    
    
    if ( recvData == null || recvData.length() < 10 ) 
    {
      logger.error("writechoiceno.jsp] 비정상 수신 데이타 : " + recvData);
      out.flush();
      return;
    }

    String opCode = recvData.substring(0, 3); //전문코드
    String reqTelegram = recvData.substring(4);
    String resTelegram = "";
    if (logger.isInfo()){
    	logger.info("writechoiceno.jsp] opCode : "+opCode + "=[" + reqTelegram + "]");
    }
    if ("W01".equals(opCode)) // 암호화된 구매데이터는 복호화 처리한다.
    {
        try {
            //reqTelegram = UTIL.bintoText(UTIL.hextoBin(reqTelegram));
            if (logger.isInfo()){
            	logger.info("writechoiceno.jsp] reqTelegram : =[" + reqTelegram + "]");
            }
            //reqTelegram = xc3_s.decode(reqTelegram, false);
        } catch (Exception e) {
            logger.error("writechoiceno.jsp] recvData : ["+recvData+"] xc3_s.decode 에러 :" + e.getMessage(), e);
            out.print(opCode + "|5");
            return;
        }
    } 
    else if (!("W02".equals(opCode) || "W03".equals(opCode) || "W04".equals(opCode) || "W05".equals(opCode)
    		|| "W06".equals(opCode) || "W07".equals(opCode) )) 
    {
      logger.error("writechoiceno.jsp] 비정상적인 전문코드 수신 : "+recvData);
      out.print(opCode + "|2");
      return;
    }
    
    reqTelegram = opCode + "|" + reqTelegram; //전문코드와 결합
    
    try 
    {
        if (logger.isInfo()){
        	logger.info("writechoiceno.jsp] 요청전문 : " + reqTelegram);
        }
        Properties prop = new Properties();
				Object obj = RequestDispatcher.getRequestDispatcher(adapterGroupName).handle(adapterName,reqTelegram.getBytes(),prop);
				if(obj == null) 
					throw new Exception("resTelegram is null");
				if(obj instanceof byte[]) {
				    resTelegram = new String((byte[])obj);   
				} else if(obj instanceof String) {
				    resTelegram = ((String)obj);
				} else {
				    throw new Exception("RECEAIAHA001");
				}
        if (logger.isInfo()){
        	logger.info("writechoiceno.jsp] 응답전문 : " + resTelegram);
        }
    } 
    catch (Exception e) 
    {
    	logger.error("writechoiceno.jsp] 통신장애 발생 :" + e.getMessage(), e);
        out.print(opCode + "|2");
        return;
    }
    
    if ("W01".equals(opCode)) //구매데이터 처리결과는 암호화한다.
    {
        try 
        {
            String tempPrefix = resTelegram.substring(0, 6);
            if (logger.isDebug()){
            	logger.debug("writechoiceno.jsp] resTelegram.substring(4, 5) : "+resTelegram.substring(4, 5));
            }
            if ("1".equals(resTelegram.substring(4, 5))) {
               // resTelegram = xc3_s.encode(resTelegram.substring(6));
               //resTelegram = UTIL.bintoHex(UTIL.texttoBin(resTelegram));
                resTelegram = tempPrefix + resTelegram;//전문코드는 암호화하지 않음
            }
            if (logger.isInfo()){
            	logger.info("writechoiceno.jsp] 응답전문 : " + resTelegram);
            }            
        } 
        catch (Exception e) 
        {
            logger.error("writechoiceno.jsp] resTelegram : ["+resTelegram+"] xc3_s.encode 에러 :" + e.getMessage(), e);
            out.print(opCode + "|2");
            return;
        }
    }

    out.print(resTelegram);
%>