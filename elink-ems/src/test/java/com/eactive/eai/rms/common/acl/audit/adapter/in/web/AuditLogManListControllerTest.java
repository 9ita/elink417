package com.eactive.eai.rms.common.acl.audit.adapter.in.web;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.eactive.eai.rms.EMSWebMvcTest;
import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogUseCase;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.login.LoginVo;
import com.eactive.eai.rms.common.util.CommonConstants;

@EMSWebMvcTest(controllers = { AuditLogManListController.class })
@Import({ AuditLogManListController.class, AuditLogManMapperImpl.class })
class AuditLogManListControllerTest {

	@Autowired
	MockMvc mockMvc;

	@MockBean
	SelectListAuditLogUseCase selectListAuditLogUseCase;

	@Autowired
	AuditLogManMapper auditLogManMapper;

	@MockBean
	ComboService comboService;

	@Test
	void testViewList() throws Exception {
		mockMvc
				.perform(get("/common/acl/audit/auditLogMan.view").sessionAttr(CommonConstants.LOGIN, new LoginVo()))
				.andExpect(status().isOk());
	}

	@Test
	void testSelectList() throws Exception {
		// given
		List<AuditLog> auditLogs = Arrays.asList(new AuditLog(null, null, null, null, null));
		Page<AuditLog> page = new PageImpl<>(auditLogs);

		given(selectListAuditLogUseCase
				.selectList(ArgumentMatchers.any(Pageable.class),
						ArgumentMatchers.any(SelectListAuditLogCommand.class)))
				.willReturn(page);

		given(comboService.getFromServiceType(null)).willReturn(new ArrayList<>());

		// when then
		mockMvc
				.perform(post("/common/acl/audit/auditLogMan.json")
						.param("cmd", "LIST")
						.param("page", "0")
						.param("size", "10")
						.param("searchStartYYYYMMDD", "20240610")
						.param("searchStartHHMM", "1200")
						.param("searchEndYYYYMMDD", "20240610")
						.param("searchEndHHMM", "2359")

						.accept("application/json"))
				.andExpect(status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.records").exists());
	}

}
