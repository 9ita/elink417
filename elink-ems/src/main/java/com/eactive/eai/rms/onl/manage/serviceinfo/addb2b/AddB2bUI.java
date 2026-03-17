package com.eactive.eai.rms.onl.manage.serviceinfo.addb2b;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data

public class AddB2bUI {
	@JsonProperty("CHNNLNM")
	private String chnnlNm;

	@JsonProperty("ENROLLED")
	private String enrolled;

	private String b2bChnnls;
	private String dataDstcd;
	private String serviceType;

}