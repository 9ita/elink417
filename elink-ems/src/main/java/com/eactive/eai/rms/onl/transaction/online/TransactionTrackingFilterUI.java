package com.eactive.eai.rms.onl.transaction.online;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class TransactionTrackingFilterUI {

	@JsonProperty("EAIBZWKDSTCD")
	private String eaibzwkdstcd;

	@JsonProperty("BZWKDSTICNAME")
	private String bzwkdsticname;

	@JsonProperty("CHK")
	private String chk;

}
