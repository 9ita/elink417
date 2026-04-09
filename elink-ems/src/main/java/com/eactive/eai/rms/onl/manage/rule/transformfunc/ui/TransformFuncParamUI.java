package com.eactive.eai.rms.onl.manage.rule.transformfunc.ui;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.NotEmpty;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TransformFuncParamUI {

	/**
	 * 蹂?섑븿??紐?
	 */
	@JsonProperty("CNVSNFUNTNNAME")
	@NotEmpty
	private String cnvsnFuntnName;

	/**
	 * 蹂?섑븿?섑뙆?쇰찓?곕챸
	 */
	@JsonProperty("CNVSNFUNTNPARMNAME")
	@NotEmpty
	private String cnvsnFuntnParmName;

	/**
	 * 蹂?섑븿???뚮씪硫뷀꽣 ?ㅻ챸
	 */
	@JsonProperty("CNVSNFUNTNPARMDESC")
	private String cnvsnFuntnParmDesc;

	/**
	 * 蹂?섑븿???뚮씪硫뷀꽣 ?좏삎ID紐?
	 */
	@JsonProperty("CNVSNFUNTNPARMPTRNIDNAME")
	@NotNull
	@Min(value = 0, message = "변환함수 파라메터 유형ID명은 0보다 커야 합니다.")
    private Integer cnvsnFuntnParmPtrnIdName;

	/**
	 * 蹂?섑븿???뚮씪硫뷀꽣 ?쇰젴踰덊샇
	 */
	@JsonProperty("CNVSNFUNTNPARMSERNO")
	@NotNull
	@Min(value = 0, message = "변환함수 파라메터 일련번호는 0보다 커야 합니다.")
    private Integer cnvsnFuntnParmSerno;

	
}
