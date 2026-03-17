package com.eactive.eai.rms.onl.manage.control.control;

import lombok.Data;

@Data
public class ControlManUISearch {

	/**
	 * 구분
	 * S:서비스타입, I:대외기관
	 */
	private String searchControlType;

	/**
	 * 당발/타발
	 * A:전체, H:당발, O:타발
	 */
	private String searchIo;

	/**
	 * 업무구분코드
	 */
	private String searchEaiBzwkDstcd;
	
	/**
	 * 통제선택
	 * A:전체, N:정상, C:통제
	 */
	private String searchControlSelectType;
	
	/**
	 * 통제코드
	 */
	private String searchCode;
	
}
