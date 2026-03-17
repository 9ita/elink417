package com.eactive.eai.rms.common.comDomain;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class CommonDomainUI {

	@JsonProperty("DOMAINNM")
	private String domainNM;
	
	@JsonProperty("DOMAINOPTION")
	private String domainOption;
	
	@JsonProperty("DOMAINTYPE")
	private String domainType;
	
	@JsonProperty("DOMAINVAL")
	private String domainVal;
	
	private String searchDomType;
	
	private String searchDomOpt;
	
	private String searchDomainNM;
}
