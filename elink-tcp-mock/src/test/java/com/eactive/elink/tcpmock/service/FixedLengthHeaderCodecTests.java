package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FixedLengthHeaderCodecTests {

	@Test
	void shouldEncodeAndDecodeFrame() throws Exception {
		FixedLengthHeaderCodec codec = new FixedLengthHeaderCodec(new TcpMockProperties());
		byte[] encoded = codec.encode("HELLO".getBytes(StandardCharsets.UTF_8));
		byte[] decoded = codec.readFrame(new ByteArrayInputStream(encoded));

		assertThat(new String(encoded, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("0005");
		assertThat(new String(decoded, StandardCharsets.UTF_8)).isEqualTo("HELLO");
	}

	@Test
	void shouldRejectNonDigitHeader() {
		FixedLengthHeaderCodec codec = new FixedLengthHeaderCodec(new TcpMockProperties());

		assertThatThrownBy(() -> codec.parseHeader("ABCD".getBytes(StandardCharsets.US_ASCII)))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
