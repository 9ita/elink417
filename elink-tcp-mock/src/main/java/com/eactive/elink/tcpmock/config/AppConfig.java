package com.eactive.elink.tcpmock.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AppConfig {

	@Bean(name = "callbackExecutor")
	public Executor callbackExecutor(TcpMockProperties properties) {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(properties.getCallback().getWorkerThreads());
		executor.setMaxPoolSize(properties.getCallback().getWorkerThreads());
		executor.setQueueCapacity(256);
		executor.setThreadNamePrefix("callback-worker-");
		executor.initialize();
		return executor;
	}
}
