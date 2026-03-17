package com.eactive.eai.rms.common.acl.user.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class UserServicetypeUI {

	@JsonProperty("NAME")
	private String useServiceType;

	@JsonProperty("DESC")
	private String desc;

	@JsonProperty("CHK")
	private String chk;

	private String targetGridYn;

}
