package com.eactive.elink.tcpmock.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "elink.tcp-mock")
public class TcpMockProperties {

	@Valid
	private final Lifecycle lifecycle = new Lifecycle();

	@Valid
	private final Header header = new Header();

	@Valid
	private final Inbound inbound = new Inbound();

	@Valid
	private final Callback callback = new Callback();

	@Valid
	private final Outbound outbound = new Outbound();

	@Valid
	private final Payload payload = new Payload();

	@Valid
	private final Templates templates = new Templates();

	public Lifecycle getLifecycle() {
		return lifecycle;
	}

	public Header getHeader() {
		return header;
	}

	public Inbound getInbound() {
		return inbound;
	}

	public Callback getCallback() {
		return callback;
	}

	public Outbound getOutbound() {
		return outbound;
	}

	public Payload getPayload() {
		return payload;
	}

	public Templates getTemplates() {
		return templates;
	}

	public static class Lifecycle {
		private boolean autoStart = true;

		public boolean isAutoStart() {
			return autoStart;
		}

		public void setAutoStart(boolean autoStart) {
			this.autoStart = autoStart;
		}
	}

	public static class Header {
		@Min(4)
		@Max(4)
		private int length = 4;

		@Min(1)
		@Max(9999)
		private int maxBodyLength = 9999;

		public int getLength() {
			return length;
		}

		public void setLength(int length) {
			this.length = length;
		}

		public int getMaxBodyLength() {
			return maxBodyLength;
		}

		public void setMaxBodyLength(int maxBodyLength) {
			this.maxBodyLength = maxBodyLength;
		}
	}

	public static class Inbound {
		@Min(1)
		@Max(65535)
		private int syncStandardPort = 41001;

		@Min(1)
		@Max(65535)
		private int syncCustomPort = 41002;

		@Min(1)
		@Max(65535)
		private int asyncStandardPort = 41003;

		@Min(1)
		@Max(65535)
		private int asyncCustomPort = 41004;

		public int getSyncStandardPort() {
			return syncStandardPort;
		}

		public void setSyncStandardPort(int syncStandardPort) {
			this.syncStandardPort = syncStandardPort;
		}

		public int getSyncCustomPort() {
			return syncCustomPort;
		}

		public void setSyncCustomPort(int syncCustomPort) {
			this.syncCustomPort = syncCustomPort;
		}

		public int getAsyncStandardPort() {
			return asyncStandardPort;
		}

		public void setAsyncStandardPort(int asyncStandardPort) {
			this.asyncStandardPort = asyncStandardPort;
		}

		public int getAsyncCustomPort() {
			return asyncCustomPort;
		}

		public void setAsyncCustomPort(int asyncCustomPort) {
			this.asyncCustomPort = asyncCustomPort;
		}
	}

	public static class Callback {
		@NotBlank
		private String targetHost = "127.0.0.1";

		@Min(1)
		@Max(65535)
		private int targetPort = 42001;

		@Min(0)
		private long dispatchDelayMillis = 300L;

		@Min(1)
		private int workerThreads = 4;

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

		public long getDispatchDelayMillis() {
			return dispatchDelayMillis;
		}

		public void setDispatchDelayMillis(long dispatchDelayMillis) {
			this.dispatchDelayMillis = dispatchDelayMillis;
		}

		public int getWorkerThreads() {
			return workerThreads;
		}

		public void setWorkerThreads(int workerThreads) {
			this.workerThreads = workerThreads;
		}
	}

	public static class Outbound {
		@Min(1)
		@Max(65535)
		private int asyncCallbackListenerPort = 41005;

		@Min(100)
		private int connectTimeoutMillis = 5000;

		@Min(100)
		private int readTimeoutMillis = 5000;

		@Min(100)
		private int asyncAckTimeoutMillis = 5000;

		private boolean callbackListenerAckEnabled = false;

