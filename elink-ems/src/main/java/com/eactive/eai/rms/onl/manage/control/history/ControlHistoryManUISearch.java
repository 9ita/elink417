package com.eactive.eai.rms.onl.manage.control.history;

import lombok.Data;

@Data
public class ControlHistoryManUISearch {

	/**
	 * 통제일 시작(2023-12-21)
	 */
	private String searchStartYYYYMMDD;

	/**
	 * 통제일 끝(2023-12-21)
	 */
	private String searchEndYYYYMMDD;

	/**
	 * 통제일 시작(20231221)
	 */
	private String searchStartDate;
	
	/**
	 * 통제일 끝(20231221)
	 */
	private String searchEndDate;
}
