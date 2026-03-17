package com.eactive.eai.rms.onl.manage.comm.codeMan;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class CodeGroupUI {

	@JsonProperty("CDGROUP")
	private String cdGroup;

	@JsonProperty("CDGROUPDESC")
	private String cdGroupDesc;

	@JsonProperty("CHILDCNT")
	private Integer childCnt;

}
