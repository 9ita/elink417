package com.eactive.eai.common.server.loader;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import com.eactive.eai.data.CoreJPATestConfiguration;
import com.eactive.eai.data.entity.onl.server.EAIServer;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = CoreJPATestConfiguration.class)
@ComponentScan("com.eactive.eai.common.server")
@EntityScan("com.eactive.eai.data.entity.onl.server")
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.common.server" })
class EAIServerEntityServiceTest {

	@Autowired
	EAIServerLoader eaiServerEntityService;

	@Test
	void testCheckConnection() {
		// given
		EAIServer eaiServer = new EAIServer();
		eaiServer.setEaisevrinstncname("test");
		eaiServer.setEaisevrip("test");
		eaiServerEntityService.save(eaiServer);

		// when
		Boolean connected = eaiServerEntityService.checkConnection();
		// then
		assertThat(connected).isTrue();
	}

}
