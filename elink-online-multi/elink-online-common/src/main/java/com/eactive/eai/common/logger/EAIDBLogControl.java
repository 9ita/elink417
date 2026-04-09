package com.eactive.eai.common.logger;

import com.eactive.eai.common.logger.async.HttpAdapterExtraLogH2Factory;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;

/**
 * 1. 기능 : DB 장애 상태 관리 
 * 2. 처리 개요 :  
 * 3. 주의사항
 */
public class EAIDBLogControl {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    
    private static boolean isEnable = true;
    
    private EAIDBLogControl() {
    	
    }
    
	public static synchronized boolean isEnable() {
		return isEnable;
	}

	public static synchronized void setEnable(boolean enable) {
		if (isEnable == enable) return ;
		isEnable = enable;
		if (!enable){
			//thread 기동
			Runnable runnable = new Runnable() {
				public void run() {
					while(true) {
						try {
							//db check
							EAICheckerDAO dao = ApplicationContextProvider.getContext().getBean(EAICheckerDAO.class);
				            
				            boolean result  = dao.getCheck();
				            if (result){
				            	setEnable(result);
								HttpAdapterExtraLogFileLogger log = ApplicationContextProvider.getContext().getBean(HttpAdapterExtraLogFileLogger.class);
								if ("h2".equalsIgnoreCase(log.getFileLogPolicy())) {
									HttpAdapterExtraLogH2Factory.getInstance().closeSessionFactory();
								}
				            	break;
				            }
						} catch(Throwable t) {
							logger.warn("db check loop error setEnable");
						}
						try {
							Thread.sleep(1000L);
						} catch(InterruptedException e) {
							logger.warn("sleep", e);
						}
					}
				}
			};
			Thread t = new Thread(runnable);
			t.setName("DBChecker-Launcher");
			t.start();				
		}
	}
	

	
}
