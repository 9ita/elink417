package com.eactive.elink.tcpmock.service;

import org.springframework.stereotype.Component;

@Component
public class StandardMessageCustomizer {

	public String applySyncResponse(String message) {
		String result = safe(message);

		// TODO standard message hardcoding area for SYNC response.
		// Example:
		// result = overwrite(result, 0, "0200");
		// result = overwrite(result, 20, "0000");

		return result;
	}

	public String applyAsyncAck(String message) {
		String result = safe(message);

		// TODO standard message hardcoding area for ASYNC ACK.
		// Example:
		// result = overwrite(result, 0, "0810");
		// result = overwrite(result, 20, "0000");

		return result;
	}

	public String applyAsyncCallback(String message) {
		String result = safe(message);

		// TODO standard message hardcoding area for ASYNC callback payload.
		// Example:
		// result = overwrite(result, 0, "0210");
		// result = overwrite(result, 20, "0000");

		return result;
	}

	public String overwrite(String source, int startIndex, String value) {
		String safeSource = safe(source);
		if (value == null || value.isEmpty() || startIndex < 0) {
			return safeSource;
		}
		StringBuilder builder = new StringBuilder(safeSource);
		while (builder.length() < startIndex) {
			builder.append(' ');
		}
		int endIndex = Math.min(startIndex + value.length(), builder.length());
		builder.replace(startIndex, endIndex, value);
		if (builder.length() < startIndex + value.length()) {
			builder.append(value.substring(endIndex - startIndex));
		}
		return builder.toString();
	}

	private String safe(String value) {
		return value == null ? "" : value;
	}
}
