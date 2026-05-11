package com.eactive.elink.tcpmock.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AsyncSendRequest(
		@NotBlank String host,
		@Min(1) @Max(65535) int port,
		@NotBlank String payload,
		String correlationId,
		@Min(100) Integer timeoutMillis) {
}
