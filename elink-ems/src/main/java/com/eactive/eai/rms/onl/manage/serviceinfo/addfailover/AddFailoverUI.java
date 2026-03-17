package com.eactive.eai.rms.onl.manage.serviceinfo.addfailover;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data

public class AddFailoverUI {
	@JsonProperty("CHNNLNM")
	private String chnnlNm;

	@JsonProperty("ENROLLED")
	private String enrolled;

	private String prpty2Val;
	private String dataDstcd;
	private String serviceType;

}