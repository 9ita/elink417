package com.eactive.elink.tcpmock.entity;

import com.eactive.elink.tcpmock.model.OutboundAsyncStatus;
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
@Table(name = "async_outbound_exchange")
public class AsyncOutboundExchangeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 120)
	private String correlationId;

	@Column(nullable = false, length = 255)
	private String targetHost;

	@Column(nullable = false)
	private int targetPort;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private OutboundAsyncStatus status;

	@Lob
	private String requestPayload;

	@Lob
	private String ackPayload;

	@Lob
	private String callbackPayload;

	@Column(nullable = false)
	private Instant createdAt;

	private Instant ackAt;

	private Instant callbackAt;

	@Column(length = 500)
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

	public String getCorrelationId() {
		return correlationId;
	}

	public void setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
	}

	public String getTargetHost() {
		return targetHost;
	}

	public void setTargetHost(String targetHost) {
		this.targetHost = targetHost;
	}

	public int getTargetPort() {
		return targetPort;
	}

	public void setTargetPort(int targetPort) {
		this.targetPort = targetPort;
	}

	public OutboundAsyncStatus getStatus() {
		return status;
	}

	public void setStatus(OutboundAsyncStatus status) {
		this.status = status;
	}

	public String getRequestPayload() {
		return requestPayload;
	}

	public void setRequestPayload(String requestPayload) {
		this.requestPayload = requestPayload;
	}

	public String getAckPayload() {
		return ackPayload;
	}

	public void setAckPayload(String ackPayload) {
		this.ackPayload = ackPayload;
	}

	public String getCallbackPayload() {
		return callbackPayload;
	}

	public void setCallbackPayload(String callbackPayload) {
		this.callbackPayload = callbackPayload;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getAckAt() {
		return ackAt;
	}

	public void setAckAt(Instant ackAt) {
		this.ackAt = ackAt;
	}

	public Instant getCallbackAt() {
		return callbackAt;
	}

	public void setCallbackAt(Instant callbackAt) {
		this.callbackAt = callbackAt;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
