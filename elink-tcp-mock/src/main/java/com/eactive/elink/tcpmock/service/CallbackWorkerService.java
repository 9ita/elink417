package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.concurrent.Executor;

@Service
public class CallbackWorkerService {

	private final Executor callbackExecutor;
	private final SocketIoService socketIoService;
	private final TcpMockProperties properties;
	private final TrafficLogService trafficLogService;
	private final RuntimeMonitorService runtimeMonitorService;
	private final PayloadFormatter payloadFormatter;

	public CallbackWorkerService(
			@Qualifier("callbackExecutor") Executor callbackExecutor,
			SocketIoService socketIoService,
			TcpMockProperties properties,
			TrafficLogService trafficLogService,
			RuntimeMonitorService runtimeMonitorService,
			PayloadFormatter payloadFormatter) {
		this.callbackExecutor = callbackExecutor;
		this.socketIoService = socketIoService;
		this.properties = properties;
		this.trafficLogService = trafficLogService;
		this.runtimeMonitorService = runtimeMonitorService;
		this.payloadFormatter = payloadFormatter;
	}

	public void dispatch(ChannelKey channelKey, String correlationId, String sessionId, byte[] callbackPayload) {
		callbackExecutor.execute(() -> {
			String remoteAddress = properties.getCallback().getTargetHost() + ":" + properties.getCallback().getTargetPort();
			try {
				if (properties.getCallback().getDispatchDelayMillis() > 0) {
					Thread.sleep(properties.getCallback().getDispatchDelayMillis());
				}
				socketIoService.sendFireAndForget(
						properties.getCallback().getTargetHost(),
						properties.getCallback().getTargetPort(),
						callbackPayload,
						properties.getOutbound().getConnectTimeoutMillis(),
						properties.getOutbound().getReadTimeoutMillis());
				runtimeMonitorService.recordCallback(channelKey, sessionId, remoteAddress, callbackPayload, "callback sent");
				trafficLogService.log(channelKey, MessageEventType.CALLBACK_SENT, sessionId, correlationId, remoteAddress, callbackPayload, "callback sent");
			} catch (Exception exception) {
				String note = "callback dispatch failed: " + exception.getMessage();
				runtimeMonitorService.recordError(channelKey, sessionId, remoteAddress, note);
				trafficLogService.log(channelKey, MessageEventType.ERROR, sessionId, correlationId, remoteAddress, callbackPayload, note);
			}
		});
	}
}
