package com.eactive.eai.rms.common.combo;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ComboVo {

	@JsonProperty("CODE")
	String code;

	@JsonProperty("NAME")
	String codename;

}
