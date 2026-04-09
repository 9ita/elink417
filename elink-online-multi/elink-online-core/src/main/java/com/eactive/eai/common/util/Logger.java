package com.eactive.eai.common.util; 

import java.io.File;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Properties;

import ch.qos.logback.classic.filter.ThresholdFilter;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import io.sentry.logback.SentryAppender;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.slf4j.LoggerFactory;

import com.eactive.eai.common.property.FileLoggerPropertyChangeListener;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.Keys;
import com.eactive.eai.common.util.logger.CustomPatternLayoutEncoder;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.jul.LevelChangePropagator;
import ch.qos.logback.classic.sift.MDCBasedDiscriminator;
import ch.qos.logback.classic.sift.SiftingAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.sift.AppenderFactory;
import co.elastic.logging.logback.EcsEncoder;

/** 
 * 1. 기능 : Logback 을 통한 화일로그를 관리하는 Utility Class
 * 2. 처리 개요 : 
 *
 * 3. 주의사항 
 *
 * @author  : 
 * @version : v 1.0.0
 * @see : 
 * @since   :
 */
public class Logger  implements LogKeys {
	/** logger list */
    protected static Hashtable<String, Logger> loggers = new Hashtable<String, Logger>(5);
    
    public static String LOGGER_DEFAULT;
    public static String LOGGER_ESBFW;
    public static String LOGGER_ADAPTER;
    public static String LOGGER_SMS;
    public static String LOGGER_TRAN;
    public static String LOGGER_NET;
    public static String LOGGER_CLIENT;
    public static String LOGGER_SIFT;

    public static HashMap<String, Appender<ILoggingEvent>> fa = new HashMap<String, Appender<ILoggingEvent>>();

    org.slf4j.Logger loggerImpl;
//    ch.qos.logback.classic.Logger loggerImpl;

    static {
        String eaiServer  = System.getProperty(Keys.SERVER_KEY, "");
    	LOGGER_DEFAULT = LOGGER_DEFAULT_PREFIX + "_" + eaiServer;
    	LOGGER_ESBFW   = LOGGER_ESBFW_PREFIX   + "_" + eaiServer;
    	LOGGER_ADAPTER = LOGGER_ADAPTER_PREFIX + "_" + eaiServer;
    	LOGGER_SMS     = LOGGER_SMS_PREFIX     + "_" + eaiServer;
    	LOGGER_TRAN    = LOGGER_TRAN_PREFIX    + "_" + eaiServer;
    	LOGGER_NET     = LOGGER_NET_PREFIX     + "_" + eaiServer;
    	LOGGER_CLIENT  = LOGGER_CLIENT_PREFIX  + "_" + eaiServer;
    	LOGGER_SIFT    = LOGGER_SIFT_PREFIX    + "_" + eaiServer;
    }
    
	/**
     * 1. 기능 : Logger factory method
     * 2. 처리 개요 : 
     *    - Logger Factory를 생성한다.
     * 3. 주의사항
     * 
     * @param	name	Logger name
	 * @return	Logger object
     * @exception    
     **/
    static public synchronized Logger getLogger(String name) {
    	if ("transformer".equals(name)){
    		name = LOGGER_DEFAULT;
    	}
        Logger logger = loggers.get(name);
        if (logger==null) {
            logger = new Logger(name);
            loggers.put(name, logger);
        }
	    return logger;
    }

    /**
     * 1. 기능 : 동적으로 로그 레벨 변경
     * 2. 처리 개요 : 
     *    - loggers 에 저장되어 있는 Logger를 가져 와서 PropManager에 있는 셋팅정보를 갱신한다.
     * 3. 주의사항
     *    - 처리전에 PropManager가 변경되어 있어야됨. 
     *    ex) loggerName = FileLogger{DEFAULT}
     * @param loggerName
     */
//    static public synchronized void reloadLogLevel(String loggerName) {
//
//    	String localServer = EAIServerManager.getInstance().getLocalServerName();
//    	
//        Logger logger = loggers.get(loggerName+"_"+localServer);
//
//        PropManager pmanager = PropManager.getInstance();
//        String aditivity = pmanager.getProperty(loggerName, ADITIVITY);
//        String logLevel = pmanager.getProperty(loggerName, LOG_LEVEL);
//
//		if(logLevel==null || logLevel.equals(DEBUG)) {
//			logger.loggerImpl.setLevel(Level.DEBUG);
//		} else if(logLevel.equals(INFO)) {
//			logger.loggerImpl.setLevel(Level.INFO);
//		} else if(logLevel.equals(WARN)) {
//			logger.loggerImpl.setLevel(Level.WARN);
//		} else if(logLevel.equals(ERROR)) {
//			logger.loggerImpl.setLevel(Level.ERROR);
//		} else if(logLevel.equals(TRACE)) {
//			logger.loggerImpl.setLevel(Level.TRACE);
//		} else {
//			logger.loggerImpl.setLevel(Level.DEBUG);
//		}        
//    }
	
