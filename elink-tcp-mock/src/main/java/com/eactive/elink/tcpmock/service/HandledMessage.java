package com.eactive.elink.tcpmock.service;

import com.eactive.elink.tcpmock.model.MessageEventType;

public record HandledMessage(
		byte[] immediateResponse,
		MessageEventType immediateEventType,
		String correlationId,
		String note) {

	public static HandledMessage none(String note) {
		return new HandledMessage(null, null, null, note);
	}
}
