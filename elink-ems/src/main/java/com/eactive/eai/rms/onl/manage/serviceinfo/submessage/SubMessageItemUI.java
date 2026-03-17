package com.eactive.eai.rms.onl.manage.serviceinfo.submessage;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class SubMessageItemUI {

	/** SUB메시지 서비스키 */
	@JsonProperty("BZWKSVCKEYNAME")
	private String bzwkSvcKeyName;

	/** 항목명 */
	@JsonProperty("COLUMNNAME")
	private String columnname;

	/** 항목값 */
	@JsonProperty("COLUMNVALUE")
	private String columnvalue;
}
