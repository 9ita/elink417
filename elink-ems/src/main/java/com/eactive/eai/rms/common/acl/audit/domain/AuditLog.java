package com.eactive.eai.rms.common.acl.audit.domain;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class AuditLog {

	private Long id;

	private final String systemCode;

	private final String logType;

	private final String command;

	private final String userId;

	private final String remoteAddress;

	private String logTypeText;

	private String parameters;

	private LocalDateTime lastModifiedDate;

	private Long modifiedMonth;

}
