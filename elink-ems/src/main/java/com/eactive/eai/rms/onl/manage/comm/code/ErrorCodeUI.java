package com.eactive.eai.rms.onl.manage.comm.code;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ErrorCodeUI {

	@JsonProperty("MSG")
	@NotNull
	@Size(min = 10, max = 12)
	private String msg;

	@JsonProperty("MSGCTNT")
	@NotNull
	private String msgCtnt;

	@JsonProperty("TREATMATRCTNT")
	private String treatMatrCtnt;

}
