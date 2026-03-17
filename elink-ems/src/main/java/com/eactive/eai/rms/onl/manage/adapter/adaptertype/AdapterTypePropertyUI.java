package com.eactive.eai.rms.onl.manage.adapter.adaptertype;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdapterTypePropertyUI {

	@JsonProperty("ADPTRCD")
	private String adptrCd;

	@JsonProperty("ADPTRIODSTCD")
	private String addAdptrIoDstCd;

	@JsonProperty("ADPTRPRPTYNAME")
	private String addAdptrPrptyName;

	@JsonProperty("ADPTRPRPTYDESC")
	private String addAdptrPrptyDesc;

	@JsonProperty("DMNKND")
	private String DMNKND;

}
