package com.eactive.eai.rms.common.acl.audit.adapter.out.process;

import com.eactive.eai.rms.common.acl.audit.adapter.out.event.AuditLogLmsSendEvent;
import com.eactive.eai.rms.common.acl.audit.adapter.out.event.AuditLogLmsSendEventException;
import com.eactive.eai.rms.common.acl.audit.adapter.out.persistence.AuditLogLmsMapper;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;
//import com.eactive.eai.rms.ext.kakaocard.lms.LmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Profile("lms")
@Component
public class AuditLogLmsSendListener {

//    @Autowired LmsUtil lmsUtil;
    @Autowired AuditLogLmsMapper auditLogLmsMapper;

    @EventListener
    public void sendAuditLogLms(AuditLogLmsSendEvent message) {
        try {
//            lmsUtil.sendLms("crd.audit_log", createAuditLog(message), auditLogLmsMapper, entity->{});
        } catch (Exception e) {
            log.error("Keycloak Login 이벤트 처리 실패.", e);
            throw new AuditLogLmsSendEventException("Keycloak Login 이벤트 처리 실패.", e);
        }
    }

    private AuditLogEntity createAuditLog( AuditLogLmsSendEvent message ){
        AuditLogEntity auditLogEntity = new AuditLogEntity();

        auditLogEntity.setModifiedMonth(message.getModifiedMonth());
        auditLogEntity.setId(message.getId());
        auditLogEntity.setSystemCode(message.getSystemCode());
        auditLogEntity.setLogType(message.getLogType());
        auditLogEntity.setLogTypeText(message.getLogTypeText());
        auditLogEntity.setCommand(message.getCommand());
        auditLogEntity.setRemoteAddress(message.getRemoteAddress());
        auditLogEntity.setMessage(message.getMessage());
        auditLogEntity.setParameters(message.getParameters());
        auditLogEntity.setUserId(message.getUserId());
        auditLogEntity.setLastModifiedDate(message.getLastModifiedDate());

        return auditLogEntity;
    }
}
