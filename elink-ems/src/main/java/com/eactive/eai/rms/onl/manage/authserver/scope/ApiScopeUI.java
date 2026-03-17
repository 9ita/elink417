package com.eactive.eai.rms.onl.manage.authserver.scope;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ApiScopeUI {
	
	@JsonProperty("SCOPEID")
	private String scopeId;
	
	@JsonProperty("BZWKSVCKEYNAME")
	private String bzwkSvcKeyName;
	
	@JsonProperty("SCOPENAME")
	private String scopeName;
	
	@JsonProperty("EAISVCDESC")
	private String eaiSvcDesc;
	
}
