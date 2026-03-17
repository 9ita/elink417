package com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class StdMessageItemUI {

	/**
	 * 비표준메시지 서비스키
	 */
	@JsonProperty("BZWKSVCKEYNAME")
	private String bzwksvckeyname;

	/** 항목명 */
	@JsonProperty("COLUMNNAME")
	private String columnname;

	@JsonProperty("COLUMNVALUE")
	private String columnvalue;

}
