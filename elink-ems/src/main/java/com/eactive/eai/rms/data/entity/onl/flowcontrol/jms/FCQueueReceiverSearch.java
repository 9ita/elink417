package com.eactive.eai.rms.data.entity.onl.flowcontrol.jms;

import lombok.Data;

@Data
public class FCQueueReceiverSearch {

	/**
	 * 큐수신자
	 */
	private String searchQueRcverName;

	/**
	 * 기본큐수신자여부
	 */
	private String searchNomalQueRecvYn;

	/**
	 * 서버인스턴스명
	 */
	private String searchInstance;

	
}
