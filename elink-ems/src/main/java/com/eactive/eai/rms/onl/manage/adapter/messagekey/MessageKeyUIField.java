package com.eactive.eai.rms.onl.manage.adapter.messagekey;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MessageKeyUIField {

	/** 필드처리 순번 */
	@JsonProperty("fldPrcssNo")
	private Integer fldPrcssNo;

	/** 업무필드명 */
	@JsonProperty("bzwkFldName")
	private String bzwkFldName;

	/** 필드시작위치 */
	@JsonProperty("msgFldStartSituVal")
	private Integer msgFldStartSituVal;

	/** 필드길이 */
	@JsonProperty("msgFldLen")
	private Integer msgFldLen;

	/** 정상값 */
	@JsonProperty("nomalPrcssCtnt")
	private String nomalPrcssCtnt;

	/** 클래스명 */
	@JsonProperty("clsName")
	private String clsName;
}
