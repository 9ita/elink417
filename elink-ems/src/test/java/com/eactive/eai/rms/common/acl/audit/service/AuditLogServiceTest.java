package com.eactive.eai.rms.common.acl.audit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.rms.common.acl.audit.config.AuditProperties;
import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.domain.AuditPoint;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;
import com.eactive.eai.rms.common.acl.audit.port.out.SaveAuditLogPort;
import com.eactive.eai.rms.common.acl.audit.port.out.SelectDetailAuditLogPort;
import com.eactive.eai.rms.common.acl.audit.port.out.SelectListAuditLogPort;

class AuditLogServiceTest {

	final SelectListAuditLogPort selectListAuditLogPort = mock(SelectListAuditLogPort.class);
	final SelectDetailAuditLogPort selectDetailAuditLogPort = mock(SelectDetailAuditLogPort.class);
	final SaveAuditLogPort saveAuditLogPort = mock(SaveAuditLogPort.class);
	@SuppressWarnings("unchecked")
	final Map<String, AuditPoint> auditPoints = mock(Map.class);

	final Map<String, AuditPoint> exceptAuditPoints = mock(Map.class);
	final AuditProperties auditProperties = mock(AuditProperties.class);

	final AuditLogService auditLogService = new AuditLogService(selectListAuditLogPort, selectDetailAuditLogPort,
			saveAuditLogPort, auditPoints, exceptAuditPoints, auditProperties);

	@Test
	void testSelectList() {
		LocalDateTime startDateTime = LocalDateTime.of(2024, 6, 10, 12, 0);
		LocalDateTime endDateTime = LocalDateTime.of(2024, 6, 11, 12, 0);
		Pageable pageable = Pageable.ofSize(2);
		SelectListAuditLogCommand command = new SelectListAuditLogCommand(null, null, null, null, startDateTime,
				endDateTime);
		// when
		auditLogService.selectList(pageable, command);

		then(selectListAuditLogPort).should(times(1)).findPage(pageable, command);
	}

	@Test
	void testSelectDetail() {
		Long id = 1L;
		AuditLog auditLog = new AuditLog(null, null, null, null, null);
		auditLog.setId(id);
		given(selectDetailAuditLogPort.getById(id)).willReturn(auditLog);

		// when
		AuditLog result = auditLogService.selectDetail(id);

		// then
		assertEquals(id, result.getId());
		then(selectDetailAuditLogPort).should(times(1)).getById(id);
	}

	@Test
	void testLog() {

		// given

		String systemCode = "EAI";
		String logType = "TestController";
		String command = "INSERT";
		String remoteAddress = "127.0.0.1";
		String userId = "testUser";
		String parameters = "param1=value1&param2=value2";

		AuditPoint auditPoint = new AuditPoint(systemCode, logType, command, logType);
		auditPoint.setLogTypeText("TestControllerText");
		given(auditPoints.get(AuditPoint.generateKey(logType, systemCode, command))).willReturn(auditPoint);

		auditLogService.log(systemCode, logType, command, remoteAddress, userId, parameters);

		verify(saveAuditLogPort)
				.save(argThat(auditLog -> auditLog.getSystemCode().equals(systemCode) &&
						auditLog.getLogType().equals(logType) &&
						auditLog.getCommand().equals(command) &&
						auditLog.getRemoteAddress().equals(remoteAddress) &&
						auditLog.getUserId().equals(userId) &&
						auditLog.getParameters().equals(parameters) &&
						auditLog.getLogTypeText().equals(auditPoint.getLogTypeText()) &&
						auditLog.getLastModifiedDate() != null));
	}
}
