package com.eactive.eai.rms.onl.manage.adapter.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = AdapterManServiceTest.class)
@ComponentScan("com.eactive.eai.data.entity.onl.adapter")
@EntityScan({ "com.eactive.eai.data.entity.onl.adapter" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = { "com.eactive.eai.data.entity.onl.adapter" })
class AdapterManServiceTest {

//	@Autowired
//	AdapterPropLoader adapterPropEntityService;

	@Test
	void testSelectAdapterPropInfo() {
//		adapterPropEntityService.findSnaAppcodeProps("testgroupname");
	}

}