	/**	
	 *	Constructor
	 */
    private Logger(String name) {
    	
    	if(name == null || name.equals("") || name.equals("root")) {
    		this.loggerImpl = LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
    	} else {
    		this.loggerImpl = LoggerFactory.getLogger(name);
    	}
    	
    	if(this.loggerImpl == null) {
    		this.loggerImpl = LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
    	}

//    	if(name == null || name.equals("") || name.equals("root")) {
//        	this.loggerImpl = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
//        } else {
//        	this.loggerImpl = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger(name);
//        }
//        
//        if(this.loggerImpl == null) {
//        	this.loggerImpl = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
//        }
    }
    
	/**
     * 1. 기능 : Banner 형태의 로그를 출력
     * 2. 처리 개요 : 
     *    - Banner 형태의 로그를 출력
     * 3. 주의사항
     * 
     * @param	msg	Object
     * @exception
     **/
    public void banner(Object msg) {
        try {
        	this.loggerImpl.debug("===========================================================");
        	this.loggerImpl.debug(msg.toString());
        	this.loggerImpl.debug("===========================================================");
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }
	
	/**
     * 1. 기능 : debug Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - debug Level의 로그를 출력
     * 3. 주의사항
     * 
     * @param	msg	Object
     * @exception
     **/
    public void debug(Object msg) {
        try {
        	this.loggerImpl.debug(msg.toString());
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }

    public void debug(String format, Object... arguments) {
        try {
            this.loggerImpl.debug(format, arguments);
        } catch (Throwable t) {
            printOut(t, format);
        }
    }
    
	/**
     * 1. 기능 : debug Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - debug Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg	Object
     * @exception
     **/
    public void debugCode(String code, Object msg) {
        try {
        	this.loggerImpl.debug(format(code,msg));
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }

    /**
     * 1. 기능 : debug Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - debug Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void debug(Object msg, Throwable t) {
        try {
            this.loggerImpl.debug(msg.toString(), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }
    
    /**
     * 1. 기능 : debug Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - debug Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void debug(String code, Object msg, Throwable t) {
        try {
            this.loggerImpl.debug(format(code,msg), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }

    /**
     * 1. 기능 : info Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - info Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @exception
     **/
    public void info(Object msg) {
        try {
            this.loggerImpl.info(msg.toString());
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }
    
    /**
     * 1. 기능 : info Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - info Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @exception
     **/
    public void infoCode(String code, Object msg) {
        try {
            this.loggerImpl.info(format(code,msg));
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }

    /**
     * 1. 기능 : info Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - info Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void info(Object msg, Throwable t) {
        try {
            this.loggerImpl.info(msg.toString(), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }
    
    /**
     * 1. 기능 : info Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - info Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void info(String code,Object msg, Throwable t) {
        try {
            this.loggerImpl.info(format(code,msg), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }

    public void info(String format, Object... arguments) {
        try {
            this.loggerImpl.info(format, arguments);
        } catch (Throwable t) {
            printOut(t, format);
        }
    }

    /**
     * 1. 기능 : warn Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - warn Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @exception
     **/
    public void warn(Object msg) {
        try {
            this.loggerImpl.warn(msg.toString());
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }
    
    /**
     * 1. 기능 : warn Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - warn Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @exception
     **/
    public void warnCode(String code, Object msg) {
        try {
            this.loggerImpl.warn(format(code,msg));
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }

    /**
     * 1. 기능 : warn Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - warn Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void warn(Object msg, Throwable t) {
        try {
            this.loggerImpl.warn(msg.toString(), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }
    
    /**
     * 1. 기능 : warn Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - warn Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void warn(String code, Object msg, Throwable t) {
        try {
            this.loggerImpl.warn(format(code,msg), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }

    public void warn(String format, Object... arguments) {
        try {
            this.loggerImpl.warn(format, arguments);
        } catch (Throwable t) {
            printOut(t, format);
        }
    }

    /**
     * 1. 기능 : error Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - error Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @exception
     **/
    public void error(Object msg) {
        try {
            this.loggerImpl.error(msg.toString());
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }
    
     /**
     * 1. 기능 : error Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - error Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @exception
     **/
    public void errorCode(String code, Object msg) {
        try {
            this.loggerImpl.error(format(code,msg));
        } catch (Throwable t) {
            printOut(t, msg);
        }
    }
    
     /**
     * 1. 기능 : error Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - error Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void error(String msg, Throwable t) {
        try {
            this.loggerImpl.error(msg, t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }
    
     /**
     * 1. 기능 : error Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - error Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void error(String code, Object msg, Throwable t) {
        try {
            this.loggerImpl.error(format(code,msg), t);
        } catch (Throwable th) {
            printOut(t, th, msg);
        }
    }

    public void error(String format, Object... arguments) {
        try {
            this.loggerImpl.error(format, arguments);
        } catch (Throwable t) {
            printOut(t, format);
        }
    }

     /**
     * 1. 기능 : fatal Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - fatal Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @exception
     **/
    public void fatal(Object msg) {
    	error(msg);
    }
    
    /**
     * 1. 기능 : fatal Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - fatal Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @exception
     **/
    public void fatalCode(String code, Object msg) {
    	errorCode(code, msg);
    }
    
         /**
     * 1. 기능 : fatal Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - fatal Level의 로그를 출력
     * 3. 주의사항
     *
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
     public void fatal(Object msg, Throwable t) {
    	 error(msg.toString(), t);
    }
    
	/**
     * 1. 기능 : fatal Level의 로그를 출력
     * 2. 처리 개요 : 
     *    - fatal Level의 로그를 출력 (ErrorCode를 사용할 경우)
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @param	t	Throwable
     * @exception
     **/
    public void fatal(String code, Object msg, Throwable t) {
    	error(code, msg, t);
    }


    public void fatal(String format, Object... arguments) {
        try {
            this.loggerImpl.error(format, arguments);
        } catch (Throwable t) {
            printOut(t, format);
        }
    }
    
    /**
     * 1. 기능 : debug Level의 로그를 출력 가능여부 확인
     * 2. 처리 개요 : 
     *    - debug Level의 로그를 출력 가능여부 확인
     * 3. 주의사항
     *
     * @return	boolean
     * @exception
     **/
    public boolean isDebugEnabled() {
        return this.loggerImpl.isDebugEnabled();
    }

    /**
     * 1. 기능 : info Level의 로그를 출력 가능여부 확인
     * 2. 처리 개요 : 
     *    - info Level의 로그를 출력 가능여부 확인
     * 3. 주의사항
     *
     * @return	boolean
     * @exception
     **/
    public boolean isInfoEnabled() {
        return this.loggerImpl.isInfoEnabled();
    }

    /**
     * 1. 기능 : warn Level의 로그를 출력 가능여부 확인
     * 2. 처리 개요 : 
     *    - warn Level의 로그를 출력 가능여부 확인
     * 3. 주의사항
     *
     * @return	boolean
     * @exception
     **/
    public boolean isWarnEnabled() {
        return this.loggerImpl.isWarnEnabled();
    }
    
    /**
     * 1. 기능 : logback를 통해 로그를 남길 수 없는 경우 표준출력 제공
     * 2. 처리 개요 : 
     *    - logback를 통해 로그를 남길 수 없는 경우 표준출력 제공
     * 3. 주의사항
     *
     * @param	t	Throwable
     * @param	msg Object
     * @exception
     **/
    private void printOut(Throwable t, Object msg) {
        System.out.println("can't write to log file!! Because of " + t);
        System.out.println("the message will be printed to System.out");
        System.out.println(msg);
    }

    /**
     * 1. 기능 : logback를 통해 로그를 남길 수 없는 경우 표준출력 제공
     * 2. 처리 개요 : 
     *    - logback를 통해 로그를 남길 수 없는 경우 표준출력 제공
     * 3. 주의사항
     *
     * @param	t	Throwable
     * @param	th	Throwable
     * @param	msg Object
     * @exception
     **/
    private void printOut(Throwable t, Throwable th, Object msg) {
        System.out.println("can't write to log file!! Because of " + t);
        System.out.println("the message will be printed to System.out");
        System.out.println(th);
        System.out.println(msg);
    }
    
    /**
     * 1. 기능 : ErrorCode와 메시지의 출력 포맷을 정의
     * 2. 처리 개요 : 
     *    - ErrorCode와 메시지의 출력 포맷을 정의
     * 3. 주의사항
     *
     * @param	code String
     * @param	msg Object
     * @exception
     **/
    private String format(String code, Object msg) {
        StringBuffer sb = new StringBuffer();
        sb.append("[").append(code).append("]")
          .append(" ").append(msg);
          
        return sb.toString();   
    }
    
    /**
     * 1. 기능 : PropManager를 통해 logback의 환경을 설정
     * 2. 처리 개요 : 
     *    - PropManager를 통해 logback의 환경을 설정
     * 3. 주의사항
     *
     * @exception
     **/
    public static void doConfigure() {
	    try {
	        System.out.println("@ Logger is initializing. ========================================");
	        PropManager pmanager = PropManager.getInstance();
	        Properties loggerInfo= pmanager.getProperties(LOGGER_INFO);
	        String defaultLayout = loggerInfo.getProperty(PATTERN_LAYOUT);
//	        String layout = "[%d{yyyy-MM-dd HH:mm:ss.SSS}] [%thread][%-5level] \\(%F:%L\\) %-20M -%msg%n";
	        if(defaultLayout==null || defaultLayout.equals("")) {
	            throw new RuntimeException("RECEAICUL003");   
	        }
	        
	        String logDirectory  = loggerInfo.getProperty(LOG_DIRECOTRY_PREFIX);
	        if(logDirectory==null || logDirectory.equals("")) {
	            throw new RuntimeException("RECEAICUL004");
	        }
	        
	        String loggerList    = loggerInfo.getProperty(LOGGER_LIST);
	        if(loggerList==null || loggerList.equals("")) {
	            throw new RuntimeException("RECEAICUL005");
	        }
	        
	        String appenderList  = loggerInfo.getProperty(APPENDER_LIST);
	        if(appenderList==null || appenderList.equals("")) {
	            throw new RuntimeException("RECEAICUL006");  
	        }

	        LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
	        lc.reset();
	        
	        LevelChangePropagator propagator = new LevelChangePropagator();
	        propagator.setContext(lc);
	        propagator.setResetJUL(true);
	        propagator.start();
	        
	        lc.addListener(propagator);
	
	        CustomPatternLayoutEncoder ple = new CustomPatternLayoutEncoder();
	        ple.setPattern( defaultLayout );
	        ple.setContext(lc);
	        ple.start();
	        
	        ConsoleAppender<ILoggingEvent> consoleAppender = new ConsoleAppender<ILoggingEvent>();
	        consoleAppender.setName(CONSOLE_APPENDER);
	        consoleAppender.setEncoder( ple );
	        consoleAppender.setContext( lc );
	        consoleAppender.start();
	        
	        String[] appenderNameList = StringUtil.getStrArray(appenderList,",");
	        
	        fa = new HashMap<String, Appender<ILoggingEvent>>();
	        
	        for(int i=0;i<appenderNameList.length;i++) {

                Appender<ILoggingEvent> appender = null;

                if (APPENDER_SENTRY.equals(appenderNameList[i])){
                    appender = addSentryAppender(appenderNameList[i],lc);
                }else if (APPENDER_SIFT.equals(appenderNameList[i])){
                    appender = addSiftAppender(appenderNameList[i],lc);
                }else{
                    appender = addFileAppender(appenderNameList[i],lc);
                }

	            if ( appender == null ) {
	            	continue;
	            }

				appender.start();
				fa.put(appenderNameList[i], appender);
			}
	        
	        ch.qos.logback.classic.Logger logger = null;
	        String[] loggerNameList = StringUtil.getStrArray(loggerList,",");
	        
	        for(int i=0;i<loggerNameList.length;i++) {

	            logger = addLogger(loggerNameList[i]);

	            if ( logger == null ) {
	            	continue;
	            }
	            logger.detachAndStopAllAppenders();
				//eLink 이외의 lib 로깅을 할 수 있도록 root 로거에 어팬더 추가
				if(logger.getName().startsWith(LOGGER_ROOT_PREFIX)){
					logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(ch.qos.logback.classic.Logger.ROOT_LOGGER_NAME);
					String logLevel = pmanager.getProperty(LOGGER_ROOT_PREFIX, LOG_LEVEL);
					Level level = Level.toLevel(logLevel);
					logger.setLevel(level);
				}
	            
	            String console = loggerInfo.getProperty(CONSOLE);
	            if((console!=null) && console.equals("on")) {
	                logger.addAppender(consoleAppender);
	                System.out.println("@ add ConsoleAppender to " + logger.getName());
	            }

	            String appenderNames = pmanager.getProperty(loggerNameList[i], APPENDER);
	            if(appenderNames==null) {
	            	continue;
	            }
				for(String appenderName : appenderNames.split(",")){
		            Appender<ILoggingEvent> appender =
		            		(Appender<ILoggingEvent>)fa.get(appenderName);
		            if(appender==null) {
		            	continue;
		            }
		            
		            logger.addAppender(appender);
		            System.out.println("@ add FileAppender to "+logger.getName()+" - "+appender.getName());
				}
	        }

            PropManager prptManager = PropManager.getInstance();
            prptManager.addPropertyChangeListener( new FileLoggerPropertyChangeListener() );
        } catch(Exception e) {
	        System.err.println("@@ Logger Configure Error.===================");
	        e.printStackTrace();   
	    }
    }

    public static void setLoggerLevel(String loggerName) {

    	ch.qos.logback.classic.Logger logger = null;
    	Level asisLevel = null;
    	Level toLevel = null;

    	try {
	    	PropManager pmanager = PropManager.getInstance();
	        String logLevel = pmanager.getProperty(loggerName, LOG_LEVEL);
	        
	        String localServer = EAIServerManager.getInstance().getLocalServerName();
	        if(loggerName.startsWith(LOGGER_ROOT_PREFIX)){
	        	logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
	        }else if (loggerName.equals(IGNITE)) {
                logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(IGNITE);
	        }else{
	        	logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(loggerName+"_"+localServer);
	        }
	        toLevel = Level.toLevel(logLevel, null);
	        
	        if ( logger == null || toLevel == null) {
		        System.out.println("@@ Logger setLoggerLevel | loggerName [" 
		        						+ loggerName + "] or Level [" + logLevel + "] is incorrect");	        	
	        	return;
	        }

	        asisLevel = logger.getLevel();	        
	        if ( asisLevel.toInt() != toLevel.toInt() ) {
	        	logger.setLevel( toLevel );
		        System.out.println("@@ Logger setLoggerLevel | " + loggerName 
		        					+ " AS-IS [" + asisLevel.toString() + "] TO [" + toLevel.toString() + "]");	        	
	        }

    	} catch (Exception e) {
	        System.err.println("@@ Logger setLoggerLevel Error | " 
	        						+ loggerName + " | " + e.getMessage() );
    	}
    }
    public static void setSentryFilterLevel(String appenderName) {
        Appender<ILoggingEvent> appender = fa.get(appenderName);
        if (appender instanceof SentryAppender){
            PropManager pmanager = PropManager.getInstance();
            String level = pmanager.getProperty(appenderName, SENTRY_FILTER_LEVEL);

            SentryAppender sentryAppender = (SentryAppender) appender;
            // 2. 기존 필터들을 리스트로 가져와서 모두 정지 및 제거
            List<Filter<ILoggingEvent>> filterList = sentryAppender.getCopyOfAttachedFiltersList();
            for (Filter filter : filterList) {
                filter.stop(); // 필터 정지
            }
            sentryAppender.clearAllFilters(); // 모든 필터 제거

            ThresholdFilter errorFilter = new ThresholdFilter();
            errorFilter.setLevel(Level.toLevel(level).toString());
            errorFilter.start();
            sentryAppender.addFilter(errorFilter);
        }
    }

        /**
         * 1. 기능 : logback의 logger를 추가
         * 2. 처리 개요 :
         *    - logback API를 통해 logger를 추가
         * 3. 주의사항
         *
         * @exception
         **/
    public static ch.qos.logback.classic.Logger addLogger(String loggerName) {

    	ch.qos.logback.classic.Logger logger = null;
    	
    	try {
	    	PropManager pmanager = PropManager.getInstance();
	        String logLevel = pmanager.getProperty(loggerName, LOG_LEVEL);
	        String aditivity = pmanager.getProperty(loggerName, ADITIVITY);
	        
	        String localServer = EAIServerManager.getInstance().getLocalServerName();
	        logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(loggerName+"_"+localServer);

	        try {
	        	logger.setAdditive(new Boolean(aditivity).booleanValue());
	        } catch(Exception e) {
	        	logger.setAdditive(false);   
	        }
			
			if(logLevel==null || logLevel.equals(DEBUG)) {
				logger.setLevel(Level.DEBUG);
			} else if(logLevel.equals(INFO)) {
				logger.setLevel(Level.INFO);
			} else if(logLevel.equals(WARN)) {
				logger.setLevel(Level.WARN);
			} else if(logLevel.equals(ERROR)) {
				logger.setLevel(Level.ERROR);
			} else if(logLevel.equals(TRACE)) {
				logger.setLevel(Level.TRACE);
			} else {
				logger.setLevel(Level.DEBUG);
			}
    	} catch (Exception e) {
	        System.err.println("@@ Logger Configure Error.===================");
	        System.err.println("@@ addFileAppender | " + loggerName + " | " + e.getMessage() );
	        logger = null;
    	}
    	
		return logger;
    }
    
    /**
     * 1. 기능 : logback의 FileAppender를 추가
     * 2. 처리 개요 : 
     *    - logback API를 통해 FileAppender를 추가
     * 3. 주의사항
     *
     * @exception
     **/
    public static RollingFileAppender<ILoggingEvent> addFileAppender(String appenderName, LoggerContext lc) {
    	RollingFileAppender<ILoggingEvent> appender = null;
    	
    	try {
	        PropManager pmanager = PropManager.getInstance();
            String defaultLayout = pmanager.getProperty(LOGGER_INFO, PATTERN_LAYOUT);
            boolean isCurrentFileNamePatternUse = false;
            try {
                String currentFileNamePatternUse = pmanager.getProperty(LOGGER_INFO, CURRENT_FILENAME_PATTERN_USE, "false");
                isCurrentFileNamePatternUse = Boolean.parseBoolean(currentFileNamePatternUse);
            }catch (Exception e){

            }

	        
	        String logFile = pmanager.getProperty(appenderName, LOG_FILE);        
	        if(logFile==null || logFile.equals("")) {
	            throw new RuntimeException("RECEAICUL007");
	        }
	        
	        String datePattern = pmanager.getProperty(appenderName, DATE_PATTERN);
	        if(datePattern==null || datePattern.equals("")) {
	            throw new RuntimeException("RECEAICUL008");
	        }
	        if(datePattern.equals("'-'yyyy.MM.dd")){
	        	datePattern = "-%d{yyyy.MM.dd}";
	        }
	        String append = pmanager.getProperty(appenderName,APPEND);
	        if(append==null || append.equals("")) {
	            throw new RuntimeException("RECEAICUL009");
	        }
	        
	        String logDirectory = StrSubstitutor.replaceSystemProperties(
	        							pmanager.getProperty(LOGGER_INFO,LOG_DIRECOTRY_PREFIX));
	        if(logDirectory==null || logDirectory.equals("")) {
	            throw new RuntimeException("RECEAICUL004");
	        }
	        
			String sMaxBackupIndex = pmanager.getProperty(appenderName,MAX_BACKUP_INDEX);

			int maxBackupIndex = 0;
			try{
				maxBackupIndex = Integer.parseInt(sMaxBackupIndex);
			}catch(Exception e) {
				maxBackupIndex = 60;
			}
			
			String compressExt = pmanager.getProperty(appenderName, COMPRESS_EXT);
	        

			appender = new RollingFileAppender<ILoggingEvent>();
			String localServer = EAIServerManager.getInstance().getLocalServerName();
			
			TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<ILoggingEvent>();
			if (StringUtils.isNotBlank(compressExt)){
				if (compressExt.startsWith(".")) {
					compressExt = compressExt.substring(1);
				}
				rollingPolicy.setFileNamePattern( logDirectory + localServer + File.separator + logFile + datePattern + "." + compressExt);
			}else{
				rollingPolicy.setFileNamePattern( logDirectory + localServer + File.separator + logFile + datePattern);
			}
			rollingPolicy.setContext( (LoggerContext) LoggerFactory.getILoggerFactory() );
			rollingPolicy.setParent(appender);
			rollingPolicy.setMaxHistory(maxBackupIndex);
			rollingPolicy.start();
            if (!isCurrentFileNamePatternUse){
                appender.setFile( logDirectory + localServer + File.separator + logFile );
            }
			appender.setRollingPolicy( rollingPolicy );
			try {
	            appender.setAppend(new Boolean(append).booleanValue());
	        } catch(Exception e) {
	            appender.setAppend(true);
	        }
			appender.setContext( (LoggerContext) LoggerFactory.getILoggerFactory() );
			appender.setName(appenderName);

            /////-----
            String serviceName = pmanager.getProperty(appenderName, ECS_SERVICENAME);
            String elasticApmConfig = System.getProperty(ECS_CONFIG);
            if (StringUtils.isNotEmpty(elasticApmConfig) && StringUtils.isNotEmpty(serviceName)) {
                System.out.println("@ add EcsEncoder to "+appender.getName()+" - "+serviceName);
                EcsEncoder ecsEncoder = new EcsEncoder();
                ecsEncoder.setServiceName(serviceName);
                ecsEncoder.setContext(lc);
                ecsEncoder.start();
                appender.setEncoder(ecsEncoder);
            } else {
                System.out.println("@ add CustomPatternLayoutEncoder to "+appender.getName());
                CustomPatternLayoutEncoder fple = new CustomPatternLayoutEncoder();
                fple.setContext(lc);

                String appenderLayout = pmanager.getProperty(appenderName, PATTERN_LAYOUT);
                if (appenderLayout == null) {
                    fple.setPattern(defaultLayout);
                } else {
                    fple.setPattern(appenderLayout);
                }
                String encoding = pmanager.getProperty(appenderName, ENCODING);
                if (encoding == null) {
                    encoding = "";
                } else {
                    encoding = encoding.trim();
                }
                if (StringUtils.isNotBlank(encoding)) {
                    fple.setCharset(Charset.forName(encoding));
                }
                fple.start();
                appender.setEncoder(fple);
            }

			
    	} catch (Exception e) {
	        System.err.println("@@ Logger Configure Error.===================");
	        System.err.println("@@ addFileAppender | " + appenderName + " | " + e.getMessage() );
	        appender = null;
    	}
    	
        return appender;	
    }
    public static Appender<ILoggingEvent> addSiftAppender(String appenderName, LoggerContext lc) {
        SiftingAppender appender = null;
        try {
            PropManager pmanager = PropManager.getInstance();
            String defaultLayout = pmanager.getProperty(LOGGER_INFO, PATTERN_LAYOUT);
            String logDirectory  = pmanager.getProperty(LOGGER_INFO, LOG_DIRECOTRY_PREFIX);

            // GW SIFT Logger
            PatternLayoutEncoder sple = new PatternLayoutEncoder();
            sple.setContext(lc);
            String appenderLayout = pmanager.getProperty(APPENDER_SIFT, PATTERN_LAYOUT);
            if (StringUtils.isBlank(appenderLayout))
                sple.setPattern(defaultLayout);
            else
                sple.setPattern(appenderLayout);
            String encoding = pmanager.getProperty(APPENDER_SIFT, ENCODING);
            if (StringUtils.isNotBlank(encoding))
                sple.setCharset(Charset.forName(encoding));
            sple.start();

            MDCBasedDiscriminator discriminator = new MDCBasedDiscriminator();
            discriminator.setKey(DISCRIMINATOR);
            discriminator.setDefaultValue("default");
            discriminator.start();

            appender = new SiftingAppender();
            appender.setContext(lc);
            appender.setName(APPENDER_SIFT);
            appender.setDiscriminator(discriminator);

            appender.setAppenderFactory(new AppenderFactory<ILoggingEvent>() {
                @Override
                public FileAppender<ILoggingEvent> buildAppender(Context context, String discriminatingValue) {
                    String escapeDiscriminatingValue = discriminatingValue.replaceAll("\\{","[").replaceAll("}","]");
                    boolean isCurrentFileNamePatternUse = false;
                    try {
                        String currentFileNamePatternUse = pmanager.getProperty(LOGGER_INFO, CURRENT_FILENAME_PATTERN_USE, "false");
                        isCurrentFileNamePatternUse = Boolean.parseBoolean(currentFileNamePatternUse);
                    }catch (Exception e){

                    }

                    String localServer = EAIServerManager.getInstance().getLocalServerName();
                    String appenderLogDirectory = pmanager.getProperty(APPENDER_SIFT, LOG_DIRECOTRY_PREFIX);
                    if (StringUtils.isBlank(appenderLogDirectory))
                        appenderLogDirectory = logDirectory;

                    String appenderLogDirectorySub = pmanager.getProperty(APPENDER_SIFT, LOG_DIRECOTRY_SUB);
                    if (StringUtils.isBlank(appenderLogDirectorySub))
                        appenderLogDirectorySub = "trsc";

                    String datePattern = pmanager.getProperty(APPENDER_SIFT, DATE_PATTERN);
                    if (StringUtils.isBlank(datePattern))
                        datePattern = "-%d{yyyy-MM-dd}";

                    String sMaxBackupIndex = pmanager.getProperty(APPENDER_SIFT,MAX_BACKUP_INDEX);
                    int maxBackupIndex = 0;
                    try {
                        maxBackupIndex = Integer.parseInt(sMaxBackupIndex);
                    } catch(Exception e) {
                        maxBackupIndex = 60;
                    }

                    RollingFileAppender<ILoggingEvent> rollingFileAppender = new RollingFileAppender<>();
                    rollingFileAppender.setContext(context);
                    rollingFileAppender.setName("FILE-" + discriminatingValue);
                    if (!isCurrentFileNamePatternUse) {
                        rollingFileAppender.setFile(appenderLogDirectory + localServer + File.separator + appenderLogDirectorySub + File.separator + escapeDiscriminatingValue + ".log");
                    }

                    TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<>();
                    rollingPolicy.setContext(context);
                    rollingPolicy.setFileNamePattern(appenderLogDirectory + localServer + File.separator + appenderLogDirectorySub + File.separator + escapeDiscriminatingValue + ".log" + datePattern);
                    rollingPolicy.setParent(rollingFileAppender);
                    rollingPolicy.setMaxHistory(maxBackupIndex);
                    rollingPolicy.start();

                    rollingFileAppender.setEncoder(sple);
                    rollingFileAppender.setRollingPolicy(rollingPolicy);
                    rollingFileAppender.start();

                    return rollingFileAppender;
                }
            });
        } catch (Exception e) {
            System.err.println("@@ Logger Configure Error.===================");
            System.err.println("@@ addSiftAppender | " + appenderName + " | " + e.getMessage() );
            appender = null;
        }
        return appender;
    }
    public static Appender<ILoggingEvent> addSentryAppender(String appenderName, LoggerContext lc) {
        SentryAppender appender = null;
        try{
            PropManager pmanager = PropManager.getInstance();
            String level = pmanager.getProperty(APPENDER_SENTRY, SENTRY_FILTER_LEVEL);
            appender = new SentryAppender();
            appender.setName(appenderName);
            appender.setContext(lc);

            ThresholdFilter errorFilter = new ThresholdFilter();
            errorFilter.setLevel(Level.toLevel(level).toString());
            errorFilter.start();
            appender.addFilter(errorFilter);

        } catch (Exception e) {
            System.err.println("@@ Logger Configure Error.===================");
            System.err.println("@@ addSentryAppender | " + appenderName + " | " + e.getMessage() );
            appender = null;
        }
        return appender;
    }


    public boolean isTrace(){
    	return this.loggerImpl.isTraceEnabled();
    }
    public boolean isDebug() {
    	return this.loggerImpl.isDebugEnabled();
    }
    public boolean isInfo() {
    	return this.loggerImpl.isInfoEnabled();
    }
    public boolean isWarn() {
    	return this.loggerImpl.isWarnEnabled();
    }
    public boolean isError() {
        return this.loggerImpl.isErrorEnabled();
    }
//    public boolean isFatal() {
//        return this.loggerImpl.getLevel().toInt()<=Level.ERROR_INT;  // 5000
//    }
    public static void stop() {
    	LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
    	lc.stop();
    }
}