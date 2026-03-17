package com.eactive.eai.rms.common.acl.audit.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.eactive.eai.rms.EMSWebMvcTest;
import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.port.in.IsAuditableUsecase;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectDetailAuditLogUseCase;

@EMSWebMvcTest(controllers = { AuditLogManDetailController.class })
@Import({ AuditLogManDetailController.class, AuditLogManMapperImpl.class })
class AuditLogManDetailControllerTest {

	@Autowired
	MockMvc mockMvc;

	@MockBean
	SelectDetailAuditLogUseCase selectDetailAuditLogUseCase;

	@MockBean
	IsAuditableUsecase isAuditableUsecase;

	@Autowired
	AuditLogManMapper auditLogManMapper;

	@Test
	void testViewDetail() throws Exception {
		mockMvc.perform(get("/common/acl/audit/auditLogMan.view").param("cmd", "DETAIL")).andExpect(status().isOk());
	}

	@Test
	void testSelectDetail() throws Exception {
		// given
		AuditLog auditLog = new AuditLog("EAI", null, null, null, null);
		auditLog.setId(2l);
		BDDMockito.given(selectDetailAuditLogUseCase.selectDetail(auditLog.getId())).willReturn(auditLog);

		mockMvc
				.perform(post("/common/acl/audit/auditLogMan.json")
						.param("cmd", "DETAIL")
						.param("logSeqNo", String.valueOf(auditLog.getId()))
						.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.systemCode").value("EAI"));
	}

}
