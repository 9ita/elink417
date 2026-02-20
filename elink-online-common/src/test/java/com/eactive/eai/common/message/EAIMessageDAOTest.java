package com.eactive.eai.common.message;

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

import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.data.CommonJPATestConfiguration;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = { CommonJPATestConfiguration.class })
@ComponentScan({ "com.eactive.eai.common.message" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.common.message" })
@EntityScan({ "com.eactive.eai.data.entity.onl.message" })
@Sql({ "/com/eactive/eai/common/message/init_tseaihe01.sql", "/com/eactive/eai/common/message/init_tseaihe02.sql",
		"/com/eactive/eai/common/message/init_tseaifr01.sql", "/com/eactive/eai/common/message/init_tseaims02.sql" })
class EAIMessageDAOTest {
	@Autowired
	EAIMessageDAO eaiMessageDAO;

	@Test
	void getAllEAIMessages() throws DAOException {
		// given

		// when
		eaiMessageDAO.getAllEAIMessages();

		// then
		assertNotNull(eaiMessageDAO.getAllEAIMessages());
		assertTrue(eaiMessageDAO.getAllEAIMessages().size() > 0);

	}

	@Test
	void getEAIMessagesByCode() throws DAOException {
		// given
		String code = "EDDMIAS00000028S1";
		// when
		eaiMessageDAO.getEAIMessagesByCode(code);

		// then
		assertNotNull(eaiMessageDAO.getEAIMessagesByCode(code));
		assertTrue(eaiMessageDAO.getEAIMessagesByCode(code).getEAISvcCd().length() > 0);

	}

}
