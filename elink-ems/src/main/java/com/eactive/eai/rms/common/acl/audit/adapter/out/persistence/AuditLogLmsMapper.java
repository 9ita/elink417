package com.eactive.eai.rms.common.acl.audit.adapter.out.persistence;

import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuditLogLmsMapper implements GenericMapper<Map<String, Object>, AuditLogEntity> {

    @Override
    public Map<String, Object> toVo(AuditLogEntity auditLogEntity) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", auditLogEntity.getId());
        result.put("command", auditLogEntity.getCommand());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        result.put("last_modified_date", auditLogEntity.getLastModifiedDate().format(formatter));
        result.put("log_type", auditLogEntity.getLogType());
        result.put("log_type_text", auditLogEntity.getLogTypeText());
        result.put("parameters", auditLogEntity.getParameters());
        result.put("remote_address", auditLogEntity.getRemoteAddress());
        result.put("system_code", auditLogEntity.getSystemCode());
        result.put("user_id", auditLogEntity.getUserId());
        return result;
    }

    @Override
    public AuditLogEntity toEntity(Map<String, Object> stringObjectMap) {
        throw new UnsupportedOperationException("toEntity is not valid");
    }
}
