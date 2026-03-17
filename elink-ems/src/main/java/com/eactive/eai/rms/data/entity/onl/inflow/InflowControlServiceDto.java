package com.eactive.eai.rms.data.entity.onl.inflow;

import lombok.Data;

@Data
public class InflowControlServiceDto {
	
	/**
	 * 타입
	 */
	private String type;

	/**
	 * 유량제어 이름
	 */
	private String name;

	/**
	 * 설명
	 */
	private String desc;
	
	/**
	 * 임계치
	 */
	private Integer threshold = 0;

	/**
	 * 초당 임계치
	 */
	private Integer thresholdPerSecond = 0;

	/**
	 * 임계치 TimeUnit
	 */
	private String thresholdTimeUnit;

	/**
	 * 사용여부
	 */
	private String useYn = "0";
}
