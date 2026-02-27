//package com.eactive.eai.custom.lms;
//
//import com.eactive.eai.custom.lms.support.YamlPropertySourceFactory;
//import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
//import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
//import org.springframework.context.annotation.*;
//import org.springframework.core.env.Environment;
//
//import java.time.Duration;
//@Profile("lms")
//@Configuration
//@EnableAspectJAutoProxy
//@PropertySource(value = "classpath:application-${eai.systemmode}.yml", factory = YamlPropertySourceFactory.class)
//public class CircuitConfig {
//
//    @Bean
//    public CircuitBreakerRegistry circuitBreakerRegistry(Environment env) {
//        CircuitBreakerConfig circuitBreakerConfig = CircuitBreakerConfig.custom()
//                .failureRateThreshold(env.getProperty("resilience4j.circuitbreaker.instances.lms.failureRateThreshold", Float.class))
//                .ringBufferSizeInClosedState(env.getProperty("resilience4j.circuitbreaker.instances.lms.ringBufferSizeInClosedState", Integer.class))
//                .ringBufferSizeInHalfOpenState(env.getProperty("resilience4j.circuitbreaker.instances.lms.ringBufferSizeInHalfOpenState", Integer.class))
//                .waitDurationInOpenState(Duration.parse("PT" + env.getProperty("resilience4j.circuitbreaker.instances.lms.waitDurationInOpenState")))
//                .build();
//
//        return CircuitBreakerRegistry.of(circuitBreakerConfig);
//    }
//}
