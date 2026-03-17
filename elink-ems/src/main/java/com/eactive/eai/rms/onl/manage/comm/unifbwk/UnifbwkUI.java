package com.eactive.eai.rms.onl.manage.comm.unifbwk;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class UnifbwkUI {

	@JsonProperty("EAIBZWKDSTCD")
	private String eaiBzwkDstcd;
	
	@JsonProperty("BZWKDSTICNAME")
	private String bzwkDsticName;
	
	@JsonProperty("APPLCD")
	private String applCd;
	
	@JsonProperty("BZWKDSTICDESC")
	private String bzwkDsticDesc;
	
	@JsonProperty("TRACKASISKEY1NAME")
	private String trackAsisKey1Name;
	
	@JsonProperty("TRACKASISKEY2NAME")
	private String trackAsisKey2Name;
	
	@JsonProperty("RSEMPNAME")
	private String rsEmpName;
	
	@JsonProperty("RSPBLPSNCNTPCTNT")
	private String rsPblpsncntpcTnt;
	
	@JsonProperty("GROUPCOCD")
	private String groupCoCd;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonProperty("LAST_MOD_DTM")
	private LocalDateTime lastModDtm;
	
	@JsonProperty("DISCARDDATE")
	private String discardDate;
	
	@JsonProperty("INPUTDSTCD")
	private String inputDstCd;

}
