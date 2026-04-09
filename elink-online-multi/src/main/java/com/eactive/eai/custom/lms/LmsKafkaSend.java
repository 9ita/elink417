//package com.eactive.eai.custom.lms;
//
//import com.eactive.eai.common.util.Logger;
//import com.eactive.eai.custom.lms.support.JsonSerializer;
//import org.apache.kafka.clients.producer.KafkaProducer;
//import org.apache.kafka.clients.producer.ProducerConfig;
//import org.apache.kafka.clients.producer.ProducerRecord;
//import org.apache.kafka.common.serialization.StringSerializer;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Service;
//
//import jakarta.annotation.PostConstruct;
//import jakarta.annotation.PreDestroy;
//import java.util.Map;
//import java.util.Properties;
//
///** 
//* 1. 湲곕뒫 : 移댁뭅??諭낇겕 ?듯빀濡쒓퉭 Service
//* 2. 泥섎━ 媛쒖슂 : 
//*     - 移댁뭅??諭낇겕 ?듯빀濡쒓퉭   
//*         
//* 3. 二쇱쓽?ы빆 
//*/
//
//@Service
//@Profile("lms")
//public class LmsKafkaSend {
//	
//    private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//
//	private KafkaProducer<String, Map<String, Object>> producer;
//
//	@Value("${lms.kafka.bootstrap-servers:#{null}}")
//	private String bootstrapServers;
//
//	@Value("${lms.kafka.properties.security.protocol:#{null}}")
//	private String securityProtocol;
//
//	@Value("${lms.kafka.properties.sasl.mechanism:#{null}}")
//	private String saslMechanism;
//
//	@Value("${lms.kafka.properties.sasl.jaas.config:#{null}}")
//	private String saslJaasConfig;
//
//	@PostConstruct
//	public void init() {
//
//		Properties props = new Properties();
//		props.put("bootstrap.servers", bootstrapServers);
//		props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//		props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,  JsonSerializer.class);
//
//
//		if (securityProtocol != null) {
//			props.put("security.protocol", securityProtocol);
//		}
//		if (saslMechanism != null) {
//			props.put("sasl.mechanism", saslMechanism);
//		}
//		if (saslJaasConfig != null) {
//			props.put("sasl.jaas.config", saslJaasConfig);
//		}
//		logger.debug("bootstrap.servers=" + bootstrapServers);
//		logger.debug("security.protocol=" + securityProtocol);
//		logger.debug("sasl.mechanism=" + saslMechanism);
//		logger.debug("sasl.jaas.config=" + saslJaasConfig);
//		this.producer = new KafkaProducer<>(props);
//	}
//
//	public void sendMessage( Map<String, Object> logEntry) {
//		ProducerRecord<String, Map<String, Object>> lms_record = new ProducerRecord<>("lms.log-send", null,logEntry);
//		producer.send(lms_record);
//	}
//
//	@PreDestroy
//	public void close() {
//		if (producer != null) {
//			producer.close();
//		}
//	}
//}
//
//

