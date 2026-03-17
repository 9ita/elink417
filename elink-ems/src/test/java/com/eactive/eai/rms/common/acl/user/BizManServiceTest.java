package com.eactive.eai.rms.common.acl.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import com.eactive.eai.data.jpa.BaseRepositoryImpl;
import com.eactive.eai.rms.common.acl.user.ui.UserBizUI;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.UserBusinessService;
import com.eactive.eai.rms.data.entity.onl.unifbwk.UnifBwkTpService;

@DataJpaTest
@ContextConfiguration(classes = { BizManServiceTestConfig.class })
@ComponentScan({ "com.eactive.eai.rms.data.entity.onl.unifbwk", "com.eactive.eai.rms.data.entity.onl.bzwkdstcd",
		"com.eactive.eai.data.unifbwk" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
		"com.eactive.eai.rms.data.entity.onl.unifbwk", "com.eactive.eai.rms.data.entity.onl.bzwkdstcd",
		"com.eactive.eai.data.unifbwk" })
@EntityScan({ "com.eactive.eai.rms.data.entity.onl.unifbwk", "com.eactive.eai.rms.data.entity.onl.bzwkdstcd",
		"com.eactive.eai.data.entity.onl.unifbwk" })
@Sql({ "/com/eactive/eai/rms/common/acl/user/init_bizmanservicetest.sql" })
class BizManServiceTest {

	@MockBean
	BizDao dao;

	@Autowired
	BizManService bizManService;

	@Autowired
	UnifBwkTpService unifBwkTpService;

	@Autowired
	UserBusinessService userBusinessService;

	@Test
	void testSelectUserBizList() {
		UserBizUI userBizUi = new UserBizUI();
		userBizUi.setUserId("admin");
		userBizUi.setSearchBzwkName("");
		userBizUi.setChk("Y");
		bizManService.selectUserBizList(userBizUi);
	}

}

@Configuration
class BizManServiceTestConfig {

	@Bean
	public UserBizUIMapper userBizUIMapper() {
		return new UserBizUIMapperImpl();
	}

	@Bean
	public BizManService bizManService() {
		return new BizManService();
	}

}