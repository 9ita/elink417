package com.eactive.eai.rms.common.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestWrapperTest {

	@Mock
	private HttpServletRequest servletRequest;
	@InjectMocks
	private RequestWrapper requestWrapper;

	@Test
	void testCleanXSS() {
		// given
		given(servletRequest.getParameter("desc")).willReturn("Description");
		given(servletRequest.getParameter("desc1")).willReturn("Descript");
		given(servletRequest.getParameter("desc2")).willReturn("scription");
		given(servletRequest.getParameter("desc3")).willReturn("!script&");
		given(servletRequest.getParameter("script")).willReturn("2 script 1");

		// when 2 script 1
		String desc = requestWrapper.getParameter("desc");
		String desc1 = requestWrapper.getParameter("desc1");
		String desc2 = requestWrapper.getParameter("desc2");
		String script1 = requestWrapper.getParameter("desc3");
		String script2 = requestWrapper.getParameter("script");

		// then
		assertThat(desc).isEqualTo("Description");
		assertThat(desc1).isEqualTo("Descript");
		assertThat(desc2).isEqualTo("scription");
		assertThat(script1).isEqualTo("!&#38;");
		assertThat(script2).isEqualTo("2  1");
	}
}
