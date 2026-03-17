package com.eactive.eai.rms.onl.manage.control.control;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ControlManUI {

	@JsonProperty("EAIBZWKDSTCD")
	private String eaibzwkdstcd;

	@JsonProperty("BZWKDSTICNAME")
	private String bzwkdsticname;

	@JsonProperty("EAISVCNAME")
	private String eaisvcname;

	@JsonProperty("EAISVCDESC")
	private String eaisvcdesc;

	@JsonProperty("EAICTRLDSTICCTNT")
	private String eaictrldsticctnt;

	@JsonProperty("EAICTRLDSTICCTNT2")
	private String eaictrldsticctnt2;

	@JsonProperty("STATUS")
	private String status;
	
	private String eaictrlname;
	
	@JsonProperty("RESULT")
	private String result;
	
	@JsonProperty("SEQ")
	private int seq;
	
}
