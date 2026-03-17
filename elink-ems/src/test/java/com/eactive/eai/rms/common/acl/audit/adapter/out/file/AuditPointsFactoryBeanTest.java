package com.eactive.eai.rms.common.acl.audit.adapter.out.file;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

import jakarta.servlet.ServletContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockServletContext;

import com.eactive.eai.rms.common.acl.audit.config.AuditProperties;
import com.eactive.eai.rms.common.acl.audit.domain.AuditPoint;

class AuditPointsFactoryBeanTest {

	AuditPointsFactoryBean auditPointsFactoryBean;
	ServletContext servletContext;
	String filePath = "/WEB-INF/auditpoints.txt";

	@BeforeEach
	void setUp() throws Exception {
		servletContext = new MockServletContext();

		// Mocking getResourceAsStream to return a ByteArrayInputStream
		InputStream inputStream = new ByteArrayInputStream(
				("UserManController_사용자관리_EAI,FEP_INSERT,UPDATE,DELETE.\n").getBytes());
		servletContext = Mockito.spy(servletContext);
		doReturn(inputStream).when(servletContext).getResourceAsStream(filePath);

		AuditProperties auditProperties = mock(AuditProperties.class);

		given(auditProperties.getFilepath()).willReturn(filePath);
		given(auditProperties.isAuditable()).willReturn(true);

		auditPointsFactoryBean = new AuditPointsFactoryBean(servletContext, auditProperties);
	}

	@Test
	void testGetObject() throws Exception {
		Map<String, AuditPoint> auditPoints = auditPointsFactoryBean.getObject();

		assertNotNull(auditPoints);
		assertEquals(6, auditPoints.size());

		AuditPoint auditPoint1 = auditPoints.get("UserManController_EAI_INSERT");
		assertNotNull(auditPoint1);
		assertEquals("UserManController", auditPoint1.getLogType());
		assertEquals("EAI", auditPoint1.getSystemCode());
		assertEquals("INSERT", auditPoint1.getCommand());
		assertEquals("사용자관리", auditPoint1.getLogTypeText());

		AuditPoint auditPoint2 = auditPoints.get("UserManController_FEP_INSERT");
		assertNotNull(auditPoint2);
		assertEquals("UserManController", auditPoint2.getLogType());
		assertEquals("FEP", auditPoint2.getSystemCode());
		assertEquals("INSERT", auditPoint2.getCommand());
		assertEquals("사용자관리", auditPoint2.getLogTypeText());

		AuditPoint auditPoint3 = auditPoints.get("UserManController_EAI_UPDATE");
		assertNotNull(auditPoint3);
		assertEquals("UserManController", auditPoint3.getLogType());
		assertEquals("EAI", auditPoint3.getSystemCode());
		assertEquals("UPDATE", auditPoint3.getCommand());
		assertEquals("사용자관리", auditPoint3.getLogTypeText());
	}
}
