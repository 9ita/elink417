//package com.eactive.eai.custom.lms; 
//
//import com.eactive.eai.common.lifecycle.Lifecycle;
//import com.eactive.eai.common.lifecycle.LifecycleException;
//import com.eactive.eai.common.lifecycle.LifecycleListener;
//import com.eactive.eai.common.lifecycle.LifecycleSupport;
//import com.eactive.eai.common.property.PropManager;
//import com.eactive.eai.common.util.Logger;
//
///** 
//* 1. 기능 : 카카오 뱅크 통합로깅 Lifecycle Manager
//* 2. 처리 개요 : 
//*     - 카카오 뱅크 통합로깅   
//*         
//* 3. 주의사항 
//*/
//public class LmsManager implements Lifecycle
//{ 
//    /** 
//     * EAI FRAMEWORK DEFAULT FILE LOGGER
//     */
//    private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//   
//    /**
//     * KkbLmsManager Singleton object
//     */
//    private static LmsManager manager = new LmsManager();
//    
//    /**
//     * KkbLmsManager의 Lifecycle Event 처리를 위한 LifecycleSupport object
//     */
//    private LifecycleSupport lifecycle = new LifecycleSupport(this);
//
//    /**
//     * KkbLmsManager의 starting 여부를 체크하는 flag 변수
//     */
//	private boolean started;
//
//
//    public static final String LMS_PROP_GROUP = "LmsManager";
//    public static final String CUST_LMS_ENABLE = "cust.lms.enable";
//    public static final String CUST_LMS_LOGGER_ENABLE = "cust.lms.logger.enable";
//    public static final String CUST_LMS_LOGGER_NAME = "cust.lms.logger.name";
//    public static final String CUST_LMS_LOGGER_DEBUG = "cust.lms.logger.debug";
//    public static final String CUST_LMS_SPLIT_LENGTH = "cust.lms.split.length";
//    public static final String CUST_LMS_SKIP_PATTERN = "cust.lms.skip.pattern";
//
//        
//    /**
//     * 1. 기능 : KkbLmsManager Singleton object를 반환하는 메서드
//     * 2. 처리 개요 : 
//     *    - KkbLmsManager Singleton object의 reference 반환
//     * 3. 주의사항
//     *
//     *@return    KkbLmsManager Singleton object
//     **/
//    public static LmsManager getInstance() {
//        return manager;    
//    }
//    
//    /**
//     * 1. 기능 : KkbLmsManager의 초기화 작업을 실행하는 메서드
//     * 2. 처리 개요 : 
//     *    - KkbLmsLogger 초기화 
//     * 3. 주의사항
//     *
//     *@exception    LifecycleException  KkbLmsManager 초기화 실패 시 발생
//     **/
//    public void start() throws LifecycleException {
//        if (started)
//            throw new LifecycleException("RECEAICTM001");
//
//        // Notify our interested LifecycleListeners
//        lifecycle.fireLifecycleEvent(STARTING_EVENT, this);
//
//        try {
//        	PropManager prptManager = PropManager.getInstance();
//        	prptManager.addPropertyChangeListener( new LmsPropertyChangeListener() );
//        	
//            LmsLogBuilder.init();
//		} catch (Exception e) {
//			logger.error( "KkbLmsLogger start", e);
//		}
//        
//        started = true;
//        // Notify our interested LifecycleListeners
//        lifecycle.fireLifecycleEvent(STARTED_EVENT, this);
//    }
//   
//    /**
//     * 1. 기능 : KkbLmsManager의 정료시 undo 작업을 실행하는 메서드
//     * 2. 처리 개요 : 
//     *    - 초기화 작업 시 생성한 KkbLmsManager객체를 종료한다.
//     * 3. 주의사항
//     *
//     *@exception    LifecycleException  KkbLmsManager undo 작업 실패 시 발생
//     **/
//    public void stop() throws LifecycleException {
//        // Validate and update our current component state
//        if (!started)
//            throw new LifecycleException("RECEAICTM002");
//		
//        // Notify our interested LifecycleListeners
//        lifecycle.fireLifecycleEvent(STOPING_EVENT, this);
//
//        LmsLogBuilder.shutdown();
//        
//        started = false;
//        // Notify our interested LifecycleListeners
//        lifecycle.fireLifecycleEvent(STOPPED_EVENT, null);
//    }
//    
//    /**
//     * 1. 기능 : LifecycleListener를 등록하는 메서드
//     * 2. 처리 개요 : 
//     *    - LifecycleListener를 등록한다.
//     * 3. 주의사항
//     *
//     *@param    listener    Lifecycle Evnet를 받을 LifecycleListener
//     **/
//    public void addLifecycleListener(LifecycleListener listener)
//    {
//        lifecycle.addLifecycleListener(listener);
//    }
//    
//    /**
//     * 1. 기능 : 등록된 LifecycleListener를 반환하는 메서드
//     * 2. 처리 개요 : 
//     *    - 등록된 LifecycleListener를 반환한다.
//     * 3. 주의사항
//     *
//     *@return   등록된 LifecycleListner들
//     **/
//    public LifecycleListener[] findLifecycleListeners()
//    {
//        return lifecycle.findLifecycleListeners();
//    }
//
//    /**
//     * 1. 기능 : 등록된 LifecycleListener 중 특정 LifecyleListener를 삭제하는 메서드
//     * 2. 처리 개요 : 
//     *    - 등록된 특정 LifecycleListener를 삭제한다.
//     * 3. 주의사항
//     *
//     *@param    listener    삭제할 LifecycleListener
//     **/
//    public void removeLifecycleListener(LifecycleListener listener)
//    {
//        lifecycle.removeLifecycleListener(listener);
//    }
//    
//    /**
//     * 1. 기능 : KkbLmsManager의 start 여부를 반환하는 getter method
//     * 2. 처리 개요 : 
//     *    - KkbLmsManager의 start 여부를 반환한다.
//     * 3. 주의사항
//     *
//     *@return   KkbLmsManager의 start 여부
//     **/
//    public boolean isStarted() {
//        return this.started;   
//    }
//} 
