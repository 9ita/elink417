package com.eactive.eai.rms.onl.manage.serviceinfo.jmsqueue;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class JmsQueueManUI {

	/**
	 * 비동기거래큐명
	 */
	@JsonProperty("NONSYNCZTRANQUENAME")
	private String nonSynczTranQueName;

	/**
	 * 서버인스턴스명
	 */
	@JsonProperty("SEVRINSTNCNAME")
	private String sevrInstncName;

	/**
	 * EAI업무구분 코드
	 */
	@JsonProperty("BZWKDSTCD")
	private String bzwkDstcd;

	/**
	 * 큐상세
	 */
	@JsonProperty("QUEBZWKCTNT")
	private String queBzwkCtnt;

	/**
	 * 사용여부코드
	 */
	@JsonProperty("QUEUSEYN")
	private String queUseYn;

	/**
	 * 사용여부코드 이름
	 */
	@JsonProperty("QUEUSEYNNAME")
	private String queuseynname;

	/**
	 * 구분코드
	 */
	@JsonProperty("QUEUSAGDSTCD")
	private String queUsagDstcd;

	/**
	 * 구분코드이름
	 */
	@JsonProperty("QUEUSAGDSTNAME")
	private String queusagdstcdname;

	/**
	 * 큐설명
	 */
	@JsonProperty("QUEBZWKDTALSCTNT")
	private String queBzwkDtalsCtnt;

	/**
	 * EAI큐임계치값
	 */
	@JsonProperty("EAIQUECRTCNMVLVAL")
	private BigDecimal eaiQueCrtcnmvlVal;

}
