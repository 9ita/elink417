package com.eactive.eai.rms.common.acl.user.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class UserBizUI {

	private String userId;

	@JsonProperty("BIZCODE")
	private String bizCode;

	@JsonProperty("BIZNAME")
	private String bizName;

	@JsonProperty("BIZDESC")
	private String bizDesc;

	@JsonProperty("SAVETYPE")
	private String saveType;

	private String searchBzwkName;

	private String targetGridYn;

	@JsonProperty("CHK")
	private String chk;
}
