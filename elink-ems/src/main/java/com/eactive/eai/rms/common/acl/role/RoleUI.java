package com.eactive.eai.rms.common.acl.role;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RoleUI {

	@JsonProperty("ROLEID")
	private String roleId;

	@JsonProperty("ROLENAME")
	private String roleName;

	@JsonProperty("ROLEDESC")
	private String roleDesc;

	@JsonProperty("USEYN")
	private String useYn;

	@JsonProperty("ROLESCREEN")
	private String roleScreen;

	private String searchRoleId;

	private String searchUseYn;

	private String searchRoleName;
}
