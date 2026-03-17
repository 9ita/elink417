package com.eactive.eai.rms.common.acl.audit.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eactive.eai.rms.data.EMSDataSource;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;

@EMSDataSource
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long>, AuditLogPageRepository {

}
