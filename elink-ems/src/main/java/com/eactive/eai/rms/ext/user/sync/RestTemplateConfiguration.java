package com.eactive.eai.rms.ext.user.sync;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfiguration {

	@Bean
	public SimpleClientHttpRequestFactory factory() {
		// 2026.03.12 Spring 6 호환성: HttpClient 4 의존 대신 기본 request factory로 타임아웃만 유지한다.
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(5000);
		factory.setReadTimeout(30000);
		return factory;
	}

	@Bean
	public RestTemplate restTemplate(SimpleClientHttpRequestFactory factory) {
		// 2026.03.12 Spring 6 호환성: 최소 변경으로 RestTemplate 사용 방식을 유지한다.
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.setRequestFactory(factory);
		return restTemplate;
	}
}
