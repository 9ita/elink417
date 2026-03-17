package com.eactive.eai.rms.common.property.UI;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MonitoringPropertyUI {
	
	@JsonProperty("PRPTYGROUPNAME")
	private String prptyGroupName;
	
	@JsonProperty("PRPTYNAME")
	private String prptyName;
	
	@JsonProperty("PRPTY2VAL")
	private String prpty2Val;
	
}
