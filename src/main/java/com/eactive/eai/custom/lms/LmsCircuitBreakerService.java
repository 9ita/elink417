//package com.eactive.eai.custom.lms;
//
//import com.eactive.eai.custom.lms.support.CustomCircuitBreaker;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Service;
//
//import java.util.Map;
//
//@Service
//@Profile("lms")
//public class LmsCircuitBreakerService {
//
//    @Autowired
//    private LmsKafkaSend lmsKafkaSend;
//
//    @CustomCircuitBreaker(name = "lms", fallbackMethod = "fallback")
//    public void callExternalService(Map<String, Object> logEntry) {
//        lmsKafkaSend.sendMessage(logEntry);
//    }
//
//    public void fallback(Map<String, Object> logEntry, Throwable t) {
//        LmsBankSend.sendMessage(logEntry);
//    }
//}
