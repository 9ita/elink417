package com.eactive.eai.authserver.service;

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
@ComponentScan({ "com.eactive.eai.authserver" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = { "com.eactive.eai.authserver" })
@EntityScan({ "com.eactive.eai.data.entity.onl.authserver" })
@Sql({ "/com/eactive/eai/authserver/init_tseaiau01.sql", "/com/eactive/eai/authserver/init_tseaiau04.sql" })
class OAuth2ManagerTest {

	@Autowired
	OAuth2Manager oAuth2Manager;

	@Test
	void testStart() throws LifecycleException {
		// given

		// when
		oAuth2Manager.start();

		// then
		assertNotNull(oAuth2Manager.getApiScopeMap());
		assertTrue(oAuth2Manager.getApiScopeMap().size() > 0);
		assertNotNull(oAuth2Manager.getClientDeatilsStore());
		assertTrue(oAuth2Manager.getClientDeatilsStore().size() > 0);
	}
}
