package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.net.SocketAddress;

public class InboundTcpHandler extends SimpleChannelInboundHandler<byte[]> {

	private final ChannelKey channelKey;
	private final InboundMessageService inboundMessageService;
	private final RuntimeMonitorService runtimeMonitorService;
	private final TrafficLogService trafficLogService;

	public InboundTcpHandler(
			ChannelKey channelKey,
			InboundMessageService inboundMessageService,
			RuntimeMonitorService runtimeMonitorService,
			TrafficLogService trafficLogService) {
		this.channelKey = channelKey;
		this.inboundMessageService = inboundMessageService;
		this.runtimeMonitorService = runtimeMonitorService;
		this.trafficLogService = trafficLogService;
	}

	@Override
	public void channelActive(ChannelHandlerContext context) {
		runtimeMonitorService.sessionOpened(channelKey, sessionId(context), remoteAddress(context));
	}

	@Override
	public void channelInactive(ChannelHandlerContext context) {
		runtimeMonitorService.sessionClosed(channelKey, sessionId(context));
	}

	@Override
	protected void channelRead0(ChannelHandlerContext context, byte[] request) {
		String sessionId = sessionId(context);
		String remoteAddress = remoteAddress(context);

		runtimeMonitorService.recordRequest(channelKey, sessionId, remoteAddress, request, "message received");
		trafficLogService.log(channelKey, MessageEventType.RECEIVED, sessionId, null, remoteAddress, request, "message received");

		HandledMessage handledMessage = inboundMessageService.handle(channelKey, sessionId, remoteAddress, request);
		if (handledMessage.immediateResponse() == null) {
			return;
		}

		context.writeAndFlush(handledMessage.immediateResponse()).addListener(future -> {
			if (future.isSuccess()) {
				runtimeMonitorService.recordResponse(channelKey, sessionId, remoteAddress, handledMessage.immediateResponse(), handledMessage.note());
				trafficLogService.log(
						channelKey,
						handledMessage.immediateEventType(),
						sessionId,
						handledMessage.correlationId(),
						remoteAddress,
						handledMessage.immediateResponse(),
						handledMessage.note());
			} else {
				String note = "write failed: " + future.cause().getMessage();
				runtimeMonitorService.recordError(channelKey, sessionId, remoteAddress, note);
				trafficLogService.log(channelKey, MessageEventType.ERROR, sessionId, handledMessage.correlationId(), remoteAddress, handledMessage.immediateResponse(), note);
			}
		});
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext context, Throwable cause) {
		String note = "session error: " + cause.getMessage();
		runtimeMonitorService.recordError(channelKey, sessionId(context), remoteAddress(context), note);
		trafficLogService.log(channelKey, MessageEventType.ERROR, sessionId(context), null, remoteAddress(context), null, note);
		context.close();
	}

	private String sessionId(ChannelHandlerContext context) {
		return context.channel().id().asShortText();
	}

	private String remoteAddress(ChannelHandlerContext context) {
		SocketAddress address = context.channel().remoteAddress();
		return address == null ? "unknown" : address.toString();
	}
}
