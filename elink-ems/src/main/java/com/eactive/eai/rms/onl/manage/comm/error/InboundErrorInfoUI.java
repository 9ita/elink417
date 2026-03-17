package com.eactive.eai.rms.onl.manage.comm.error;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class InboundErrorInfoUI {

	/** EAI서비스일련번호 */
	@JsonProperty("EAISVCSERNO")
	private String eaiSvcSerno;

	/** 어댑터업무그룹명 */
	@JsonProperty("ADPTRBZWKGROUPNAME")
	private String adptrBzwkGroupName;

	/** 에러구분코드 */
	@JsonProperty("EAIERRDSTCD")
	private String eaiErrDstCd;

	/** 에러코드 */
	@JsonProperty("EAIERRCD")
	private String eaiErrCd;

	/** 에러내용 */
	@JsonProperty("EAIERRCTNT")
	private String eaiErrCtnt;

	/** 에러발생시각 */
	@JsonProperty("ERROCCURHMS")
	private String errOccurHms;

	/** 업무메시지 내용 */
	@JsonProperty("BZWKDATACTNT")
	private String bzwkDataCtnt;

	/** EAI서버인스턴스명 */
	@JsonProperty("EAISEVRINSTNCNAME")
	private String eaiSevrInstncName;

	/** EAI서비스코드 */
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;

	/** 업무서비스키명 */
	@JsonProperty("BZWKSVCKEYNAME")
	private String bzwkSvcKeyName;

	@JsonProperty("ADPTRMSGDSTCD")
	private String adptrMsgDstcd;

	@JsonProperty("ADPTRMSGPTRNCD")
	private String adptrMsgPtrncd;

}
