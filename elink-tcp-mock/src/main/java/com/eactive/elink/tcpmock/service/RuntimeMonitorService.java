package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.config.TcpMockProperties;
import com.eactive.elink.tcpmock.model.ChannelKey;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RuntimeMonitorService {

	private final PayloadFormatter payloadFormatter;
	private final TcpMockProperties properties;
	private final Map<ChannelKey, ChannelMetrics> metrics = new EnumMap<>(ChannelKey.class);
	private final ConcurrentHashMap<String, ActiveSessionState> activeSessions = new ConcurrentHashMap<>();

	public RuntimeMonitorService(PayloadFormatter payloadFormatter, TcpMockProperties properties) {
		this.payloadFormatter = payloadFormatter;
		this.properties = properties;
		for (ChannelKey key : ChannelKey.values()) {
			metrics.put(key, new ChannelMetrics());
		}
	}

	public void sessionOpened(ChannelKey channelKey, String sessionId, String remoteAddress) {
		ChannelMetrics channelMetrics = metrics.get(channelKey);
		channelMetrics.activeSessions.incrementAndGet();
		channelMetrics.lastRemoteAddress = remoteAddress;
		channelMetrics.lastUpdatedAt = Instant.now();
		activeSessions.put(compoundKey(channelKey, sessionId),
				new ActiveSessionState(channelKey, sessionId, remoteAddress, Instant.now(), Instant.now()));
	}

	public void sessionClosed(ChannelKey channelKey, String sessionId) {
		ChannelMetrics channelMetrics = metrics.get(channelKey);
		channelMetrics.activeSessions.updateAndGet(current -> Math.max(0L, current - 1L));
		channelMetrics.lastUpdatedAt = Instant.now();
		activeSessions.remove(compoundKey(channelKey, sessionId));
	}

	public void recordRequest(ChannelKey channelKey, String sessionId, String remoteAddress, byte[] payload, String note) {
		ChannelMetrics channelMetrics = metrics.get(channelKey);
		channelMetrics.requestCount.incrementAndGet();
		channelMetrics.lastRequestPreview = payloadFormatter.preview(payload);
		channelMetrics.lastRemoteAddress = remoteAddress;
		channelMetrics.lastNote = note;
		channelMetrics.lastUpdatedAt = Instant.now();
		updateSession(channelKey, sessionId, remoteAddress);
	}

	public void recordResponse(ChannelKey channelKey, String sessionId, String remoteAddress, byte[] payload, String note) {
		ChannelMetrics channelMetrics = metrics.get(channelKey);
		channelMetrics.responseCount.incrementAndGet();
		channelMetrics.lastResponsePreview = payloadFormatter.preview(payload);
		channelMetrics.lastRemoteAddress = remoteAddress;
		channelMetrics.lastNote = note;
		channelMetrics.lastUpdatedAt = Instant.now();
		updateSession(channelKey, sessionId, remoteAddress);
	}

	public void recordCallback(ChannelKey channelKey, String sessionId, String remoteAddress, byte[] payload, String note) {
		ChannelMetrics channelMetrics = metrics.get(channelKey);
		channelMetrics.callbackCount.incrementAndGet();
		channelMetrics.lastResponsePreview = payloadFormatter.preview(payload);
		channelMetrics.lastRemoteAddress = remoteAddress;
		channelMetrics.lastNote = note;
		channelMetrics.lastUpdatedAt = Instant.now();
		updateSession(channelKey, sessionId, remoteAddress);
	}

	public void recordError(ChannelKey channelKey, String sessionId, String remoteAddress, String note) {
		ChannelMetrics channelMetrics = metrics.get(channelKey);
		channelMetrics.errorCount.incrementAndGet();
		channelMetrics.lastRemoteAddress = remoteAddress;
		channelMetrics.lastNote = note;
		channelMetrics.lastUpdatedAt = Instant.now();
		updateSession(channelKey, sessionId, remoteAddress);
	}

	public List<ChannelState> snapshotChannels() {
		List<ChannelState> states = new ArrayList<>();
		for (ChannelKey key : ChannelKey.values()) {
			ChannelMetrics metric = metrics.get(key);
			states.add(new ChannelState(
					key.name(),
					key.getDisplayName(),
					portOf(key),
					metric.activeSessions.get(),
					metric.requestCount.get(),
					metric.responseCount.get(),
					metric.callbackCount.get(),
					metric.errorCount.get(),
					metric.lastRemoteAddress,
					metric.lastRequestPreview,
					metric.lastResponsePreview,
					metric.lastNote,
					metric.lastUpdatedAt));
		}
		return states;
	}

	public List<ActiveSessionState> snapshotSessions() {
		return activeSessions.values().stream()
				.sorted(Comparator.comparing(ActiveSessionState::lastSeenAt).reversed())
				.toList();
	}

	private void updateSession(ChannelKey channelKey, String sessionId, String remoteAddress) {
		if (sessionId == null || sessionId.isBlank()) {
			return;
		}
		String compoundKey = compoundKey(channelKey, sessionId);
		activeSessions.computeIfPresent(compoundKey, (key, state) ->
				new ActiveSessionState(state.channelKey(), state.sessionId(), remoteAddress, state.openedAt(), Instant.now()));
	}

	private String compoundKey(ChannelKey channelKey, String sessionId) {
		return channelKey.name() + ":" + sessionId;
	}

	private Integer portOf(ChannelKey key) {
		return switch (key) {
			case SYNC_STANDARD -> properties.getInbound().getSyncStandardPort();
			case SYNC_CUSTOM -> properties.getInbound().getSyncCustomPort();
			case ASYNC_STANDARD -> properties.getInbound().getAsyncStandardPort();
			case ASYNC_CUSTOM -> properties.getInbound().getAsyncCustomPort();
			case OUTBOUND_ASYNC_CALLBACK -> properties.getOutbound().getAsyncCallbackListenerPort();
			case OUTBOUND_SYNC, OUTBOUND_ASYNC -> null;
		};
	}

	public record ChannelState(
			String key,
			String displayName,
			Integer port,
			long activeSessions,
			long requestCount,
			long responseCount,
			long callbackCount,
			long errorCount,
			String lastRemoteAddress,
			String lastRequestPreview,
			String lastResponsePreview,
			String lastNote,
			Instant lastUpdatedAt) {
	}

	public record ActiveSessionState(
			ChannelKey channelKey,
			String sessionId,
			String remoteAddress,
			Instant openedAt,
			Instant lastSeenAt) {
	}

	private static class ChannelMetrics {
		private final AtomicLong activeSessions = new AtomicLong();
		private final AtomicLong requestCount = new AtomicLong();
		private final AtomicLong responseCount = new AtomicLong();
		private final AtomicLong callbackCount = new AtomicLong();
		private final AtomicLong errorCount = new AtomicLong();
		private volatile String lastRemoteAddress;
		private volatile String lastRequestPreview;
		private volatile String lastResponsePreview;
		private volatile String lastNote;
		private volatile Instant lastUpdatedAt;
	}
}
