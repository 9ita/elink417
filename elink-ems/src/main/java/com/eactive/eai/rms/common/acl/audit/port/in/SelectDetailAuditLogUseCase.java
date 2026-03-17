package com.eactive.eai.rms.common.acl.audit.port.in;

import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;

public interface SelectDetailAuditLogUseCase {

	public AuditLog selectDetail(Long id);

}
