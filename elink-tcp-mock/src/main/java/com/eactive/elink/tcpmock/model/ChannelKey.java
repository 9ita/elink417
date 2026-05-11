package com.eactive.elink.tcpmock.model;

public enum ChannelKey {
	SYNC_STANDARD("SYNC / Standard"),
	SYNC_CUSTOM("SYNC / Custom"),
	ASYNC_STANDARD("ASYNC / Standard"),
	ASYNC_CUSTOM("ASYNC / Custom"),
	OUTBOUND_SYNC("Outbound / SYNC"),
	OUTBOUND_ASYNC("Outbound / ASYNC"),
	OUTBOUND_ASYNC_CALLBACK("Outbound / ASYNC Callback");

	private final String displayName;

	ChannelKey(String displayName) {
		this.displayName = displayName;
	}

	public String getDisplayName() {
		return displayName;
	}
}
