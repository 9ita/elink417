package com.eactive.eai.common.b2bservice;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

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
@ComponentScan({ "com.eactive.eai.common.b2bservice" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.common.b2bservice" })
@EntityScan({ "com.eactive.eai.data.entity.onl.b2bservice" })
@Sql({ "/com/eactive/eai/common/b2bservice/init_tseaihe03.sql" })
class B2BServiceManagerTest {

	@Autowired
	B2BServiceManager b2bServiceManager;

	@Test
	void testStart() throws LifecycleException {
		// given

		// when
		b2bServiceManager.start();

		// then
		assertNotNull(b2bServiceManager.getAllKeys());
		assertTrue(b2bServiceManager.getAllKeys().length > 0);

	}

}
