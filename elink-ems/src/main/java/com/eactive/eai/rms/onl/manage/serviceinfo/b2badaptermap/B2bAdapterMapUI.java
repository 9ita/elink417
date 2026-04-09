package com.eactive.eai.rms.onl.manage.serviceinfo.b2badaptermap;

import jakarta.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class B2bAdapterMapUI {

	/**
	 * EAI?쒕쾭 ?몄뒪?댁뒪紐?
	 */
	@JsonProperty("EAISEVRINSTNCNAME")
	@NotBlank
	private String eaiSevrInstncName;

	/**
	 * EAI?쒕퉬?ㅻ챸
	 */
	@JsonProperty("EAISVCNAME")
	@NotBlank
	private String eaiSvcName;

	/**
	 * EAI ?쒕퉬?ㅼ꽕紐?
	 */
	@JsonProperty("EAISVCDESC")
	private String eaiSvcDesc;

	/**
	 * ?몃?湲곌???蹂꾨챸
	 */
	@JsonProperty("EXTNLINSTIIDNFINAME")
	@NotBlank
	private String extnlInstiIdnfiName;

	/**
	 * ?붿껌 ?몃? ?낅Т 援щ텇紐?
	 */
	@JsonProperty("DMNDDTALSBZWKDSTICNAME")
	@NotBlank
	private String dmndDtalsBzwkDsticName;
	
	/**
	 * ?섎룞?쒖뒪?쒖뼱?묓꽣?낅Т洹몃９紐?
	 */
	@JsonProperty("PSVSYSADPTRBZWKGROUPNAME")
	private String psvSysAdptrBzwkGroupName;
	
	/**
	 * ?대뙌???대쫫
	 */
	@JsonProperty("ADPTRBZWKNAME")
	private String adptrBzwkName;

	
}
