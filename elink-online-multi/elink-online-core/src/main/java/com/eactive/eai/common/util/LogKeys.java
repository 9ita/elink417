package com.eactive.eai.common.util; 

/** 
 * 1. 기능 : logback 환경을 위한 상수를 정의한 interface
 * 2. 처리 개요 : 
 *
 * 3. 주의사항 
 *
 * @author  : 
 * @version : v 1.0.0
 * @see : 
 * @since   :
 */
 
public interface LogKeys 
{ 
    public static final String LOGGER_INFO 		="FileLoggerInfo";
    
    // File Appender
    public static final String APPENDER_DEFAULT	="FileAppender{DEFAULT}";
    public static final String APPENDER_SMS 	="FileAppender{SMS}";
    public static final String APPENDER_SIFT 	="FileAppender{SIFT}";
    public static final String APPENDER_SENTRY 	="FileAppender{SENTRY}";

    // Logger
    public static final String LOGGER_DEFAULT_PREFIX	    ="FileLogger{DEFAULT}";
    public static final String LOGGER_ESBFW_PREFIX	        ="FileLogger{ESBFW}";
    public static final String LOGGER_ADAPTER_PREFIX	    ="FileLogger{ADAPTER}";
    public static final String LOGGER_SMS_PREFIX            ="FileLogger{SMS}";
    public static final String LOGGER_TRAN_PREFIX           ="FileLogger{TRAN}";
    public static final String LOGGER_NET_PREFIX            ="FileLogger{NET}";
    public static final String LOGGER_CLIENT_PREFIX         ="FileLogger{CLIENT}";
    public static final String LOGGER_ROOT_PREFIX           ="FileLogger{ROOT}";
    public static final String LOGGER_SIFT_PREFIX           ="FileLogger{SIFT}";
    public static final String LOGGER_SENTRY_PREFIX         ="FileLogger{SENTRY}";

    public static final String LOG_DIRECOTRY_PREFIX	="log.directory.prefix";
    public static final String LOG_DIRECOTRY_SUB	="log.directory.sub";
    public static final String PATTERN_LAYOUT	="pattern.layout";
    public static final String LOGGER_LIST		="logger.list";
    public static final String APPENDER_LIST	="appender.list";
    /*
       current.filename.pattern.use = true : 현재파일이 log.file + date.pattern 기준으로 생성됨
       current.filename.pattern.use = false : 현재파일이 log.file 기준으로 생성됨
       default값은 false
     */
    public static final String CURRENT_FILENAME_PATTERN_USE = "current.filename.pattern.use";
    
    public static final String ECS_SERVICENAME = "ecs.service.name";
    public static final String ECS_CONFIG = "elastic.apm.config_file";

    public static final String SENTRY_FILTER_LEVEL = "sentry.filter.level";
    /**
     * FileAppender
     */
    public static final String LOG_FILE		    ="log.file";
    public static final String DATE_PATTERN	    ="date.pattern";
    public static final String APPEND		    ="append";
    public static final String MAX_BACKUP_INDEX	="max.backup.index";
    public static final String ENCODING     	="encoding";
    public static final String COMPRESS_EXT 	="compress.ext";
    
    public static final String ADITIVITY	="aditivity";
    public static final String LOG_LEVEL	="log.level";
    public static final String CONSOLE		="console";
    public static final String APPENDER		="appender";
    public static final String SMS_INTERVAL = "sms.interval.mi";	// sms logging interval(minute)
    
    public static final String CONSOLE_APPENDER = "Appender{CONSOLE}";
    
    public static final String LOG_ON = "on";
    public static final String LOG_OFF = "off";
    
    public static final String TRACE    = "trace";
    public static final String DEBUG    = "debug";
    public static final String INFO     = "info";
    public static final String WARN     = "warn";
    public static final String ERROR    = "error";
    public static final String FATAL    = "fatal";
    
    public static final String DISCRIMINATOR = "discriminator";

    public static final String IGNITE ="org.apache.ignite";
    public static final String HAZELCAST ="com.hazelcast";

} 
