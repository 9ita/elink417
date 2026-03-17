package com.eactive.eai.rms.onl.manage.comm.property;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PropertyUI {
	
	@JsonProperty("PRPTYGROUPNAME")
	private String prptyGroupName;

	@JsonProperty("PRPTYNAME")
	private String prptyName;

	@JsonProperty("PRPTY2VAL")
	private String prpty2Val;
}
