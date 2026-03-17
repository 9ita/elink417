package com.eactive.eai.rms.common.acl.user.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class UserRoleUI {

	@JsonProperty("CHK")
	private String chk;

	@JsonProperty("ROLEID")
	private String roleId;

	@JsonProperty("ROLENAME")
	private String roleName;

	@JsonProperty("ROLEDESC")
	private String roleDesc;
}
