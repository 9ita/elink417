package com.eactive.eai.rms.onl.manage.serviceinfo.b2bextractor;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class B2bExtractorUI {

	/** EAI서비스코드 */
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;

	/** 서비스처리순서 */
	@JsonProperty("SVCPRCSSNO")
	private Integer svcPrcssNo;

	/** 어댑터라우팅클래스명 */
	@JsonProperty("ADPTRROUTCLSNAME")
	private String adptrRoutClsName;

	/** 서비스라우팅클래스명 */
	@JsonProperty("SVCROUTCLSNAME")
	private String svcRoutClsName;

	/** EAI 최종수정일시 */
	@JsonProperty("EAILASTAMNDYMS")
	private String eailastamndyms;

	/** EAI서버구분코드 */
	@JsonProperty("EAISEVRDSTCD")
	private String eaisevrdstcd;

	/** 변경관리상태구분코드 */
	@JsonProperty("MODFMGTSTUSDSTCD")
	private String modfimgtstusdstcd;

	@JsonProperty("EAISVCDESC")
	private String eaiSvcDesc;

}
