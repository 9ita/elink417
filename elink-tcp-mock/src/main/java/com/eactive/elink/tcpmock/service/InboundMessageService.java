package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class InboundMessageService {

	private final MessageTemplateService messageTemplateService;
	private final CallbackWorkerService callbackWorkerService;
	private final OutboundMessageService outboundMessageService;
	private final PayloadFormatter payloadFormatter;

	public InboundMessageService(
			MessageTemplateService messageTemplateService,
			CallbackWorkerService callbackWorkerService,
			OutboundMessageService outboundMessageService,
			PayloadFormatter payloadFormatter) {
		this.messageTemplateService = messageTemplateService;
		this.callbackWorkerService = callbackWorkerService;
		this.outboundMessageService = outboundMessageService;
		this.payloadFormatter = payloadFormatter;
	}

	public HandledMessage handle(ChannelKey channelKey, String sessionId, String remoteAddress, byte[] request) {
		return switch (channelKey) {
			case SYNC_STANDARD, SYNC_CUSTOM -> handleSync(channelKey, remoteAddress, request);
			case ASYNC_STANDARD, ASYNC_CUSTOM -> handleAsync(channelKey, sessionId, remoteAddress, request);
			case OUTBOUND_ASYNC_CALLBACK -> handleOutboundAsyncCallback(sessionId, remoteAddress, request);
			case OUTBOUND_SYNC, OUTBOUND_ASYNC -> HandledMessage.none("unsupported inbound channel");
		};
	}

	private HandledMessage handleSync(ChannelKey channelKey, String remoteAddress, byte[] request) {
		String responseText = messageTemplateService.buildSyncResponse(channelKey, request, remoteAddress);
		return new HandledMessage(
				responseText.getBytes(payloadFormatter.getCharset()),
				MessageEventType.RESPONSE,
				null,
				"sync response generated");
	}

	private HandledMessage handleAsync(ChannelKey channelKey, String sessionId, String remoteAddress, byte[] request) {
		String correlationId = UUID.randomUUID().toString();
		String ackText = messageTemplateService.buildAsyncAck(channelKey, request, correlationId, remoteAddress);
		String callbackText = messageTemplateService.buildAsyncCallback(channelKey, request, correlationId, remoteAddress);
		callbackWorkerService.dispatch(channelKey, correlationId, sessionId, callbackText.getBytes(payloadFormatter.getCharset()));
		return new HandledMessage(
				ackText.getBytes(payloadFormatter.getCharset()),
				MessageEventType.ACK,
				correlationId,
				"async ack sent and callback queued");
	}

	private HandledMessage handleOutboundAsyncCallback(String sessionId, String remoteAddress, byte[] request) {
		OutboundMessageService.CallbackHandlingResult result = outboundMessageService.handleIncomingCallback(sessionId, remoteAddress, request);
		return new HandledMessage(
				result.ackPayload(),
				result.ackPayload() == null ? null : MessageEventType.ACK,
				result.correlationId(),
				result.note());
	}
}
