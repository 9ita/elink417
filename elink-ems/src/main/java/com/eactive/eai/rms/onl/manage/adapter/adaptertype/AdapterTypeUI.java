package com.eactive.eai.rms.onl.manage.adapter.adaptertype;

import java.util.List;

import org.apache.commons.lang3.builder.ToStringExclude;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdapterTypeUI {

	@JsonProperty("ADPTRCD")
	private String adptrCd;

	@JsonProperty("ADPTRNAME")
	private String adptrName;

	private String searchAdptrCd;

	@ToStringExclude
	private List<AdapterTypePropertyUI> gridData;

	public void setGridData(List<AdapterTypePropertyUI> adapterTypeProperties) {
		this.gridData = adapterTypeProperties;
	}
}
