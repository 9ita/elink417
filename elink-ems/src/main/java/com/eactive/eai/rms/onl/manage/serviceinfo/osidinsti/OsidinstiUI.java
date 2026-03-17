package com.eactive.eai.rms.onl.manage.serviceinfo.osidinsti;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class OsidinstiUI {

	/* 어댑터업무그룹명 */
	@JsonProperty("ADPTRBZWKGROUPNAME")
	private String adptrBzwkGroupName;

	/* 대외기관번호 */
	@JsonProperty("OSIDINSTINO")
	private String osidInstiNo;

	/* 어댑터명 */
	@JsonProperty("PRPTYGROUPNAME")
	private String prptyGroupName;

	/* 기관명 */
	@JsonProperty("INSTINAME")
	private String instiName;

	/* IP */
	@JsonProperty("IPNUM")
	private String ipNum;

	/* 포트번호 */
	@JsonProperty("PORTNUM")
	private String portNum;

	/* EAI업무구분코드 */
	@JsonProperty("EAIBZWKDSTCD")
	private String eaiBzwkDstcd;

	/* EAI업무한글명 */
	@JsonProperty("EAIBZWKHANGLNAME")
	private String eaiBzwkHanglName;

	// [추가 2025-12-29] TSEAIIF03 대외 기관 정보 필드 추가
	/* 업무구분코드 */
	@JsonProperty("BZWKDSTCODE")
	private String bzwkDstCode;

	/* 업체코드 */
	@JsonProperty("COMPANYCODE")
	private String companyCode;

	/* 업체명 */
	@JsonProperty("COMPANYNAME")
	private String companyName;

	/* 은행업무 부점명 */
	@JsonProperty("BZWKCONTACTNAME")
	private String bzwkContactName;

	/* 은행업무 담당자 */
	@JsonProperty("BZWKCONTACTPERSON")
	private String bzwkContactPerson;

	/* 업무구분명 */
	@JsonProperty("BZWKNAME")
	private String bzwkName;

	/* 대외기관 담당자 */
	@JsonProperty("COMPANYITCONTACTNAME")
	private String companyItContactName;

	/* 대외기관 담당자 연락처 */
	@JsonProperty("COMPANYITCONTACTTELNO")
	private String companyItContactTelNo;

	/* 은행IT담당 부점명 */
	@JsonProperty("ITCONTACTPOINTNAME")
	private String itContactPointName;

	/* 은행IT 담당자명1 */
	@JsonProperty("ITCONTACTPOINTPERSON1")
	private String itContactPointPerson1;

	/* 은행IT 담당자명2 */
	@JsonProperty("ITCONTACTPOINTPERSON2")
	private String itContactPointPerson2;

}
