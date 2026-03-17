package com.eactive.eai.rms.onl.manage.rule.layout.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class LayoutEffect {

	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;

	@JsonProperty("EAISVCDESC")
	private String eaiSvcDesc;

	@JsonProperty("EAISVCSEVRDSTCD")
	private String eaiSvcSevrDstcd;

	@JsonProperty("CNVSNNAME")
	private String cnvsnName;

	@JsonProperty("CNVSNDESC")
	private String cnvsnDesc;

	@JsonProperty("SOURCRSULTDSTCD")
	private String sourcRsultDstcd;

	@JsonProperty("TRANSEVRDSTCD")
	private String tranSevrDstcd;

}
