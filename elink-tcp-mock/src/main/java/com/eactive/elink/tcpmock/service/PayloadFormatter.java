package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Locale;

@Component
public class PayloadFormatter {

	private final Charset charset;

	public PayloadFormatter(TcpMockProperties properties) {
		this.charset = Charset.forName(properties.getPayload().getCharset());
	}

	public Charset getCharset() {
		return charset;
	}

	public String toText(byte[] payload) {
		if (payload == null) {
			return "";
		}
		return new String(payload, charset);
	}

	public String toHex(byte[] payload) {
		if (payload == null || payload.length == 0) {
			return "";
		}
		StringBuilder builder = new StringBuilder(payload.length * 2);
		for (byte value : payload) {
			builder.append(Character.forDigit((value >> 4) & 0xF, 16));
			builder.append(Character.forDigit(value & 0xF, 16));
		}
		return builder.toString().toUpperCase(Locale.ROOT);
	}

	public String preview(byte[] payload) {
		String text = normalize(toText(payload));
		if (text.length() <= 120) {
			return text;
		}
		return text.substring(0, 117) + "...";
	}

	public String normalize(String value) {
		if (value == null) {
			return "";
		}
		return value.replace("\r", "\\r").replace("\n", "\\n");
	}
}
