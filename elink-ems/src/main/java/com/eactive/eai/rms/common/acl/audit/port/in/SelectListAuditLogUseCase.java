package com.eactive.eai.rms.common.acl.audit.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;

public interface SelectListAuditLogUseCase {

	public Page<AuditLog> selectList(
			Pageable pageable, SelectListAuditLogCommand command);

}
