package com.eactive.eai.rms.onl.manage.rule.transform2.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TransformSourceResultUI {

	@JsonProperty("CNVSNNAME")
	private String cnvsnName;

	@JsonProperty("LOUTNAME")
	private String loutName;

	@JsonProperty("SOURCRSULTDSTCD")
	private String sourcRsultDstcd;

	@JsonProperty("LOUTDESC")
	private String loutDesc;

	@JsonProperty("EAISEVRDSTCD")
	private String eaiSevrDstcd;

	@JsonProperty("LOUTPTRNNAME")
	private String loutPtrnName;
}
