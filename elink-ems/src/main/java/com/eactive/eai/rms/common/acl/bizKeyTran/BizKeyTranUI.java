package com.eactive.eai.rms.common.acl.bizKeyTran;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class BizKeyTranUI {

	@JsonProperty("EAIBZWKDSTCD")
	private String eaiBzwkDstcd;

	@JsonProperty("APCODE")
	private String apCode;

	private String searchEaiBzwkDstcd;

	private String searchApCode;
}
