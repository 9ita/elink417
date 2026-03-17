package com.eactive.eai.rms.common.acl.audit.adapter.in.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import com.eactive.eai.rms.common.acl.audit.port.in.IsAuditableUsecase;
import com.eactive.eai.rms.common.acl.audit.port.in.SaveAuditLogUseCase;
import com.eactive.eai.rms.common.login.LoginVo;
import com.eactive.eai.rms.common.util.CommonConstants;

class AuditLogInterceptorTest {

	private AuditLogInterceptor auditLogInterceptor;
	private SaveAuditLogUseCase saveAuditLogUseCase;
	private IsAuditableUsecase isAuditableUsecase;

	@BeforeEach
	public void setUp() {
		saveAuditLogUseCase = mock(SaveAuditLogUseCase.class);
		isAuditableUsecase = mock(IsAuditableUsecase.class);
		auditLogInterceptor = new AuditLogInterceptor(saveAuditLogUseCase, isAuditableUsecase);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Test
	void testPreHandle_withValidLoginVo() throws Exception {
		// given - http
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		HttpSession session = request.getSession();
		LoginVo loginVo = new LoginVo();
		loginVo.setUserId("testUser");
		String command = "INSERT";
		String remoteAddr = "127.0.0.1";
		String serviceType = "EAI";
		String logType = "TestController";
		session.setAttribute(CommonConstants.LOGIN, loginVo);
		request.setParameter("cmd", command);
		request.setParameter("serviceType", serviceType);
		request.setRemoteAddr(remoteAddr);

		HandlerMethod handlerMethod = mock(HandlerMethod.class);
		given(handlerMethod.getBeanType()).willReturn((Class) TestController.class);
		given(isAuditableUsecase.isAuditable()).willReturn(true);
		given(isAuditableUsecase.isAuditableAuditPoint(loginVo.getUserId(), command, "TestController", "EAI")).willReturn(true);

		// when
		boolean result = auditLogInterceptor.preHandle(request, response, handlerMethod);

		assertTrue(result);
		// times 1
		verify(saveAuditLogUseCase, times(1))
				.log(eq(serviceType), eq(logType), eq(command), eq(remoteAddr), eq(loginVo.getUserId()), anyString());

	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Test
	void testPreHandle_withNoLoginVo() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();

		request.setParameter("cmd", "INSERT");
		request.setParameter("serviceType", "EAI");
		request.setRemoteAddr("127.0.0.1");

		HandlerMethod handlerMethod = mock(HandlerMethod.class);
		given(handlerMethod.getBeanType()).willReturn((Class) TestController.class);

		boolean result = auditLogInterceptor.preHandle(request, response, handlerMethod);

		assertTrue(result);
		// never
		verify(saveAuditLogUseCase, never())
				.log(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
	}

	static class TestController {
		// Test controller for mock
	}

}
