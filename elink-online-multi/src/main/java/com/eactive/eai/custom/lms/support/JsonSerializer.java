//package com.eactive.eai.custom.lms.support;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.apache.kafka.common.serialization.Serializer;
//
//import java.util.Map;
//
//public class JsonSerializer<T> implements Serializer<T> {
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Override
//    public void configure(Map<String, ?> configs, boolean isKey) {
//        // 설정이 필요한 경우 여기에 추가
//    }
//
//    @Override
//    public byte[] serialize(String topic, T data) {
//        try {
//            return objectMapper.writeValueAsBytes(data);
//        } catch (Exception e) {
//            throw new RuntimeException("Error serializing JSON message", e);
//        }
//    }
//
//    @Override
//    public void close() {
//        // 리소스 정리가 필요한 경우 여기에 추가
//    }
//}