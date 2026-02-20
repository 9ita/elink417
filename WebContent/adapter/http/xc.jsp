<%
/*******************************************************************************
 * Project      : 국민은행 연합전자복권 서비스 구축
 * FileName     : xc.jsp
 * Author       : short11
 * Organization : uclick
 * Version      : 1.0
 * Comment      : 럭키넘버스 제큐어커넥트 세션 공유 모듈
 * Date Created : 2008.05.09
 * -----------------------------------------------------------------------------
 * Revison History
 * who            when             what
*******************************************************************************/
%><%@ page contentType="text/html; charset=utf-8" %><%-- <%@
page import="com.sf.xc3.XCUtil"%><%@ 
page import="com.sf.xc3.XC_v3" %> --%><%@ 
page import="com.eactive.eai.common.util.Logger" %><%@ 
page import="com.eactive.eai.common.util.DatetimeUtil" %><%@ 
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
page import="java.io.IOException" %><%@ 
page import="com.eactive.eai.common.property.PropManager" %><%@ 
page import="com.eactive.eai.common.property.PropGroupVO" %><%@ 
page import="com.eactive.eai.common.property.PropGroupVO" %><%!

static final String XECURE_CONFIG_PATH      = "xecure.config.path"; 
static final String XECURE_TYPE             = "xecure.type"; 
static final String PARAMETER_MESSAGE       = "XCINIT"; //URL 파리미터 이름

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

  Properties prop = null;
  
	/* XC_v3 xc3_s =  null;
	
	XCUtil UTIL = new XCUtil(); */

	if (logger.isDebug()){
		logger.debug("xc.jsp] bean");
		logger.debug("xc.jsp] sessionid ="+request.getRequestedSessionId());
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
	if (logger.isDebug()){
		logger.debug("xc.jsp] instid = "+ instid);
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
			logger.debug("xc.jsp] "+adapterName + " | 'xecure.config.path' - " + xc_conf_path);
		}    
    xc_type        = propManager.getProperty(propGroupName,XECURE_TYPE);
//	  if (xc_type == null) {
//			throw new Exception("'xecure.type' property does not exist in xecure config file - " + this.adapterName);
//		}
		if (logger.isDebug()){
			logger.debug("xc.jsp] "+adapterName + " | 'xecure.type' - " + xc_type);
		}    
    
    //conf file에서 local 값을 읽는다.
    
	  try {
			File file = new File(xc_conf_path);
			String certPath = file.getParentFile().getParentFile().getPath() + File.separator + "cert";

		  prop = loadXecureConfigFile(xc_conf_path);
			/**
			 * local cert
			 */
		  String certFile = prop.getProperty("Local Certificate File");
		  if (certFile == null) {
				throw new Exception("'Local Certificate File' property does not exist in xecure config file - " + xc_conf_path);
			}
			xc_local_cert = readFile(certPath + File.separator + certFile);
			if (logger.isDebug()){
					logger.debug("xc.jsp] "+adapterName + " | load local cert file - " + certPath + File.separator + certFile);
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
					logger.debug("xc.jsp] "+adapterName + " | load local key file - " + certPath + File.separator + keyFile);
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
					logger.debug("xc.jsp] "+adapterName + " | read password - *****");
			}			

    } catch (Exception e) {
    	throw e;
    }		

	if (logger.isDebug()){
		logger.debug("xc.jsp] key init start time = "+ DatetimeUtil.getTimeStampString());
	}

	String recvData = request.getParameter(PARAMETER_MESSAGE);
	//String token = UTIL.bintoText(UTIL.hextoBin(recvData));
	String b64 = null;
	String hex = null;
	if (logger.isDebug()){
	
		logger.debug("xc.jsp] XCINIT = "+ recvData);
		//logger.debug("xc.jsp] TOKEN  = "+ token);
	}
	
	try {
		// XecureConnect 초기화
	/* 	xc3_s = new XC_v3(xc_local_cert,xc_local_key,xc_local_password);
		HttpSession hs = request.getSession();
		hs.setAttribute("XC", (XC_v3)xc3_s);

		
		xc3_s.msgShort();
		int ret = xc3_s.init(xc_local_password, xc_conf_path, 2);

		if ( ret < 0 ){
			throw new Exception("XecureConnect 초기화 실패 [errcode=" + ret + "]");
		}  
	
		// 클라이언트에서 전송한 KeyInit Token을 keyFinal()함수에 넣어
		// 키를 유도한다.
		b64 = xc3_s.keyFinal(token, 2);
		if ( b64.length() > 10 ) {
			hex = UTIL.bintoHex(UTIL.texttoBin(b64));
			out.print("XCKEYFINAL" + hex);
			if (logger.isInfo()){
				logger.info("xc.jsp] XCKEYFINAL" + hex);
			}
		} else {
			out.print("XCKEYFINAL2++");
			logger.error("xc.jsp] Fail to keyfinal, b64.length <= 10");
		} */
	} catch (Exception e) {
		/* xc3_s.error(null);
		out.print("XCKEYFINAL2");
		logger.error("xc.jsp] recvData : ["+recvData+"]  Fail to keyfinal, " + e.getMessage(), e); */
	}
	if (true) return;  
%>