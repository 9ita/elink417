package com.eactive.eai.rms.onl.manage.serviceinfo.bizkey;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class FieldExtractInfoUI {

	/** EAI서비스코드 */
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName;

	/** 추출구분 */
	@JsonProperty("ETRACTDSTCD")
	private String etractDstcd;

	/** 순번 */
	@JsonProperty("FLDPRCSSNO")
	private Integer fldprcssno;

	/** 업무필드명 */
	@JsonProperty("BZWKFLDNAME")
	private String bzwkFldName;

	/** eai최종수정일시 */
	@JsonProperty("EAILASTAMNDYMS")
	private String eailastamndyms;

	/** EAI서버구분코드 */
	@JsonProperty("EAISEVRDSTCD")
	private String eaisevrdstcd;

	/** 변경관리상태구분코드 */
	@JsonProperty("MODFMGTSTUSDSTCD")
	private String modfimgtstusdstcd;

	/** 메시지유형 */
	@JsonProperty("MSGDSTCD")
	private String msgDstcd;

	@JsonProperty("ETRACTDSTCD_TMP")
	private String getEtractdstcdTmp() {
		return this.etractDstcd;
	}

	/** EAI서비스설명 */
	@JsonProperty("EAISVCDESC")
	private String eaiSvcDesc;
	
	private String [] bzwkFldNames;
}