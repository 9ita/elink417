package com.eactive.eai.rms.common.scheduler.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class JobDataUI {

	@JsonProperty("JOBNAME")
	private String jobName;

	@JsonProperty("DATAKEY")
	private String dataKey;

	@JsonProperty("DATAVALUE")
	private String dataValue;
}
