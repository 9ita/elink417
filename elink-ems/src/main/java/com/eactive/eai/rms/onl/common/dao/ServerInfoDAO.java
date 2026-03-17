package com.eactive.eai.rms.onl.common.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 1. 기능 : 서버 정보를 가져 온다.
 * 2. 처리 개요 :
 *     -
 * 3. 주의사항 :
 * </pre>
 * @author  : 박기섭
 * @version : $Revision: 1.6.6.1 $
 * @since : rts 1.0
 */
public interface ServerInfoDAO {

	public List<Map<String, String>> getEaiServerIpList(HashMap param);

	public List<Map<String, String>> getHostServerIpList(HashMap param);

	public List<Map<String, String>> getBapServerIpList(HashMap paramMap) ;
	
	public List<Map<String, String>> getBatServerIpList(HashMap paramMap) ;
	
	

}
