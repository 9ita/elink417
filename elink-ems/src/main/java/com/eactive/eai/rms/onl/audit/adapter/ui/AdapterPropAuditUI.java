package com.eactive.eai.rms.onl.audit.adapter.ui;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdapterPropAuditUI extends AuditUI {
	
	/**
	 * 어댑터 프러퍼티 그룹 이름
	 */
	private String prptygroupname;

	/**
	 * 어댑터 프러퍼티 이름
	 */
	private String prptyname;

	/**
	 * 어댑터 프러퍼티 값
	 */
	private String prpty2val;

}
