package com.eactive.eai.rms.common.acl.audit.port.out;

import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;

public interface SelectDetailAuditLogPort {

	AuditLog getById(Long id);

}
