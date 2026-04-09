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

}
