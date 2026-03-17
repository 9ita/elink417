package com.eactive.eai.rms.onl.manage.control.history;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ControlHistoryManUI {

	@JsonProperty("EAICTRLNAMEDSTCD")
	private String eaictrlnamedstcd;

	@JsonProperty("EAICTRLNAME")
	private String eaictrlname;
	
	@JsonProperty("EAICTRLDESC")
	private String eaictrldesc;
	
	@JsonProperty("EAICTRLDSTICCTNT")
	private String eaictrldsticctnt;

	@JsonProperty("CTRLPRCSSYMS")
	private String ctrlprcssyms;

	@JsonProperty("CTRLPRCSSNAME")
	private String ctrlprcssname;

	@JsonProperty("CTRLREVOCYMS")
	private String ctrlrevocyms;

	@JsonProperty("REVOCPRCSSNAME")
	private String revocprcssname;
	
}
