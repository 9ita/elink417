package com.eactive.eai.rms.data.entity.onl.flowcontrol.jms;

import lombok.Data;

@Data
public class QueueMonitorSearch {

	/**
	 * 비동기거래큐명
	 */
	private String searchNonSynczTranQueName;

	/**
	 * 서버인스턴스명
	 */
	private String searchSevrinstncname;

	/**
	 * EAI업무구분 코드
	 */
	private String searchBzwkdstcd;

	/**
	 * AI큐업무세부내용
	 */
	private String searchQuebzwkdtalsctnt;

	/**
	 * 사용여부코드
	 */
	private String searchQueuseyn;
}
