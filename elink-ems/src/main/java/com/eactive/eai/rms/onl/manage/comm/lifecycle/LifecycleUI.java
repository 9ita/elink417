package com.eactive.eai.rms.onl.manage.comm.lifecycle;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class LifecycleUI {

	@JsonProperty("LIFECYCLCLSNAME")
	@NotNull
	@Size(min = 1, max = 200)
	private String lifeCyclClsName;

	@JsonProperty("LODINSEQ")
	@NotNull
	private Integer lodinSeq;

	@JsonProperty("LIFECYCLUSEDSTCD")
	private String lifeCyclUseDstcd;

}
