package com.eactive.eai.common.lifecycle.loader;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.ParseException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import com.eactive.eai.data.entity.onl.lifecycle.LifeCycle;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = LifeCycleLoaderTest.class)
@ComponentScan({ "com.eactive.eai.common.lifecycle.loader", "com.eactive.eai.data" })
@EntityScan("com.eactive.eai.data.entity.onl.lifecycle")
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.common.lifecycle.loader" })
class LifeCycleLoaderTest {

	@Autowired
	LifeCycleLoader lifeCycleLoader;

	@Test
	void testSave() throws ParseException {
		// given
		LifeCycle eaiLogId = new LifeCycle();
		eaiLogId.setLifecyclclsname("12");
		eaiLogId.setLifecyclusedstcd("234");
		eaiLogId.setLodinseq(1);

		// when
		assertFalse(lifeCycleLoader.findById(eaiLogId.getLifecyclclsname()).isPresent());

		lifeCycleLoader.save(eaiLogId);

		// then
		assertTrue(lifeCycleLoader.findById(eaiLogId.getLifecyclclsname()).isPresent());
	}

}
