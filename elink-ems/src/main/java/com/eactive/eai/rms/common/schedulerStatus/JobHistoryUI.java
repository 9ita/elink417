package com.eactive.eai.rms.common.schedulerStatus;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class JobHistoryUI {

	@JsonProperty("UUID")
	private String uuid;

	@JsonProperty("JOBNAME")
	private String jobName;

	@JsonProperty("INSTANCENAME")
	private String instanceName;

	@JsonProperty("STARTDATE")
	private String startDate;

	@JsonProperty("ENDDATE")
	private String endDate;

	@JsonProperty("STATUS")
	private String status;

}
