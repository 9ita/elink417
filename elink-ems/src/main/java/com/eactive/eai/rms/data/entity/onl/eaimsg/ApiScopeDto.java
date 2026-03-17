package com.eactive.eai.rms.data.entity.onl.eaimsg;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiScopeDto {

	@JsonProperty("EAISVCDESC")
	private String eaiSvcDesc;

	@JsonProperty("SCOPEID")
	private String scopeId;

	@JsonProperty("BZWKSVCKEYNAME")
	private String bzwkSvcKeyName;

	@JsonProperty("SCOPENAME")
	private String scopeName;

}
