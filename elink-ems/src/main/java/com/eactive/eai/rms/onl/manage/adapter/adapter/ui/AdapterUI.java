package com.eactive.eai.rms.onl.manage.adapter.adapter.ui;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdapterUI {

	/**
	 * 어댑터 업무그룹명
	 */
	@JsonProperty("ADPTRBZWKGROUPNAME")
	private String adptrbzwkgroupname;

	/**
	 * 어댑터 업무명
	 */
	@JsonProperty("ADPTRBZWKNAME")
	private String adptrbzwkname;
	/**
	 * EAI 서버인스턴스 명
	 */
	@JsonProperty("EAISEVRINSTNCNAME")
	private String eaisevrinstncname;
	/**
	 * 리스너 클래스 명
	 */
	@JsonProperty("LSTNERCLSNAME")
	private String lstnerclsname;
	/**
	 * 테스트 클래스 명
	 */
	@JsonProperty("TESTCLSNAME")
	private String testclsname;
	/**
	 * 프라퍼티 그룹 명
	 */
	@JsonProperty("PRPTYGROUPNAME")
	private String prptygroupname;
	/**
	 * 어댑터 설명
	 */
	@JsonProperty("ADPTRDESC")
	private String adptrdesc;
	/**
	 * 어댑터 프로퍼티 그룹
	 */
	private AdapterPropGroupUI adapterPropGroup;

	List<AdapterPropUI> adapterProps;

}
