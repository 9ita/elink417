package com.eactive.eai.rms.onl.transaction.online;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class TransactionOnlineUI {

	/** 업무 코드 */
	@JsonProperty("BIZCODE")
	private String bizCode;

	/** 업무 이름 */
	@JsonProperty("BIZNAME")
	private String bizName;

	/** 처리 건수 100 */
	@JsonProperty("P100")
	private Integer proc100;

	/** 처리 건수 200 */
	@JsonProperty("P200")
	private Integer proc200;

	/** 처리 건수 300 */
	@JsonProperty("P300")
	private Integer proc300;

	/** 처리 건수 400 */
	@JsonProperty("P400")
	private Integer proc400;

	/** 오류 건수 100 */
	@JsonProperty("E100")
	private Integer error100;

	/** 오류 건수 200 */
	@JsonProperty("E200")
	private Integer error200;

	/** 오류 건수 300 */
	@JsonProperty("E300")
	private Integer error300;

	/** 오류 건수 400 */
	@JsonProperty("E400")
	private Integer error400;

	/** 오류 건수 900 */
	@JsonProperty("E900")
	private Integer error900;

	/** 오류 건수 9300 */
	@JsonProperty("E9300")
	private Integer error9300;

	/** 오류 건수 9400 */
	@JsonProperty("E9400")
	private Integer error9400;

	/** 오류 건수 9900 */
	@JsonProperty("E9900")
	private Integer error9900;

	/** 평균 EAI 처리 시간 */
	@JsonProperty("AVGEAI")
	private String avgEai;

	/** 평균 PSV 처리 시간 */
	@JsonProperty("AVGPSV")
	private String avgPsv;

	/** 평균 총 처리 시간 */
	@JsonProperty("AVGTOTAL")
	private String avgTotal;

}
