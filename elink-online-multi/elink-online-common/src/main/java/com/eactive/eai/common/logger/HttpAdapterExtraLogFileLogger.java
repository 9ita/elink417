//package com.eactive.eai.common.logger;
//
//import com.eactive.eai.common.logger.async.HttpAdapterExtraLogH2Factory;
//import com.eactive.eai.common.util.Logger;
//import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLog;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.hibernate.Session;
//import org.hibernate.Transaction;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//@Service
//public class HttpAdapterExtraLogFileLogger {
//
//    @Value("${httplog.file.policy:tranlog}")
//    private String fileLogPolicy;
//
//    private final Logger defLogger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//    private final Logger tranLogger = Logger.getLogger(Logger.LOGGER_TRAN);
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    public void writeFileLog(HttpAdapterExtraLog httpAdapterExtraLog) {
//
//        if ("h2".equalsIgnoreCase(fileLogPolicy)) {
//            try (Session session = HttpAdapterExtraLogH2Factory.getInstance().openSession()) {
//                Transaction transaction = null;
//                try {
//                    // 트랜잭션 시작
//                    transaction = session.beginTransaction();
//                    session.persist(httpAdapterExtraLog);
//                    // 트랜잭션 커밋
//                    transaction.commit();
//                } catch (Exception e) {
//                    if (transaction != null) {
//                        transaction.rollback();
//                    }
//                    throw e;
//                }
//            }
//        } else {
//            String logJson;
//            try {
//                logJson = objectMapper.writeValueAsString(httpAdapterExtraLog);
//            } catch (Exception e) {
//                logJson = "{ \"error\": \"parse error\" }";
//                defLogger.warn("HTTP Log File 적재 실패", e);
//            }
//            String logTypeHeader = String.format("%-10s", EAIFileLoggerJson.LogType.HTTHEADLOG.name());
//            String tableNameHeader = String.format("%-50s", "http_adapter_extra_log");
//            tranLogger.info(logTypeHeader + tableNameHeader + logJson);
//        }
//
//    }
//}
