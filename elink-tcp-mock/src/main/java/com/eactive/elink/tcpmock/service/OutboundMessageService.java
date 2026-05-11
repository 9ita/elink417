package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.entity.AsyncOutboundExchangeEntity;
import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import com.eactive.elink.tcpmock.model.OutboundAsyncStatus;
import com.eactive.elink.tcpmock.repository.AsyncOutboundExchangeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OutboundMessageService {

	private final SocketIoService socketIoService;
	private final AsyncOutboundExchangeRepository exchangeRepository;
	private final TrafficLogService trafficLogService;
	private final RuntimeMonitorService runtimeMonitorService;
	private final MessageTemplateService messageTemplateService;
	private final PayloadFormatter payloadFormatter;
	private final TcpMockProperties properties;

	public OutboundMessageService(
			SocketIoService socketIoService,
			AsyncOutboundExchangeRepository exchangeRepository,
			TrafficLogService trafficLogService,
			RuntimeMonitorService runtimeMonitorService,
			MessageTemplateService messageTemplateService,
			PayloadFormatter payloadFormatter,
			TcpMockProperties properties) {
		this.socketIoService = socketIoService;
		this.exchangeRepository = exchangeRepository;
		this.trafficLogService = trafficLogService;
		this.runtimeMonitorService = runtimeMonitorService;
		this.messageTemplateService = messageTemplateService;
		this.payloadFormatter = payloadFormatter;
		this.properties = properties;
	}

	public SyncSendResult sendSync(String host, int port, String payload, Integer timeoutMillis) {
		String sessionId = "out-sync-" + UUID.randomUUID();
		String remoteAddress = host + ":" + port;
		byte[] request = payload.getBytes(payloadFormatter.getCharset());
		int effectiveTimeout = timeoutMillis != null && timeoutMillis > 0
				? timeoutMillis
				: properties.getOutbound().getReadTimeoutMillis();

		runtimeMonitorService.recordRequest(ChannelKey.OUTBOUND_SYNC, sessionId, remoteAddress, request, "outbound sync request");
		trafficLogService.log(ChannelKey.OUTBOUND_SYNC, MessageEventType.REQUEST_SENT, sessionId, null, remoteAddress, request, "outbound sync request");

		try {
			byte[] response = socketIoService.sendSync(
					host,
					port,
					request,
					properties.getOutbound().getConnectTimeoutMillis(),
					effectiveTimeout);
			runtimeMonitorService.recordResponse(ChannelKey.OUTBOUND_SYNC, sessionId, remoteAddress, response, "outbound sync response");
			trafficLogService.log(ChannelKey.OUTBOUND_SYNC, MessageEventType.RESPONSE, sessionId, null, remoteAddress, response, "outbound sync response");
			return new SyncSendResult(
					sessionId,
					remoteAddress,
					payloadFormatter.toText(request),
					payloadFormatter.toText(response),
					payloadFormatter.toHex(response));
		} catch (IOException exception) {
			String note = "outbound sync failed: " + exception.getMessage();
			runtimeMonitorService.recordError(ChannelKey.OUTBOUND_SYNC, sessionId, remoteAddress, note);
			trafficLogService.log(ChannelKey.OUTBOUND_SYNC, MessageEventType.ERROR, sessionId, null, remoteAddress, request, note);
			throw new IllegalStateException(note, exception);
		}
	}

	@Transactional
	public AsyncSendResult sendAsync(String host, int port, String payload, String correlationId, Integer timeoutMillis) {
		String effectiveCorrelationId = correlationId == null || correlationId.isBlank()
				? UUID.randomUUID().toString()
				: correlationId;
		String sessionId = "out-async-" + UUID.randomUUID();
		String remoteAddress = host + ":" + port;
		String renderedPayload = messageTemplateService.applyOutboundPayloadPlaceholders(payload, effectiveCorrelationId, ChannelKey.OUTBOUND_ASYNC, remoteAddress);
		byte[] request = renderedPayload.getBytes(payloadFormatter.getCharset());
		int effectiveTimeout = timeoutMillis != null && timeoutMillis > 0
				? timeoutMillis
				: properties.getOutbound().getAsyncAckTimeoutMillis();

		AsyncOutboundExchangeEntity exchange = new AsyncOutboundExchangeEntity();
		exchange.setCorrelationId(effectiveCorrelationId);
		exchange.setTargetHost(host);
		exchange.setTargetPort(port);
		exchange.setStatus(OutboundAsyncStatus.PENDING);
		exchange.setRequestPayload(renderedPayload);
		exchangeRepository.save(exchange);

		runtimeMonitorService.recordRequest(ChannelKey.OUTBOUND_ASYNC, sessionId, remoteAddress, request, "outbound async request");
		trafficLogService.log(ChannelKey.OUTBOUND_ASYNC, MessageEventType.REQUEST_SENT, sessionId, effectiveCorrelationId, remoteAddress, request, "outbound async request");

		try {
			byte[] ack = socketIoService.sendAsyncWithAck(
					host,
					port,
					request,
					properties.getOutbound().getConnectTimeoutMillis(),
					effectiveTimeout);
			exchange.setAckPayload(payloadFormatter.toText(ack));
			exchange.setAckAt(Instant.now());
			exchange.setStatus(OutboundAsyncStatus.ACK_RECEIVED);
			exchangeRepository.save(exchange);

			runtimeMonitorService.recordResponse(ChannelKey.OUTBOUND_ASYNC, sessionId, remoteAddress, ack, "outbound async ack");
			trafficLogService.log(ChannelKey.OUTBOUND_ASYNC, MessageEventType.ACK, sessionId, effectiveCorrelationId, remoteAddress, ack, "outbound async ack");

			return new AsyncSendResult(
					sessionId,
					effectiveCorrelationId,
					remoteAddress,
					renderedPayload,
					payloadFormatter.toText(ack),
					properties.getOutbound().getAsyncCallbackListenerPort());
		} catch (IOException exception) {
			exchange.setStatus(OutboundAsyncStatus.FAILED);
			exchange.setNote(exception.getMessage());
			exchangeRepository.save(exchange);

			String note = "outbound async failed: " + exception.getMessage();
			runtimeMonitorService.recordError(ChannelKey.OUTBOUND_ASYNC, sessionId, remoteAddress, note);
			trafficLogService.log(ChannelKey.OUTBOUND_ASYNC, MessageEventType.ERROR, sessionId, effectiveCorrelationId, remoteAddress, request, note);
			throw new IllegalStateException(note, exception);
		}
	}

	@Transactional
	public CallbackHandlingResult handleIncomingCallback(String sessionId, String remoteAddress, byte[] payload) {
		String payloadText = payloadFormatter.toText(payload);
		Optional<AsyncOutboundExchangeEntity> matchingExchange = findMatchingExchange(payloadText);
		String correlationId = matchingExchange.map(AsyncOutboundExchangeEntity::getCorrelationId).orElse("UNMATCHED");
		String note = matchingExchange.isPresent() ? "callback matched" : "callback unmatched";

		matchingExchange.ifPresent(exchange -> {
			exchange.setCallbackPayload(payloadText);
			exchange.setCallbackAt(Instant.now());
			exchange.setStatus(OutboundAsyncStatus.CALLBACK_RECEIVED);
			exchangeRepository.save(exchange);
		});

		trafficLogService.log(ChannelKey.OUTBOUND_ASYNC_CALLBACK, MessageEventType.CALLBACK_RECEIVED, sessionId, correlationId, remoteAddress, payload, note);

		if (!properties.getOutbound().isCallbackListenerAckEnabled()) {
			return new CallbackHandlingResult(null, correlationId, note);
		}

		String ackText = messageTemplateService.buildOutboundCallbackAck(correlationId, payload, remoteAddress);
		return new CallbackHandlingResult(ackText.getBytes(payloadFormatter.getCharset()), correlationId, note);
	}

	public List<AsyncOutboundExchangeEntity> recentExchanges() {
		return exchangeRepository.findTop50ByOrderByCreatedAtDesc();
	}

	private Optional<AsyncOutboundExchangeEntity> findMatchingExchange(String payloadText) {
		List<AsyncOutboundExchangeEntity> exchanges = exchangeRepository.findTop50ByOrderByCreatedAtDesc();
		return exchanges.stream()
				.filter(exchange -> payloadText != null && payloadText.contains(exchange.getCorrelationId()))
				.findFirst();
	}

	public record SyncSendResult(
			String sessionId,
			String remoteAddress,
			String requestPayload,
			String responsePayload,
			String responseHex) {
	}

	public record AsyncSendResult(
			String sessionId,
			String correlationId,
			String remoteAddress,
			String requestPayload,
			String ackPayload,
			int callbackListenerPort) {
	}

	public record CallbackHandlingResult(
			byte[] ackPayload,
			String correlationId,
			String note) {
	}
}
