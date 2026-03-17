package com.eactive.eai.rms.onl.manage.rule.layouttype;

import jakarta.validation.constraints.NotEmpty;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class LayoutTypeUI {

	@JsonProperty("LOUTPTRNNAME")
	@NotEmpty
	private String loutPtrnName;

	@JsonProperty("LOUTPTRNDESC")
	private String loutPtrnDesc;

	@JsonProperty("MSGLOUTCRETNCLSNAME")
	@NotEmpty
	private String msgLoutCretnClsName;
}
