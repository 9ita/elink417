package com.eactive.elink.tcpmock.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SyncSendRequest(
		@NotBlank String host,
		@Min(1) @Max(65535) int port,
		@NotBlank String payload,
		@Min(100) Integer timeoutMillis) {
}
