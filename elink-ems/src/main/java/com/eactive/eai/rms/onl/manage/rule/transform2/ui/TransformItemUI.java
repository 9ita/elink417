package com.eactive.eai.rms.onl.manage.rule.transform2.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TransformItemUI {

	@JsonProperty("CNVSNNAME")
	private String cnvsnName;

	@JsonProperty("CNVSNRSULTITEMPATHNAME")
	private String cnvsnRsultItemPathName;

	@JsonProperty("CNVSNCMDNAME")
	private String cnvsncmdname;

	@JsonProperty("CNVSNITEMBASCVAL")
	private String cnvsnitembascval;

	@JsonProperty("CNVSNITEMSERNO")
	private Integer cnvsnitemserno;

}
