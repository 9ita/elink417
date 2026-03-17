package com.eactive.eai.rms.onl.manage.authserver.scope;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ScopeUI {
	
	@JsonProperty("SCOPENAME")
	private String scopeName;
	
	@JsonProperty("CLASSIFICATION")
	private String classification;

	@JsonProperty("DESCRIPTION")
	private String description;
	
	@JsonProperty("SCOPEID")
	private String scopeId;
	
}
