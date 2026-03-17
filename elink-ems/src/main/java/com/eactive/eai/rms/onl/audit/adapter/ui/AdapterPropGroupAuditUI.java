package com.eactive.eai.rms.onl.audit.adapter.ui;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdapterPropGroupAuditUI extends AuditUI {
	/**
	 * 어댑터 프러퍼티 그룹 이름
	 */
	private String prptygroupname;

	/**
	 * 어댑터 프러퍼티 그룹 설명
	 */
	private String prptygroupdesc;

	/**
	 * 어댑터 프러퍼티
	 */
	@JsonInclude(Include.NON_NULL)
    private List<AdapterPropAuditUI> adapterProps;
}
