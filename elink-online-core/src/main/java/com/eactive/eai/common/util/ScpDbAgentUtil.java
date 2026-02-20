package com.eactive.eai.common.util;

import java.util.Properties;

//import com.penta.scpdb.ScpDbAgent;

/** 
* 1. 기능 : 암호화 모듈  Utility 제공
* 2. 처리 개요 : 
*     - 보안관련 메소드 구현
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see :
* @since : 
*  :
*/
/**
 * @author Administrator
 *
 */

/**
 * @author Administrator
 *
 */
public final class ScpDbAgentUtil {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
	public static String EXT_MODULE = "EXT_MODULE";
    /**
     * Private 생성자
     * Instance를 생성하지 못함
     */
	private ScpDbAgentUtil()
    {
    	
    }
	
	/**
	 * ScpEncB64 암호화
	 * 
	 * @param sInvalid
	 * @return
	 */
	public static String ScpEncB64(Properties p, String data, String encode) {
		String path = p.getProperty("SCP_PATH", "/fsscp/pav/eai/agent0001/scpdb_agent_unix.ini");
		String key  = p.getProperty("SCP_KEY" , "SEC");
		try {
//			return new ScpDbAgent().ScpEncB64(path, key, data, encode);
		} catch (Exception e) {
			logger.error("ScpDbAgentUtil] scpdb_agent encryption Error - " + e.getMessage());
		}
		return data;
	} 
	public static String ScpDecB64(Properties p, String data, String encode) {
		String path = p.getProperty("SCP_PATH", "/fsscp/pav/eai/agent0001/scpdb_agent_unix.ini");
		String key  = p.getProperty("SCP_KEY" , "SEC");
		try {
//			return new ScpDbAgent().ScpDecB64(path, key, data, encode);
		} catch (Exception e) {
			logger.error("ScpDbAgentUtil] scpdb_agent decryption Error - " + e.getMessage());
		}
		return data;
	} 
	
//	public static void test() throws Exception{
//		
//		Properties p = new Properties();
//		p.put("SCP_PATH", "C:\\BASCP\\scpdb_agent.ini");
//		p.put("SCP_KEY" , "SEC");
//		String  r =ScpDbAgentUtil.ScpEncB64(p,"abc1111111111111","EUC-KR");
//		System.out.println(r);
//	}

//	public static void main(String[] args) throws Exception{
//	test();
//}

}