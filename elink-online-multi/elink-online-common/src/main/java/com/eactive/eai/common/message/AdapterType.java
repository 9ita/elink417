package com.eactive.eai.common.message;

public interface AdapterType {
	// SNA Response
	public static final String SNAR = "SNAR";

	// SNA No Response
	public static final String SNAN = "SNAN";

	// SNA Unsolicited
	public static final String SNAU = "SNAU";

	// IMS
	public static final String IMSR = "IMSR";

	// Socket Sync
	public static final String SCKR = "SCKR";

	// Socket Async
	public static final String SCKN = "SCKN";

	// MQ
	public static final String MQIN = "MQIN";

	// TUXEDO
	public static final String TUXR = "TUXR";

	// EJB
	public static final String EJBR = "EJBR";

	// HTTP
	public static final String HTTP = "HTTP";

}
