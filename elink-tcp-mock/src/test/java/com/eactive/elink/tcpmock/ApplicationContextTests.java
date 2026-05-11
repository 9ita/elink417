package com.eactive.elink.tcpmock;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
		"elink.tcp-mock.lifecycle.auto-start=false",
		"spring.datasource.url=jdbc:h2:mem:tcpmock;DB_CLOSE_DELAY=-1",
		"elink.tcp-mock.callback.target-host=test-callback-host",
		"elink.tcp-mock.callback.worker-threads=2"
})
class ApplicationContextTests {

	@Autowired
	private TcpMockProperties properties;

	@Autowired
	private Executor callbackExecutor;

	@Test
	void contextLoads() {
		assertThat(properties.getLifecycle().isAutoStart()).isFalse();
		assertThat(properties.getCallback().getTargetHost()).isEqualTo("test-callback-host");
		assertThat(properties.getCallback().getWorkerThreads()).isEqualTo(2);
		assertThat(callbackExecutor).isInstanceOf(ThreadPoolTaskExecutor.class);
		assertThat(((ThreadPoolTaskExecutor) callbackExecutor).getCorePoolSize()).isEqualTo(2);
	}
}
