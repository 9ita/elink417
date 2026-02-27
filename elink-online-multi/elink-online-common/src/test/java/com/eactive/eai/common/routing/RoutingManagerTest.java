package com.eactive.eai.common.routing;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import com.eactive.eai.common.lifecycle.LifecycleException;
import com.eactive.eai.data.CommonJPATestConfiguration;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = { CommonJPATestConfiguration.class })
@ComponentScan({ "com.eactive.eai.common.routing" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.common.routing" })
@EntityScan({ "com.eactive.eai.data.entity.onl.routing" })
@Sql({ "/com/eactive/eai/common/routing/init_tseaifr02.sql" })
class RoutingManagerTest {

	@Autowired
	RoutingManager routingManager;

	@Test
	void testStart() throws LifecycleException {
		// given

		// when
		routingManager.start();

		// then
		assertTrue(routingManager.getAllRoutingNames().length > 0);
	}

}
