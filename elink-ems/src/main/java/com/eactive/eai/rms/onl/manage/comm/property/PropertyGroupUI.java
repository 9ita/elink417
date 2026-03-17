package com.eactive.eai.rms.onl.manage.comm.property;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PropertyGroupUI {

	@JsonProperty("PRPTYGROUPNAME")
	private String prptyGroupName;

	@JsonProperty("PRPTYGROUPDESC")
	private String prptyGroupDesc;
	
	private String searchPrptyGroupName;
	private String searchPrptyGroupDesc;
	private String searchPrptyName;
	private String searchPrpty2Val;
	
	private List<PropertyUI> gridData;
	
	public void setGridData(List<PropertyUI> props) {
		this.gridData = props;
	}
}
