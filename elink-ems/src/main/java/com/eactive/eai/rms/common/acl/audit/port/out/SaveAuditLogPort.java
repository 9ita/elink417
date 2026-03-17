package com.eactive.eai.rms.common.acl.audit.port.out;

import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;

public interface SaveAuditLogPort {

	AuditLog save(AuditLog auditLog);

}
