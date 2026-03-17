package com.eactive.eai.rms.common.property.UI;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MonitoringPropertyGroupUI {
	
	@JsonProperty("PRPTYGROUPNAME")
	private String prptyGroupName;
	
	@JsonProperty("PRPTYGROUPDESC")
	private String prptyGroupDesc;
	
	private String searchPrptyGroupName;
	private String searchPrptyGroupDesc;

	private List<MonitoringPropertyUI> gridData;
	
	public void setGridData(List<MonitoringPropertyUI> monitoringProperties) {
		this.gridData = monitoringProperties;
	}
}
