package com.eactive.eai.rms.onl.manage.control.log;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ControlLogServiceDto {

	// 업무별(공통)
	@JsonProperty("EAIBZWKDSTCD")
	private String eaibzwkdstcd;

	@JsonProperty("BZWKDSTICNAME")
	private String bzwkdsticname;

	// 서비스별
	@JsonProperty("EAISVCNAME")
	private String eaisvcname;

	@JsonProperty("EAISVCDESC")
	private String eaisvcdesc;

	// 대외기관코드별
	@JsonProperty("EAIOSIDINSTICD")
	private String eaiosidinsticd;

	@JsonProperty("INSTINAME")
	private String instiname;

	@JsonProperty("CNT")
	private String cnt;

}
