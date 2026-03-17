package com.eactive.eai.rms.onl.dashboard.dao;

import java.util.Vector;

/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : 윤영주
 * @version : $Revision: 1.3 $
 * @since : rts 1.0
 */
public interface DashboardDAO {
	public Vector<String[]> getErrorInfo(String owner, String tableName, String logTime, String beforeTime);
}
