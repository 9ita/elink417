package com.eactive.eai.common.dao;

/** 
* 1. 기능 : DAO에서 사용하는 JDBC DataSource에 대한 JNDI 이름을 정의한 상수 클래스
* 2. 처리 개요 : DAO에서 사용하는 JDBC DataSource에 대한 JNDI 이름을 정의한다.
* *     - 
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see : 관련 기능을 참조
* @since   : 
*  : 
*/
public class Keys 
{ 
	public static boolean isDB2Include = false;
	static {
		// DB2관련 모듈 유무 판단.
		try {
			Class clazz = Class.forName("com.ibm.db2.jcc.DB2Diagnosable");
			isDB2Include = true;
		} catch (Throwable e) {
		}
	}
	/**
	 * TABLE 의 OWNER명
	 */
	public static final String TABLE_OWNER_KEY = "eai.tableowner";
	public static final String JDBC_NAME_KEY   = "eai.jdbc.Name";
	public static final String JDBC_NAME_DEFAULT   = "jdbc/ElinkDefaultDataSource";
	
	public static final String OWNER = System.getProperty(TABLE_OWNER_KEY);

	public static final String TABLE_OWNER = OWNER+".";
	
	/**
     * EAI 프레임웍에서 사용하는 기본 DataSource에 대한 JNDI 이름
     */
    public static final String EAI_DATASOURCE = System.getProperty(JDBC_NAME_KEY,JDBC_NAME_DEFAULT);    
} 
