package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.model.ChannelKey;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class TcpServerManager {

	private static final Logger log = LoggerFactory.getLogger(TcpServerManager.class);

	private final TcpMockProperties properties;
	private final FixedLengthHeaderCodec codec;
	private final InboundMessageService inboundMessageService;
	private final RuntimeMonitorService runtimeMonitorService;
	private final TrafficLogService trafficLogService;
	private final Map<ChannelKey, Channel> channels = new EnumMap<>(ChannelKey.class);

	private EventLoopGroup bossGroup;
	private EventLoopGroup workerGroup;
	private volatile boolean running;

	public TcpServerManager(
			TcpMockProperties properties,
			FixedLengthHeaderCodec codec,
			InboundMessageService inboundMessageService,
			RuntimeMonitorService runtimeMonitorService,
			TrafficLogService trafficLogService) {
		this.properties = properties;
		this.codec = codec;
		this.inboundMessageService = inboundMessageService;
		this.runtimeMonitorService = runtimeMonitorService;
		this.trafficLogService = trafficLogService;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onReady() {
		if (properties.getLifecycle().isAutoStart()) {
			start();
		}
	}

	public synchronized void start() {
		if (running) {
			return;
		}
		bossGroup = new NioEventLoopGroup(1);
		workerGroup = new NioEventLoopGroup();
		try {
			register(ChannelKey.SYNC_STANDARD, properties.getInbound().getSyncStandardPort());
			register(ChannelKey.SYNC_CUSTOM, properties.getInbound().getSyncCustomPort());
			register(ChannelKey.ASYNC_STANDARD, properties.getInbound().getAsyncStandardPort());
			register(ChannelKey.ASYNC_CUSTOM, properties.getInbound().getAsyncCustomPort());
			register(ChannelKey.OUTBOUND_ASYNC_CALLBACK, properties.getOutbound().getAsyncCallbackListenerPort());
			running = true;
			log.info("TCP mock listeners started");
		} catch (Exception exception) {
			stop();
			throw new IllegalStateException("failed to start tcp listeners", exception);
		}
	}

	@PreDestroy
	public synchronized void stop() {
		channels.values().forEach(channel -> {
			if (channel != null) {
				channel.close().awaitUninterruptibly();
			}
		});
		channels.clear();
		if (bossGroup != null) {
			bossGroup.shutdownGracefully().awaitUninterruptibly();
			bossGroup = null;
		}
		if (workerGroup != null) {
			workerGroup.shutdownGracefully().awaitUninterruptibly();
			workerGroup = null;
		}
		running = false;
	}

	public boolean isRunning() {
		return running;
	}

	private void register(ChannelKey channelKey, int port) throws InterruptedException {
		ServerBootstrap bootstrap = new ServerBootstrap();
		bootstrap.group(bossGroup, workerGroup)
				.channel(NioServerSocketChannel.class)
				.childOption(ChannelOption.SO_KEEPALIVE, true)
				.childHandler(new ChannelInitializer<SocketChannel>() {
					@Override
					protected void initChannel(SocketChannel channel) {
						channel.pipeline().addLast(new NettyFixedLengthFrameDecoder(codec));
						channel.pipeline().addLast(new NettyFixedLengthFrameEncoder(codec));
						channel.pipeline().addLast(new InboundTcpHandler(channelKey, inboundMessageService, runtimeMonitorService, trafficLogService));
					}
				});
		Channel channel = bootstrap.bind(port).sync().channel();
		channels.put(channelKey, channel);
		log.info("Listener [{}] started on port {}", channelKey.name(), port);
	}
}
