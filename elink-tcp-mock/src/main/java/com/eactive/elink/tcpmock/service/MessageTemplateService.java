package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.model.ChannelKey;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MessageTemplateService {

	private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

	private final TcpMockProperties properties;
	private final PayloadFormatter payloadFormatter;
	private final StandardMessageCustomizer standardMessageCustomizer;

	public MessageTemplateService(
			TcpMockProperties properties,
			PayloadFormatter payloadFormatter,
			StandardMessageCustomizer standardMessageCustomizer) {
		this.properties = properties;
		this.payloadFormatter = payloadFormatter;
		this.standardMessageCustomizer = standardMessageCustomizer;
	}

	public String buildSyncResponse(ChannelKey channelKey, byte[] request, String remoteAddress) {
		String template = switch (channelKey) {
			case SYNC_STANDARD -> properties.getTemplates().getSyncStandardResponse();
			case SYNC_CUSTOM -> properties.getTemplates().getSyncCustomResponse();
			default -> throw new IllegalArgumentException("unsupported channel for sync response: " + channelKey);
		};
		String rendered = render(template, request, channelKey, null, remoteAddress);
		if (channelKey == ChannelKey.SYNC_STANDARD) {
			return standardMessageCustomizer.applySyncResponse(rendered);
		}
		return rendered;
	}

	public String buildAsyncAck(ChannelKey channelKey, byte[] request, String correlationId, String remoteAddress) {
		String template = switch (channelKey) {
			case ASYNC_STANDARD -> properties.getTemplates().getAsyncStandardAck();
			case ASYNC_CUSTOM -> properties.getTemplates().getAsyncCustomAck();
			default -> throw new IllegalArgumentException("unsupported channel for async ack: " + channelKey);
		};
		String rendered = render(template, request, channelKey, correlationId, remoteAddress);
		if (channelKey == ChannelKey.ASYNC_STANDARD) {
			return standardMessageCustomizer.applyAsyncAck(rendered);
		}
		return rendered;
	}

	public String buildAsyncCallback(ChannelKey channelKey, byte[] request, String correlationId, String remoteAddress) {
		String template = switch (channelKey) {
			case ASYNC_STANDARD -> properties.getTemplates().getAsyncStandardCallback();
			case ASYNC_CUSTOM -> properties.getTemplates().getAsyncCustomCallback();
			default -> throw new IllegalArgumentException("unsupported channel for async callback: " + channelKey);
		};
		String rendered = render(template, request, channelKey, correlationId, remoteAddress);
		if (channelKey == ChannelKey.ASYNC_STANDARD) {
			return standardMessageCustomizer.applyAsyncCallback(rendered);
		}
		return rendered;
	}

	public String buildOutboundCallbackAck(String correlationId, byte[] request, String remoteAddress) {
		return render(properties.getTemplates().getOutboundAsyncCallbackAck(),
				request,
				ChannelKey.OUTBOUND_ASYNC_CALLBACK,
				correlationId,
				remoteAddress);
	}

	public String applyOutboundPayloadPlaceholders(String payload, String correlationId, ChannelKey channelKey, String remoteAddress) {
		return render(payload, payload == null ? new byte[0] : payload.getBytes(payloadFormatter.getCharset()), channelKey, correlationId, remoteAddress);
	}

	private String render(String template, byte[] request, ChannelKey channelKey, String correlationId, String remoteAddress) {
		String bodyText = payloadFormatter.toText(request);
		String bodyHex = payloadFormatter.toHex(request);
		String rendered = template == null ? "" : template;
		rendered = rendered.replace("[[BODY_TEXT]]", bodyText);
		rendered = rendered.replace("[[BODY_HEX]]", bodyHex);
		rendered = rendered.replace("[[CORRELATION_ID]]", correlationId == null ? "" : correlationId);
		rendered = rendered.replace("[[CHANNEL]]", channelKey.name());
		rendered = rendered.replace("[[REMOTE_ADDRESS]]", remoteAddress == null ? "" : remoteAddress);
		rendered = rendered.replace("[[TIMESTAMP]]", LocalDateTime.now().format(TIMESTAMP_FORMAT));
		rendered = rendered.replace("[[REQUEST_LENGTH]]", String.valueOf(request == null ? 0 : request.length));
		return rendered;
	}
}
