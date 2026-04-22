package com.eactive.eai.common.logger;


import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.inbound.processor.GatewayLogVO;
import org.apache.commons.lang3.StringUtils;


/** 
 * 1. 기능 : EAI에서 처리되는 모든 On-Line 거래를 데이터베이스에 로깅하기 위한 운영관리 Logger Sender
 * 2. 처리 개요 : 
 *     - Processor에서 받은 거래로그 정보를 저장
 * 3. 주의사항 
 *
 * @author  : 
 * @version : v 3.0.0
 * @see : 
 * @since   :JDK v1.5.0
 */
public class GwDBLogTransactionLogger implements GwTransactionLogger {
	// 거래 로그 Count     
    private int logCount;
    
    // 에러 로그 Count
    private int errCount;
    
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    /** 
    * 1. 기능 :  EAI 거래 로그 Count를 반환
    * 2. 처리 개요 : 
    *     - EAI 거래 로그 Count를 반환한다.
    * 3. 주의사항 
    *
    * @return   int 거래 로그 Count
    **/
    public int logCount() {
        return logCount;   
    }
    
    /** 
    * 1. 기능 :  EAI 에러 로그 Count를 반환
    * 2. 처리 개요 : 
    *     - EAI 거래 에러 Count를 반환한다.
    * 3. 주의사항 
    *
    * @return   int 에러 로그 Count
    **/
    public int errCount() {
        return errCount;   
    }
    
    /** 
    * 1. 기능 :  거래 로그 및 에러 로그 초기화
    * 2. 처리 개요 : 
    *     - 거래 및 에러 로그를 초기화 한다.
    * 3. 주의사항 
    *
    **/
    public void resetCount() {
        logCount = 0;
        errCount = 0;
    }
    
    public void log(GatewayLogVO vo, long msgYms, Object data) throws EAILogException {
        ++logCount;
        String guidLogPrefix = "GwDBLogTransactionLogger] UUID[" + vo.getUuid() + "] adapterName[" + vo.getAdapterGroupName() + "] sendRecv["+vo.getIo()+"]" ;
        
        try {
			// Direct DB Logging
			String logType = "DB";
			String setLogType = PropManager.getInstance().getProperty("LOG_TYPE");
			if(setLogType != null) {
				logType = setLogType;
			}
			if("DB".equals(logType)) {
				insertLog(vo, msgYms, data);
			}
			else {
				GwEAIFileLogger.getInstance().setLog(vo, msgYms, data);
			}

        } catch(Exception e) {
        	if (logger.isError()) logger.error(guidLogPrefix + " gw log Send ERROR " + e.getMessage(),e);
            errCount++;
        }
    }
    
    public static void insertLog(GatewayLogVO vo, long msgYms, Object data) throws EAILogException {
    	String guidLogPrefix = "GwDBLogTransactionLogger] UUID["+vo.getUuid()+"] adapterName[" + vo.getAdapterGroupName() + "] sendRecv["+vo.getIo()+"]" ;
    	try {
    		if (EAIDBLogControl.isEnable()){
	            try {
	            	GwEAILogDAO dao = ApplicationContextProvider.getContext().getBean(GwEAILogDAO.class);

	   	            dao.addLog(vo,msgYms, data);
	    		}catch(Exception e){
		            if (logger.isError()) logger.error(guidLogPrefix +" insertLog DB ERROR. - " + e.getMessage(),e);
		            // DB Connection Error일 경우에만 설정하도록 수정
					String message = e.getMessage();
					//오류 메시지 추가 - Could not open JPA EntityManager for transaction; nested exception is org.hibernate.exception.JDBCConnectionException: Unable to acquire JDBC Connection
					if( "ConnectionError".equals(message)
					 || StringUtils.contains(message, "JDBCConnectionException")) {
						EAIDBLogControl.setEnable(false);
					}
					//file log
					GwEAIFileLogger.getInstance().setLog(vo, msgYms, data);
					throw e;
				} 
    		}
    		else{
    			//file log
				GwEAIFileLogger.getInstance().setLog(vo, msgYms, data);
    		}
            
        } catch(Exception e) {
            if (logger.isError()) logger.error(guidLogPrefix + " insertLog ERROR. - " + e.getMessage(), e);
            throw new EAILogException("insertLog ERROR."+ e.getMessage());
        }
    }
}
