package com.eactive.eai.rms.common.acl.audit.adapter.in.web;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AuditLogManSelectListUI {

	private Long id;

	@JsonProperty("LOGAMNDHMS")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastModifiedDate;

	private String systemCode;

	@JsonProperty("USERID")
	private String userId;

	@JsonProperty("LOGTYPETEXT")
	private String logTypeText;

	@JsonProperty("REMOTEADDRESS")
	private String remoteAddress;

	private String command;

	@JsonProperty("LOGMSG")
	private String message;

}
