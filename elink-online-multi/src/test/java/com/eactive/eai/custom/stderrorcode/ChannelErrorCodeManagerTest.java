package com.eactive.eai.custom.stderrorcode;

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
import com.eactive.eai.data.OnlineJPATestConfiguration;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;

@DataJpaTest
@ContextConfiguration(classes = { OnlineJPATestConfiguration.class })
@ComponentScan({ "com.eactive.eai.custom.stderrorcode" })
@EnableJpaRepositories(repositoryBaseClass = BaseRepositoryImpl.class, basePackages = {
      "com.eactive.eai.custom.stderrorcode" })
@EntityScan({ "com.eactive.eai.data.entity.custom.stderrorcode" })
@Sql({ "/com/eactive/eai/custom/stderrorcode/init_tseaimx06.sql" })
class ChannelErrorCodeManagerTest {

   @Autowired
   ChannelErrorCodeManager channelErrorCodeManager;

   @Test
   void testStart() throws LifecycleException {
      // given

      // when
      channelErrorCodeManager.start();
      
      // then
      assertTrue(channelErrorCodeManager.getChannelErrorCode("BCIO00000_ITR") != null);
      assertTrue(channelErrorCodeManager.getChannelErrorCode("BCIO00009_MOB") == null);
   }

}
