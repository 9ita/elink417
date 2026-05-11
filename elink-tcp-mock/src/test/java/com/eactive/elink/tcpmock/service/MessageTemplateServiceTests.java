package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.model.ChannelKey;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class MessageTemplateServiceTests {

	@Test
	void shouldApplyCorrelationIdPlaceholder() {
		TcpMockProperties properties = new TcpMockProperties();
		PayloadFormatter formatter = new PayloadFormatter(properties);
		MessageTemplateService service = new MessageTemplateService(properties, formatter, new StandardMessageCustomizer());

		String rendered = service.applyOutboundPayloadPlaceholders(
				"REQ|[[CORRELATION_ID]]|[[TIMESTAMP]]",
				"CID-001",
				ChannelKey.OUTBOUND_ASYNC,
				"127.0.0.1:9000");

		assertThat(rendered).contains("CID-001");
		assertThat(rendered).startsWith("REQ|CID-001|");
	}

	@Test
	void shouldEchoDefaultSyncStandardResponse() {
		TcpMockProperties properties = new TcpMockProperties();
		PayloadFormatter formatter = new PayloadFormatter(properties);
		MessageTemplateService service = new MessageTemplateService(properties, formatter, new StandardMessageCustomizer());

		String rendered = service.buildSyncResponse(
				ChannelKey.SYNC_STANDARD,
				"HELLO".getBytes(StandardCharsets.UTF_8),
				"127.0.0.1:9000");

		assertThat(rendered).isEqualTo("HELLO");
	}
}
