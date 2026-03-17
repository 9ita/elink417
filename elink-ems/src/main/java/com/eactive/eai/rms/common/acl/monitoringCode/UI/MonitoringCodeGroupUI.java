package com.eactive.eai.rms.common.acl.monitoringCode.UI;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MonitoringCodeGroupUI {

	@JsonProperty("CDGROUP")
	private String cdGroup;

	@JsonProperty("CDGROUPDESC")
	private String cdGroupDesc;

	@JsonProperty("CHILDCNT")
	private Integer childCnt;

}
