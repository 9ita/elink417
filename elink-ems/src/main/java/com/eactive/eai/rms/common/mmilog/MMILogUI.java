package com.eactive.eai.rms.common.mmilog;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MMILogUI {

	@JsonProperty("MSGDPSTHMS")
	private String msgDpstHMS;

	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;

	@JsonProperty("VERINFO")
	private String verinfo;

	@JsonProperty("ACTIONTYPE")
	private String actionType;

	@JsonProperty("DEPLOYID")
	private String deployId;

	@JsonProperty("CONTENT")
	private String content;

	@JsonProperty("RESULTCD")
	private String resultCd;

	@JsonProperty("RESULTMSG")
	private String resultMsg;
}
