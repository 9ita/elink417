//package com.eactive.eai.custom.lms;
//
//import io.github.resilience4j.circuitbreaker.CircuitBreaker;
//import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Service;
//
//@Service
//@Profile("lms")
//public class CircuitBreakerStateService {
//
//    @Autowired
//    private CircuitBreakerRegistry registry;
//
//    public void setState(String state, String name) {
//        CircuitBreaker circuitBreaker = registry.circuitBreaker(name);
//        switch (state) {
//            case "DISABLED":
//                circuitBreaker.transitionToDisabledState();
//                break;
//            case "METRICS_ONLY":
//                circuitBreaker.transitionToMetricsOnlyState();
//                break;
//            case "CLOSED":
//                circuitBreaker.transitionToClosedState();
//                break;
//            case "OPEN":
//                circuitBreaker.transitionToOpenState();
//                break;
//            case "FORCED_OPEN":
//                circuitBreaker.transitionToForcedOpenState();
//                break;
//            case "HALF_OPEN":
//                circuitBreaker.transitionToHalfOpenState();
//                break;
//
//        }
//    }
//
//    public String getState(String name){
//        CircuitBreaker circuitBreaker = registry.circuitBreaker(name);
//        return circuitBreaker.getState().name();
//    }
//}
