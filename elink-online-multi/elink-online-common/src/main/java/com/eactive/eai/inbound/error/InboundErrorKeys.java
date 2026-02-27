package com.eactive.eai.inbound.error;

public interface InboundErrorKeys {
	// SNA DFS Message
	public static final String SNA_DFS = "SD";

	// SNA TIME-OUT Message
	public static final String SNA_TIMEOUT = "ST";

	// SNA Error Message
	public static final String SNA_ERROR = "SE";

	// SNA Other Error MEssage
	public static final String SNA_OTHER = "SO";

	// Inbound Adapter를 통한 비정상 메시지 수신
	public static final String IN_UNKNOWN = "IU";

	// Inbound Request Dispatcher에서 EAI메시지를 생성하기전 오류발생
	public static final String IN_ERROR = "IE";

	public static final String TAS_START = "TS";
}
