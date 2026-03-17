package com.eactive.eai.rms.onl.manage.serviceinfo.b2bservice;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class B2bServiceUISearch {

	/** 외부기관식별명 */
	@JsonProperty("EXTNLINSTIIDNFINAME")
	private String searchExtnlInstiIdnfiName;

	/** 수동인터페이스유형 */
	@JsonProperty("PSVINTFACDSTICNAME")
	private String searchPsvSysAdptBzwkGroupName;

	/** 수동업무시스템명 */
	@JsonProperty("PSVSYSBZWKDSTCD")
	private String searchPsvSysBzwkDstcd;

	/** FailOver여부 */
	@JsonProperty("FLOVRYN")
	private String searchFailOverYn;

	/** 사용여부 */
	@JsonProperty("USEYN")
	private String searchUseYn;
}
