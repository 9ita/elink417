package com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.ui;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class CondPerRtgInfoUI {

	/** EAI서비스코드 */
	@JsonProperty("EAISVCNAME")
	private String eaiSvcName; // eaisvcname -> eaiSvcName

	/** 서비스처리순서 */
	@JsonProperty("SVCPRCSSNO")
	private Integer svcPrcssNo; // svcprcssno -> svcPrcssNo

	/** 규칙번호 */
	@JsonProperty("RULESERNO")
	private Integer ruleSerno; // ruleserno -> ruleSerno

	/** 비교값 */
	@JsonProperty("CMPRCTNT")
	private String cmprCtnt; // cmprctnt -> cmprCtnt

	/** 결과처리번호 */
	@JsonProperty("RSULTPRCSSNO")
	private Integer rsultPrcssNo; // rsultprcssno -> rsultPrcssNo

	/** 규칙필드그룹명 */
	@JsonProperty("RULEFLDGROUPNAME")
	private String ruleFldGroupName; // rulefldgroupname -> ruleFldGroupName

	/** 규칙필드명 */
	@JsonProperty("RULEFLDNAME")
	private String ruleFldName; // rulefldname -> ruleFldName

}
