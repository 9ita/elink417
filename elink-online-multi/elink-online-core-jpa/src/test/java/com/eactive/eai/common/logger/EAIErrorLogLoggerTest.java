package com.eactive.eai.common.logger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;
import java.util.Date;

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
import com.eactive.eai.data.entity.onl.logger.EAIErrorLog;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLog03;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLogId;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = EAIErrorLogLoggerTest.class)
@ComponentScan({ "com.eactive.eai.common.logger", "com.eactive.eai.data" })
@EntityScan("com.eactive.eai.data.entity.onl.logger")
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = { "com.eactive.eai.data",
		"com.eactive.eai.common.logger" })
class EAIErrorLogLoggerTest {

	@Autowired
	EAIErrorLogLogger eaiErrorLogEntityService;

	@Autowired
	ApplicationContext applicationContext;

	@Autowired
	EAIErrorLogLoggerRepository eaiErrorLogRepository;

	@Test
	void testSave() throws ParseException {
		// given
		EAIErrorLogId eaiErrorLogId = new EAIErrorLogId();
		eaiErrorLogId.setEaibzwkdstcd("TEST");
		eaiErrorLogId.setEaisvcserno("eai99a7b460bd-9059-46d4-8c34-2be1b3c6ac83");
		eaiErrorLogId.setLogprcssserno("100");
		eaiErrorLogId.setMsgdpstyms("20230613140854646");

		Date date = DateUtils.parseDate(eaiErrorLogId.getMsgdpstyms(), "yyyyMMddHHmmssSSS");

		// when
		assertFalse(eaiErrorLogEntityService.findById(EAIErrorLog03.class, eaiErrorLogId).isPresent());

		EAIErrorLog eaiErrorLog = (EAIErrorLog) applicationContext
				.getBean(RollingTable.class, EAIErrorLog.class, date.getTime());
		eaiErrorLog.setId(eaiErrorLogId);
		eaiErrorLogEntityService.save(eaiErrorLog);
		eaiErrorLogRepository.flush();

		// then
		assertTrue(eaiErrorLogEntityService.findById(EAIErrorLog03.class, eaiErrorLogId).isPresent());

	}

}
