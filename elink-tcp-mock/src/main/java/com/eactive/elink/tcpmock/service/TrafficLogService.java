package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.entity.TrafficLogEntity;
import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import com.eactive.elink.tcpmock.repository.TrafficLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrafficLogService {

	private final TrafficLogRepository repository;
	private final PayloadFormatter payloadFormatter;

	public TrafficLogService(TrafficLogRepository repository, PayloadFormatter payloadFormatter) {
		this.repository = repository;
		this.payloadFormatter = payloadFormatter;
	}

	public TrafficLogEntity log(
			ChannelKey channelKey,
			MessageEventType eventType,
			String sessionId,
			String correlationId,
			String remoteAddress,
			byte[] payload,
			String note) {
		TrafficLogEntity entity = new TrafficLogEntity();
		entity.setChannelKey(channelKey);
		entity.setEventType(eventType);
		entity.setSessionId(sessionId);
		entity.setCorrelationId(correlationId);
		entity.setRemoteAddress(remoteAddress);
		entity.setPayloadLength(payload == null ? 0 : payload.length);
		entity.setPayloadText(payloadFormatter.normalize(payloadFormatter.toText(payload)));
		entity.setPayloadHex(payloadFormatter.toHex(payload));
		entity.setNote(note);
		return repository.save(entity);
	}

	public List<TrafficLogEntity> recentLogs(int limit) {
		List<TrafficLogEntity> logs = repository.findTop200ByOrderByCreatedAtDesc();
		return logs.stream().limit(limit).toList();
	}
}
