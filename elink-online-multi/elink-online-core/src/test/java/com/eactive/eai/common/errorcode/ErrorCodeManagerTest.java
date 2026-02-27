package com.eactive.eai.common.errorcode;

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
import com.eactive.eai.data.CoreJPATestConfiguration;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = { CoreJPATestConfiguration.class })
@ComponentScan({ "com.eactive.eai.common.errorcode" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.common.errorcode" })
@EntityScan({ "com.eactive.eai.data.entity.onl.errorcode" })
@Sql({ "/com/eactive/eai/common/errorcode/init_tseaims01.sql" })
class ErrorCodeManagerTest {

	@Autowired
	ErrorCodeManager errorCodeManager;

	@Test
	void testStart() throws LifecycleException {
		// given

		// when
		errorCodeManager.start();

		// then
		assertTrue(errorCodeManager.getAllCodeMessages().size() > 0);
	}

}
