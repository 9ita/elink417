package com.eactive.elink.tcpmock.web;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.entity.AsyncOutboundExchangeEntity;
import com.eactive.elink.tcpmock.entity.TrafficLogEntity;
import com.eactive.elink.tcpmock.service.OutboundMessageService;
import com.eactive.elink.tcpmock.service.RuntimeMonitorService;
import com.eactive.elink.tcpmock.service.TcpServerManager;
import com.eactive.elink.tcpmock.service.TrafficLogService;
import com.eactive.elink.tcpmock.web.dto.AsyncSendRequest;
import com.eactive.elink.tcpmock.web.dto.SyncSendRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MockApiController {

	private final TcpServerManager tcpServerManager;
	private final TcpMockProperties properties;
	private final RuntimeMonitorService runtimeMonitorService;
	private final TrafficLogService trafficLogService;
	private final OutboundMessageService outboundMessageService;

	public MockApiController(
			TcpServerManager tcpServerManager,
			TcpMockProperties properties,
			RuntimeMonitorService runtimeMonitorService,
			TrafficLogService trafficLogService,
			OutboundMessageService outboundMessageService) {
		this.tcpServerManager = tcpServerManager;
		this.properties = properties;
		this.runtimeMonitorService = runtimeMonitorService;
		this.trafficLogService = trafficLogService;
		this.outboundMessageService = outboundMessageService;
	}

	@GetMapping("/runtime")
	public Map<String, Object> runtime() {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("started", tcpServerManager.isRunning());
		response.put("headerLength", properties.getHeader().getLength());
		response.put("maxBodyLength", properties.getHeader().getMaxBodyLength());
		response.put("channels", runtimeMonitorService.snapshotChannels());
		response.put("sessions", runtimeMonitorService.snapshotSessions());
		response.put("callbackTarget", Map.of(
				"host", properties.getCallback().getTargetHost(),
				"port", properties.getCallback().getTargetPort(),
				"delayMillis", properties.getCallback().getDispatchDelayMillis()));
		response.put("callbackListener", Map.of(
				"port", properties.getOutbound().getAsyncCallbackListenerPort(),
				"ackEnabled", properties.getOutbound().isCallbackListenerAckEnabled()));
		response.put("logs", mapLogs(trafficLogService.recentLogs(120)));
		response.put("asyncExchanges", mapExchanges(outboundMessageService.recentExchanges()));
		return response;
	}

	@PostMapping("/outbound/sync")
	public OutboundMessageService.SyncSendResult sendSync(@Valid @RequestBody SyncSendRequest request) {
		return outboundMessageService.sendSync(request.host(), request.port(), request.payload(), request.timeoutMillis());
	}

	@PostMapping("/outbound/async")
	public OutboundMessageService.AsyncSendResult sendAsync(@Valid @RequestBody AsyncSendRequest request) {
		return outboundMessageService.sendAsync(request.host(), request.port(), request.payload(), request.correlationId(), request.timeoutMillis());
	}

	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ExceptionHandler(IllegalStateException.class)
	public Map<String, String> handleIllegalState(IllegalStateException exception) {
		return Map.of("message", exception.getMessage());
	}

	private List<Map<String, Object>> mapLogs(List<TrafficLogEntity> logs) {
		return logs.stream().map(log -> {
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("createdAt", log.getCreatedAt());
			item.put("channelKey", log.getChannelKey());
			item.put("eventType", log.getEventType());
			item.put("sessionId", log.getSessionId());
			item.put("correlationId", log.getCorrelationId());
			item.put("remoteAddress", log.getRemoteAddress());
			item.put("payloadText", log.getPayloadText());
			item.put("payloadHex", log.getPayloadHex());
			item.put("note", log.getNote());
			return item;
		}).toList();
	}

	private List<Map<String, Object>> mapExchanges(List<AsyncOutboundExchangeEntity> exchanges) {
		return exchanges.stream().map(exchange -> {
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("createdAt", exchange.getCreatedAt());
			item.put("correlationId", exchange.getCorrelationId());
			item.put("targetHost", exchange.getTargetHost());
			item.put("targetPort", exchange.getTargetPort());
			item.put("status", exchange.getStatus());
			item.put("requestPayload", exchange.getRequestPayload());
			item.put("ackPayload", exchange.getAckPayload());
			item.put("callbackPayload", exchange.getCallbackPayload());
			item.put("ackAt", exchange.getAckAt());
			item.put("callbackAt", exchange.getCallbackAt());
			item.put("note", exchange.getNote());
			return item;
		}).toList();
	}
}