		public int getAsyncCallbackListenerPort() {
			return asyncCallbackListenerPort;
		}

		public void setAsyncCallbackListenerPort(int asyncCallbackListenerPort) {
			this.asyncCallbackListenerPort = asyncCallbackListenerPort;
		}

		public int getConnectTimeoutMillis() {
			return connectTimeoutMillis;
		}

		public void setConnectTimeoutMillis(int connectTimeoutMillis) {
			this.connectTimeoutMillis = connectTimeoutMillis;
		}

		public int getReadTimeoutMillis() {
			return readTimeoutMillis;
		}

		public void setReadTimeoutMillis(int readTimeoutMillis) {
			this.readTimeoutMillis = readTimeoutMillis;
		}

		public int getAsyncAckTimeoutMillis() {
			return asyncAckTimeoutMillis;
		}

		public void setAsyncAckTimeoutMillis(int asyncAckTimeoutMillis) {
			this.asyncAckTimeoutMillis = asyncAckTimeoutMillis;
		}

		public boolean isCallbackListenerAckEnabled() {
			return callbackListenerAckEnabled;
		}

		public void setCallbackListenerAckEnabled(boolean callbackListenerAckEnabled) {
			this.callbackListenerAckEnabled = callbackListenerAckEnabled;
		}
	}

	public static class Payload {
		@NotBlank
		private String charset = "UTF-8";

		public String getCharset() {
			return charset;
		}

		public void setCharset(String charset) {
			this.charset = charset;
		}
	}

	public static class Templates {
		@NotBlank
		private String syncStandardResponse = "[[BODY_TEXT]]";

		@NotBlank
		private String syncCustomResponse = "[[BODY_TEXT]]";

		@NotBlank
		private String asyncStandardAck = "ACK|STD|[[CORRELATION_ID]]";

		@NotBlank
		private String asyncCustomAck = "ACK|CUSTOM|[[CORRELATION_ID]]";

		@NotBlank
		private String asyncStandardCallback = "CALLBACK|STD|[[CORRELATION_ID]]|[[BODY_TEXT]]";

		@NotBlank
		private String asyncCustomCallback = "CALLBACK|CUSTOM|[[CORRELATION_ID]]|[[BODY_TEXT]]";

		@NotBlank
		private String outboundAsyncCallbackAck = "ACK|CALLBACK|[[CORRELATION_ID]]";

		public String getSyncStandardResponse() {
			return syncStandardResponse;
		}

		public void setSyncStandardResponse(String syncStandardResponse) {
			this.syncStandardResponse = syncStandardResponse;
		}

		public String getSyncCustomResponse() {
			return syncCustomResponse;
		}

		public void setSyncCustomResponse(String syncCustomResponse) {
			this.syncCustomResponse = syncCustomResponse;
		}

		public String getAsyncStandardAck() {
			return asyncStandardAck;
		}

		public void setAsyncStandardAck(String asyncStandardAck) {
			this.asyncStandardAck = asyncStandardAck;
		}

		public String getAsyncCustomAck() {
			return asyncCustomAck;
		}

		public void setAsyncCustomAck(String asyncCustomAck) {
			this.asyncCustomAck = asyncCustomAck;
		}

		public String getAsyncStandardCallback() {
			return asyncStandardCallback;
		}

		public void setAsyncStandardCallback(String asyncStandardCallback) {
			this.asyncStandardCallback = asyncStandardCallback;
		}

		public String getAsyncCustomCallback() {
			return asyncCustomCallback;
		}

		public void setAsyncCustomCallback(String asyncCustomCallback) {
			this.asyncCustomCallback = asyncCustomCallback;
		}

		public String getOutboundAsyncCallbackAck() {
			return outboundAsyncCallbackAck;
		}

		public void setOutboundAsyncCallbackAck(String outboundAsyncCallbackAck) {
			this.outboundAsyncCallbackAck = outboundAsyncCallbackAck;
		}
	}
}
