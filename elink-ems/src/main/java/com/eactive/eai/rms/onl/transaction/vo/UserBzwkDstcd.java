package com.eactive.eai.rms.onl.transaction.vo;

import com.eactive.eai.rms.onl.common.vo.BaseForm;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class UserBzwkDstcd extends BaseForm {

	private static final long serialVersionUID = 1L;

	@JsonProperty("BZWKDSTICNAME")
	private String eaiBzwkDstcd;

	@JsonProperty("GROUPCOCD")
	private String groupCoCd;

	@JsonProperty("USEYN")
	private String useYn;

}
