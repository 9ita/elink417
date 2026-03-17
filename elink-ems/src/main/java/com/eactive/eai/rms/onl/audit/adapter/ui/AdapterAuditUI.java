package com.eactive.eai.rms.onl.audit.adapter.ui;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdapterAuditUI extends AuditUI {

	/**
	 * 어댑터 업무그룹명
	 */
	private String adptrbzwkgroupname;

	/**
	 * 어댑터 업무명"
	 */
	private String adptrbzwkname;

    /**
     * EAI 서버인스턴스 명
     */
    private String eaisevrinstncname;

    /**
     * 리스너 클래스 명
     */
    private String lstnerclsname;

    /**
     * 테스트 클래스 명
     */
    private String testclsname;

    /**
     * 프라퍼티 그룹 명
     */
    private String prptygroupname;

    /**
     * 어댑터 설명
     */
    private String adptrdesc;

    /**
     * 어댑터 프러퍼티 그룹
     */
    @JsonInclude(Include.NON_NULL)
    private AdapterPropGroupAuditUI adapterPropGroup;
}
