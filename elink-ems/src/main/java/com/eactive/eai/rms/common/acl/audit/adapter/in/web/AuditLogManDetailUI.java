package com.eactive.eai.rms.common.acl.audit.adapter.in.web;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data

public class AuditLogManDetailUI {

	private Long id;

	private String systemCode;

	private String logTypeText;

	private String command;

	private String remoteAddress;

	private String message;

	private String parameters;

	private String userId;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastModifiedDate;

}
