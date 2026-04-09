package com.eactive.eai.rms.onl.manage.rule.transformfunc.ui;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Validated
public class TransformFuncUI {
	/**
	 * 蹂뚰솚?⑥닔 紐?
	 */
	@JsonProperty("CNVSNFUNTNNAME")
	@NotEmpty
	private String cnvsnFuntnName;

	/**
	 * 蹂뚰솚?⑥닔 ?ㅻ챸
	 */
	@JsonProperty("CNVSNFUNTNDESC")
	private String cnvsnFuntnDesc;

	/**
	 * 蹂?섑븿???대옒??紐?
	 */
	@JsonProperty("CNVSNFUNTNCLSNAME")
	private String cnvsnFuntnClsName;

	/**
	 * 蹂?섑븿??諛섑솚?좏삎 ID紐?
	 */
	@JsonProperty("CNVSNFUNTNRETUNPTRNIDNAME")
	@Min(value = 0, message = "변환함수 반환유형 ID명은 0보다 커야 합니다.")
    private Integer cnvsnFuntnRetunPtrnIdName;

	/**
	 * 蹂?섑븿???좏삎ID紐?
	 */
	@JsonProperty("CNVSNFUNTNPTRNIDNAME")
	@Min(value = 0, message = "변환함수 유형ID명은 0보다 커야 합니다.")
    private Integer cnvsnFuntnPtrnIdName;
	

	@JsonProperty("parameters")
	@Valid
	private List<TransformFuncParamUI> parameters;
	
}
