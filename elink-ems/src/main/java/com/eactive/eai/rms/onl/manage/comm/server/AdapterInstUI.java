package com.eactive.eai.rms.onl.manage.comm.server;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdapterInstUI {

	@JsonProperty("ADPTRBZWKGROUPNAME")
	private String adptrBzwkGroupName;

}
