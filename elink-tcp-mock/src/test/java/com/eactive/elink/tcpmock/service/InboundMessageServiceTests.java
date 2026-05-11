package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class InboundMessageServiceTests {

	@Test
	void shouldGenerateSyncResponseWithoutDispatchingCallback() {
		TcpMockProperties properties = new TcpMockProperties();
		PayloadFormatter formatter = new PayloadFormatter(properties);
		MessageTemplateService templateService = new MessageTemplateService(properties, formatter, new StandardMessageCustomizer());
		CallbackWorkerService callbackWorkerService = mock(CallbackWorkerService.class);
		OutboundMessageService outboundMessageService = mock(OutboundMessageService.class);
		InboundMessageService service = new InboundMessageService(
				templateService,
				callbackWorkerService,
				outboundMessageService,
				formatter);

		HandledMessage handled = service.handle(
				ChannelKey.SYNC_STANDARD,
				"session-1",
				"127.0.0.1:9000",
				"HELLO".getBytes(StandardCharsets.UTF_8));

		assertThat(handled.immediateEventType()).isEqualTo(MessageEventType.RESPONSE);
		assertThat(handled.correlationId()).isNull();
		assertThat(new String(handled.immediateResponse(), StandardCharsets.UTF_8)).isEqualTo("HELLO");
		verify(callbackWorkerService, never()).dispatch(any(), anyString(), anyString(), any());
		verify(outboundMessageService, never()).handleIncomingCallback(anyString(), anyString(), any());
	}

	@Test
	void shouldReturnAsyncAckAndQueueCallback() {
		TcpMockProperties properties = new TcpMockProperties();
		PayloadFormatter formatter = new PayloadFormatter(properties);
		MessageTemplateService templateService = new MessageTemplateService(properties, formatter, new StandardMessageCustomizer());
		CallbackWorkerService callbackWorkerService = mock(CallbackWorkerService.class);
		OutboundMessageService outboundMessageService = mock(OutboundMessageService.class);
		InboundMessageService service = new InboundMessageService(
				templateService,
				callbackWorkerService,
				outboundMessageService,
				formatter);

		HandledMessage handled = service.handle(
				ChannelKey.ASYNC_CUSTOM,
				"session-2",
				"127.0.0.1:9001",
				"REQ".getBytes(StandardCharsets.UTF_8));

		ArgumentCaptor<String> correlationIdCaptor = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<byte[]> callbackPayloadCaptor = ArgumentCaptor.forClass(byte[].class);
		verify(callbackWorkerService).dispatch(
				org.mockito.ArgumentMatchers.eq(ChannelKey.ASYNC_CUSTOM),
				correlationIdCaptor.capture(),
				org.mockito.ArgumentMatchers.eq("session-2"),
				callbackPayloadCaptor.capture());

		String capturedCorrelationId = correlationIdCaptor.getValue();
		assertThat(handled.immediateEventType()).isEqualTo(MessageEventType.ACK);
		assertThat(handled.correlationId()).isEqualTo(capturedCorrelationId);
		assertThat(capturedCorrelationId).isNotBlank();
		assertThat(new String(handled.immediateResponse(), StandardCharsets.UTF_8)).isEqualTo("ACK|CUSTOM|" + capturedCorrelationId);
		assertThat(new String(callbackPayloadCaptor.getValue(), StandardCharsets.UTF_8))
				.isEqualTo("CALLBACK|CUSTOM|" + capturedCorrelationId + "|REQ");
	}
}
