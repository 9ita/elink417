package com.eactive.eai.common.logger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;
import java.util.Date;

import jakarta.persistence.EntityManagerFactory;

import org.apache.commons.lang3.time.DateUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILog03;
import com.eactive.eai.data.entity.onl.logger.EAILogId;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = EAILogLoggerTest.class)
@ComponentScan({ "com.eactive.eai.common.logger", "com.eactive.eai.data" })
@EntityScan({ "com.eactive.eai.data.entity.onl.logger" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = { "com.eactive.eai.data",
		"com.eactive.eai.common.logger", "com.eactive.eai.data.server" })
class EAILogLoggerTest {

	@Autowired
	EntityManagerFactory entityManagerFactory;

	@Autowired
	EAILogLogger eaiLogEntityService;

	@Autowired
	EAILogLoggerRepository eaiLogRepository;

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void testSave() throws ParseException {
		// given
		EAILogId eaiLogId = new EAILogId();
		eaiLogId.setEaibzwkdstcd("TEST");
		eaiLogId.setEaisvcserno("eai99a7b460bd-9059-46d4-8c34-2be1b3c6ac83");
		eaiLogId.setLogprcssserno("100");
		eaiLogId.setMsgdpstyms("20230613140854646");

		Date date = DateUtils.parseDate(eaiLogId.getMsgdpstyms(), "yyyyMMddHHmmssSSS");

		// when
		assertFalse(eaiLogEntityService.findById(EAILog03.class, eaiLogId).isPresent());

		EAILog eaiLog = (EAILog) applicationContext.getBean(RollingTable.class, EAILog.class, date.getTime());
		eaiLog.setId(eaiLogId);

		eaiLogEntityService.save(eaiLog);
		eaiLogRepository.flush();

		// then
		assertTrue(eaiLogEntityService.findById(EAILog03.class, eaiLogId).isPresent());
	}

}
