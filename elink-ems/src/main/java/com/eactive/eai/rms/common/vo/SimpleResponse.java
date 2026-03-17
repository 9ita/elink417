package com.eactive.eai.rms.common.vo;

import lombok.Data;
import lombok.NonNull;
import lombok.experimental.Accessors;

@Data(staticConstructor = "of")
@Accessors(chain = true)
public class SimpleResponse {

	@NonNull
	private String message;
}
