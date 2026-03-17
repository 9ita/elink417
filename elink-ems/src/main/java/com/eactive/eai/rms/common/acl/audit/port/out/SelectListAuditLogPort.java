package com.eactive.eai.rms.common.acl.audit.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;

public interface SelectListAuditLogPort {

	Page<AuditLog> findPage(Pageable pageable, SelectListAuditLogCommand command);

}
