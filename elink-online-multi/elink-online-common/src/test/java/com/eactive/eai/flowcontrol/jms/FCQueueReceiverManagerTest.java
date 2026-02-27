package com.eactive.eai.flowcontrol.jms;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.BDDMockito.given;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.data.CommonJPATestConfiguration;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;;

@DataJpaTest
@ContextConfiguration(classes = { CommonJPATestConfiguration.class })
@ComponentScan({ "com.eactive.eai.flowcontrol.jms" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.flowcontrol.jms" })
@EntityScan({ "com.eactive.eai.data.entity.onl.flowcontrol.jms" })
@Sql({ "/com/eactive/eai/flowcontrol/jms/init_tseaiqm02.sql" })
class FCQueueReceiverManagerTest {
	@Autowired
	FCQueueReceiverManager fcQueueReceiverManager;

	@MockBean
	EAIServerManager eaiServerManager;

	@Test
	void getAllReceivers() throws LifecycleException {
		// given
		given(eaiServerManager.getLocalServerName()).willReturn("fepSvr11");
		// when
		fcQueueReceiverManager.start();

		// then
		assertNotNull(fcQueueReceiverManager.getAllFCQueueReceiverVos());
		assertTrue(fcQueueReceiverManager.getAllFCQueueReceiverVos().size() > 0);
	}

}
