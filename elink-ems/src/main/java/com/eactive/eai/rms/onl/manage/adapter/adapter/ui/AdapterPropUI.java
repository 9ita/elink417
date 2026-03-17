package com.eactive.eai.rms.onl.manage.adapter.adapter.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdapterPropUI {

	@JsonProperty("PRPTYGROUPNAME")
	private String prptygroupname;

	@JsonProperty("PRPTYNAME")
	private String prptyname;

	@JsonProperty("PRPTY2VAL")
	private String prpty2val;

	@JsonProperty("PRPTYDESC")
	private String adptrPrptyDesc;

	@JsonProperty("DMNKND")
	private String dmnKnd;

	@JsonProperty("DOMAINTYPE")
	private String domainType;

}
