package com.eactive.eai.rms.common.acl.audit.adapter.out.persistence;

import com.eactive.eai.rms.common.acl.audit.adapter.out.event.AuditLogLmsSendEvent;
import com.eactive.eai.rms.common.acl.audit.domain.AuditLog;
import com.eactive.eai.rms.common.acl.audit.port.in.SelectListAuditLogCommand;
import com.eactive.eai.rms.common.acl.audit.port.out.SaveAuditLogPort;
import com.eactive.eai.rms.common.acl.audit.port.out.SelectDetailAuditLogPort;
import com.eactive.eai.rms.common.acl.audit.port.out.SelectListAuditLogPort;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.context.ApplicationEventPublisher;

@Slf4j
@Component
@RequiredArgsConstructor
class AuditLogPersistenceAdapter implements SelectListAuditLogPort, SelectDetailAuditLogPort, SaveAuditLogPort {

	private final AuditLogRepository auditLogRepository;
	private final AuditLogMapper auditLogMapper;
	private final ApplicationEventPublisher applicationEventPublisher;

	@Override
	public Page<AuditLog> findPage(Pageable pageable, SelectListAuditLogCommand command) {
		return auditLogRepository.findPage(pageable, command).map(auditLogMapper::toDomain);
	}

	@Override
	public AuditLog getById(Long id) {
		return auditLogMapper.toDomain(auditLogRepository.getReferenceById(id));
	}

	@Override
	public AuditLog save(AuditLog auditLog) {

		AuditLogEntity auditLogEntity = auditLogMapper.toEntity(auditLog);

		auditLogRepository.save(auditLogEntity);

		applicationEventPublisher.publishEvent(new AuditLogLmsSendEvent(this
				, auditLogEntity.getId()
				, auditLogEntity.getSystemCode()
				, auditLogEntity.getLogType()
				, auditLogEntity.getLogTypeText()
				, auditLogEntity.getCommand()
				, auditLogEntity.getRemoteAddress()
				, auditLogEntity.getMessage()
				, auditLogEntity.getParameters()
				, auditLogEntity.getUserId()
				, auditLogEntity.getLastModifiedDate()
				, auditLogEntity.getModifiedMonth()));

		return auditLog;
	}

}
