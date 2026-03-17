package com.eactive.eai.rms.common.acl.audit.adapter.out.persistence;

import org.mapstruct.Mapper;

import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;
import com.eactive.eai.rms.data.mapper.EMSMapperConfig;

@Mapper(config = EMSMapperConfig.class)
interface AuditLogMapper {

	AuditLog toDomain(AuditLogEntity auditLogEntity);

	AuditLogEntity toEntity(AuditLog auditLog);

}
