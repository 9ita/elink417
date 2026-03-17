package com.eactive.eai.rms.onl.audit.adapter.ui;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AuditUI {

	@JsonInclude(Include.NON_NULL)
	private Long revNo;

	@JsonInclude(Include.NON_NULL)
    private String revTstmp;

	@JsonInclude(Include.NON_NULL)
    private String revUserId;
	
	@JsonInclude(Include.NON_NULL)
    private String revType;

}
