package com.eactive.eai.rms.common.mmilog;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MMILogUI {

	@JsonProperty("MSGDPSTHMS")
	private String msgDpstHMS;
	
	@JsonProperty("INTERFACEID")
	private String interfaceId;
	
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;
	
	@JsonProperty("EAISEVRDSTCD")
	private String eaiSevrDstcd;
	
	@JsonProperty("CNVSNNAME")
	private String cnvsnName;
	
	@JsonProperty("LOUTNAME")
	private String loutName;
	
	@JsonProperty("DEPLOYID")
	private String deployId;
	
	@JsonProperty("RETURNCD")
	private String returnCd;
	/////
	@JsonProperty("RESDSTCD")
	private String resDstcd;
	
	@JsonProperty("REQDSTCD")
	private String reqDstcd;
}
