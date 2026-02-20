package com.eactive.eai.transformer.function; 

import java.util.HashMap;

import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.lifecycle.Lifecycle;
import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.lifecycle.LifecycleListener;
import com.eactive.eai.common.lifecycle.LifecycleSupport;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.util.Logger;
import com.penta.scpdb.ScpDbAgent;
import com.penta.scpdb.ScpDbAgentException;

/** 
* 1. 기능 : 어댑터 정보를 DB로 부터 로딩해 메모리에 관리하는 Manager 클래스
* 2. 처리 개요 : 어댑터 정보에 저장된 정보를 메모리에 로딩 관리한다.
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see : Lifecycle
* @since   : 
*  : 
*/
public class DamoManager  implements Lifecycle
{ 
    /**
     * Default Logger
     */
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    
    /**
     * AdapterManager Single Instance
     */
    private static DamoManager instance = new DamoManager();
    
    /**
     * LifeccyleSupport object
     */
    private LifecycleSupport lifecycle = new LifecycleSupport(this);
	
    /**
     * 기동 여부
     */
    private boolean started;
    
    /**
     * 토큰 정보를 저장하는 collection
     */
    private ScpDbAgent scpDbAgent;
    
    /**
     * Thread를 관리하는 collection
     */
    private HashMap<String, Thread> threads;
    
    public static final String PROP_GROUP    = "Damo";
    public static final String PROP_KEY1     = "config.path";
    
    /** 
     * 1. 기능 :  Default Constructor
     * 2. 처리 개요 : 
     * 3. 주의사항 
     *
     **/
    private DamoManager() {
	    threads = new HashMap<String, Thread>();
    }
     
    /** 
     * 1. 기능 :  AccessTokenManager Singleton Object를 반환하는 getter method
     * 2. 처리 개요 : AccessTokenManager Singleton Object를 반환한다.
     * 3. 주의사항 
     *
     * @return   AccessTokenManager Singleton object
     **/
    public static DamoManager getInstance() {
        return instance;   
    }
    
    /** 
     * 1. 기능 :  AccessTokenManager의 초기화 여부를 반환하는 getter 메서드
     * 2. 처리 개요 : AccessTokenManager의 초기화 여부를 반환한다.
     * 3. 주의사항 
     *
     * @return   초기화 여부
     **/
    public boolean isStarted() {
        return this.started;   
    }
    
    /** 
     * 1. 기능 :  Lifecycle의 start 메서드로 AccessTokenManager를 초기화하는 메서드
     * 2. 처리 개요 : PropertyDAO를 이용해 추출 Rule 정보 모두를 가져와 초기화한다.
     * 3. 주의사항 
     *
     * @exception    LifecycleException  이미 시작되었거나(RECEAICBM201), AdapterDAO를 통해 Rule 정보를 가져오다 DAOExcepiton이 발생될 경우(RECEAICBM202)
     * 
     **/
    public void start() throws LifecycleException {
        if (started)
            throw new LifecycleException("RECEAICBM201");

        // Notify our interested LifecycleListeners
        lifecycle.fireLifecycleEvent(STARTING_EVENT, this);
          
        try {
        	this.scpDbAgent = null;
        	
        	init();
        } catch(Exception e) {
            throw new LifecycleException(ExceptionUtil.getErrorCode(e, "RECEAICBM201"));
        }	
          
             
        started = true;
        if (logger.isWarn()) {
        	logger.warn("AccessTokenManager] It is started.");
        }
        
        // Notify our interested LifecycleListeners
        lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
    }    
     
