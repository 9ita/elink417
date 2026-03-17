package com.eactive.eai.rms.onl.manage.inflow.history;

import lombok.Data;

@Data
public class InflowControlHistoryManUISearch {
	
	/**
	 * 유량제어일 시작(2023-12-21)
	 */
	private String searchStartYYYYMMDD;

	/**
	 * 유량제어일 끝(2023-12-21)
	 */
	private String searchEndYYYYMMDD;

	/**
	 * 유량제어일 시작(20231221)
	 */
	private String searchStartDate;
	
	/**
	 * 유량제어일 끝(20231221)
	 */
	private String searchEndDate;
}
