package com.eactive.eai.rms.onl.manage.inflow.history;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class InflowControlHistoryManUI {
	
	/**
	 * 업무구분
	 */
	@JsonProperty("EAIBZWKDSTCD")
	private String eaibzwkdstcd;

	/**
	 * 메시지수신일시
	 */
	@JsonProperty("MSGDPSTYMS")
	private String msgdpstyms;

	/**
	 * 시스템서비스일련번호
	 */
	@JsonProperty("EAISVCSERNO")
	private String eaisvcserno;
	
	/**
	 * 타입
	 */
	@JsonProperty("TYPE")
	private String type;

	/**
	 * 유량제어 이름
	 */
	@JsonProperty("ADPTRBZWKGROUPNAME")
	private String adptrbzwkgroupname;

	/**
	 * 서버인스턴스명
	 */
	@JsonProperty("EAISEVRINSTNCNAME")
	private String eaisevrinstncname;

	/**
	 * EAI서비스코드
	 */
	@JsonProperty("EAISVCNAME")
	private String eaisvcname;
	
	/**
	 * 임계치
	 */
	@JsonProperty("THRESHOLD")
	private Integer threshold;

	/**
	 * 초당 임계치
	 */
	@JsonProperty("THRESHOLDPERSECOND")
	private Integer thresholdpersecond;

	/**
	 * 임계치 TimeUnit
	 */
	@JsonProperty("THRESHOLDTIMEUNIT")
	private String thresholdtimeunit;


}