    private void init() throws Exception {
    	try{
    		if(!initScpDbAgent())
    			logger.error("Damo Error!!!!");
    	} catch (ScpDbAgentException e1) {
    		logger.error(e1.toString());
    		e1.printStackTrace();
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally {
    		try {
    			Thread.sleep(2000);
    		} catch(Exception e2) {}
    	}
    }
    
    public boolean initScpDbAgent() throws Exception {
    	
    	if (System.getProperty("os.name").toLowerCase().indexOf("win") >= 0) return false;
    	
    	try{
    		PropManager manager = PropManager.getInstance();
            String iniFilePath = manager.getProperty(PROP_GROUP,PROP_KEY1);
            
            this.scpDbAgent = new ScpDbAgent();
    		int ret = scpDbAgent.AgentInit(iniFilePath);
    		
    		logger.debug("AgentInit ret : " + ret);
    	
    		// 정상이면 리턴하도록 수정
    		// 기존에는 정상인 경우에도 2초 대기 후 다시 초가화했음
    		// Damo 버전 업 후 초기화 후 다시 초기화하면 이미 초기화 되었음으로 변경 됨
    		if (ret == 0) {
    			return true;
    		}
   	
   			this.scpDbAgent = null;
			Thread.sleep(2000);
    		
    		ret = scpDbAgent.AgentReInit(iniFilePath);
    		
    		logger.debug("AgentInit ret : " + ret);
    		
    		if(ret != 0) {
    			Thread.sleep(2000);
    			this.scpDbAgent = null;
    		}
    		if(this.scpDbAgent == null) return false;
    	} catch (ScpDbAgentException e1) {
    		logger.error(e1.toString());
    		e1.printStackTrace();
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally {
    		try {
    			Thread.sleep(2000);
    		} catch(Exception e2) {}
    	}
		
		return true;

    }
    
    /** 
    * 1. 기능 :  Lifecycle의 stop 메서드로 AccessTokenManager를 종료하는 메서드
    * 2. 처리 개요 : 멤버에 캐싱한 어댑터 정보를 clear한다.
    * 3. 주의사항 
    *
    * @exception    LifecycleException  이미 종료된 경우 발생(RECEAICBM203)
    **/
    @SuppressWarnings("deprecation")
	public void stop() throws LifecycleException {
        // Validate and update our current component state
        if (!started)
            throw new LifecycleException("RECEAICBM203");
		
        // Notify our interested LifecycleListeners
        lifecycle.fireLifecycleEvent(STOPING_EVENT, this);
        
        this.scpDbAgent = null;
        
        started = false;
        if (logger.isWarn()) {
			logger.warn("DamoManager] It is stoped.");
		}
        // Notify our interested LifecycleListeners
        lifecycle.fireLifecycleEvent(STOPPED_EVENT, this);
    }
    
    /** 
    * 1. 기능 :  LifecycleListener를 등록하는 메서드
    * 2. 처리 개요 : LifecycleListener를 등록한다.
    * 3. 주의사항 
    *
    * @param    listener    LifecycleEvent를 수신한 LifecycleListener
    **/
    public void addLifecycleListener(LifecycleListener listener)
    {
        lifecycle.addLifecycleListener(listener);
    }

    /** 
    * 1. 기능 :  등록된 LifecycleListener 리스트를 반환하는 메서드
    * 2. 처리 개요 : 등록된 LifecycleListener 리스트를 반환하다.
    * 3. 주의사항 
    *
    * @return   등록된 LifecycleListener 리스트
    **/
    public LifecycleListener[] findLifecycleListeners()
    {
        return lifecycle.findLifecycleListeners();
    }

    /** 
    * 1. 기능 :  등록된 LifecycleListener를 삭제하는 메서드
    * 2. 처리 개요 : 파라미터의 LifecycleListener를 삭제한다.
    * 3. 주의사항 
    *
    * @param    listener    삭제할 LifecycleListener
    **/
    public void removeLifecycleListener(LifecycleListener listener)
    {
        lifecycle.removeLifecycleListener(listener);
    }
    
    public ScpDbAgent getScpDbAgent() throws Exception {
    	
    	if(this.scpDbAgent == null) {
    		if(initScpDbAgent()) {
    			return this.scpDbAgent;
    		}
    	}
    	
    	return this.scpDbAgent;
    }
} 
