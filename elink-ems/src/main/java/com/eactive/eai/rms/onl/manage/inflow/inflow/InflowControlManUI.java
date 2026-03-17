package com.eactive.eai.rms.onl.manage.inflow.inflow;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class InflowControlManUI {
	/**
	 * 타입
	 */
	@JsonProperty("TYPE")
	private String type;

	/**
	 * 유량제어 이름
	 */
	@JsonProperty("NAME")
	private String name;

	/**
	 * 설명
	 */
	@JsonProperty("DESC")
	private String desc;

	/**
	 * 임계치
	 */
	@JsonProperty("THRESHOLD")
	private Integer threshold;

	/**
	 * 초당 임계치
	 */
	@JsonProperty("THRESHOLDPERSECOND")
	private Integer thresholdPerSecond;

	/**
	 * 임계치 TimeUnit
	 */
	@JsonProperty("THRESHOLDTIMEUNIT")
	private String thresholdTimeUnit;

	/**
	 * 사용여부
	 */
	@JsonProperty("USEYN")
	private String useYn;
}
