//package com.eactive.eai.common.logger;
//
//import com.eactive.eai.common.logger.mapper.HttpAdapterExtraLogMapper;
//import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLog;
//import org.apache.commons.lang.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//
//@Service
//public class HttpLoggingService {
//
//    @Autowired
//    private HttpAdapterExtraLogMapper mapper;
//
//    @Autowired
//    private HttpAdapterExtraLogDbLogger dbLogger;
//
//    @Autowired
//    private HttpAdapterExtraLogFileLogger fileLogger;
//
//
//    public void insertHttpAdapterExtraLog(HttpAdapterExtraLogVo httpAdapterExtraLogVo) throws Throwable{
//        HttpAdapterExtraLog httpAdapterExtraLog = mapper.toEntity(httpAdapterExtraLogVo);
//        if (EAIDBLogControl.isEnable()) {
//            try {
//                dbLogger.save(httpAdapterExtraLog);
//            }catch(Exception e){
//                String message = e.getMessage();
//                if( "ConnectionError".equals(message)
//                        || StringUtils.contains(message, "JDBCConnectionException")) {
//                    fileLogger.writeFileLog(httpAdapterExtraLog);
//                }
//            }
//        } else {
//            fileLogger.writeFileLog(httpAdapterExtraLog);
//        }
//    }
//
//
//}
