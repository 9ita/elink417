package com.eactive.eai.rms.common.acl.audit.adapter.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;

public interface AuditLogPageRepository {
	Page<AuditLogEntity> findPage(Pageable pageable, SelectListAuditLogCommand command);
}
