package com.eactive.eai.rms.onl.manage.adapter.adapter.ui;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdapterPropGroupUI {

	@JsonProperty("PRPTYGROUPNAME")
	private String prptygroupname;

	@JsonProperty("PRPTYGROUPDESC")
	private String prptygroupdesc;

	private List<AdapterPropUI> adapterProps;

}
