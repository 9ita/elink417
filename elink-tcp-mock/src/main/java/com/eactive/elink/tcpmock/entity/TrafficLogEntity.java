package com.eactive.elink.tcpmock.entity;

import com.eactive.elink.tcpmock.model.ChannelKey;
import com.eactive.elink.tcpmock.model.MessageEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "traffic_log")
public class TrafficLogEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Instant createdAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 40)
	private ChannelKey channelKey;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 40)
	private MessageEventType eventType;

	@Column(length = 120)
	private String sessionId;

	@Column(length = 120)
	private String correlationId;

	@Column(length = 255)
	private String remoteAddress;

	private Integer payloadLength;

	@Lob
	private String payloadText;

	@Lob
	private String payloadHex;

	@Column(length = 1000)
	private String note;

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public Long getId() {
		return id;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public ChannelKey getChannelKey() {
		return channelKey;
	}

	public void setChannelKey(ChannelKey channelKey) {
		this.channelKey = channelKey;
	}

	public MessageEventType getEventType() {
		return eventType;
	}

	public void setEventType(MessageEventType eventType) {
		this.eventType = eventType;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getCorrelationId() {
		return correlationId;
	}

	public void setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
	}

	public String getRemoteAddress() {
		return remoteAddress;
	}

	public void setRemoteAddress(String remoteAddress) {
		this.remoteAddress = remoteAddress;
	}

	public Integer getPayloadLength() {
		return payloadLength;
	}

	public void setPayloadLength(Integer payloadLength) {
		this.payloadLength = payloadLength;
	}

	public String getPayloadText() {
		return payloadText;
	}

	public void setPayloadText(String payloadText) {
		this.payloadText = payloadText;
	}

	public String getPayloadHex() {
		return payloadHex;
	}

	public void setPayloadHex(String payloadHex) {
		this.payloadHex = payloadHex;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
