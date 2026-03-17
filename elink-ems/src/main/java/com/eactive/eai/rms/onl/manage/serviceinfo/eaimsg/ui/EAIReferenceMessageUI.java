package com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class EAIReferenceMessageUI {

	/** EAI서비스코드 */
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName; // eaisvcname -> eaiSvcName

	/** 서비스처리순서 */
	@JsonProperty("SVCPRCSSNO")
	private Integer svcPrcssNo; // svcprcssno -> svcPrcssNo

	/** 참조메세지번호 */
	@JsonProperty("REFMSGIDNO")
	private Integer refMsgIdNo; // refmsgidno -> refMsgIdNo

	/** 참조메시지ID명 */
	@JsonProperty("REFMSGIDNAME")
	private String refMsgIdName; // refmsgidname -> refMsgIdName
	
	@JsonProperty("LOUTDESC")
	private String loutDesc;

}
