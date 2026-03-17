package com.eactive.eai.rms.onl.manage.serviceinfo.osidinsti;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class OsidinstiRsEmpUI {
	
	/* 업무부서명 */
	@JsonProperty("KBBZWKDVSNNAME")
	private String kbBzwkDvsnName;
	
	/* 업무담당직원명 */
	@JsonProperty("KBBZWKRSEMPNAME")
	private String kbBzwkRsempName;
	
	/* 대외기관업무담당직원 */
	@JsonProperty("OSIDINSTIBZWKRSEMPNAME")
	private String osidInstiBzwkRsempName;

	/* 대외기관전화번호 */
	@JsonProperty("OSIDINSTITELNO")
	private String osidInstiTelno;
}
