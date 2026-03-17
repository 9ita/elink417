package com.eactive.eai.rms.common.acl.monitoringCode.UI;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MonitoringCodeSearchPOPUI {

	@JsonProperty("CODE")
	private String code;

	@JsonProperty("CODEGROUP")
	private String codeGroup;

	@JsonProperty("CODENAME")
	private String codeName;

	private String searchCodeName;

}
