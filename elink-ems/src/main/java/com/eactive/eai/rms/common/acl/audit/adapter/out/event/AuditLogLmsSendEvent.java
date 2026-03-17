package com.eactive.eai.rms.common.acl.audit.adapter.out.event;

import com.eactive.eai.rms.data.entity.man.audit.AuditLogEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Getter
public class AuditLogLmsSendEvent extends ApplicationEvent{

    private final Long id;
    private final String systemCode;
    private final String logType;
    private final String logTypeText;
    private final String command;
    private final String remoteAddress;
    private final String message;
    private final String parameters;
    private final String userId;
    private final LocalDateTime lastModifiedDate;
    private final Long modifiedMonth;

    public AuditLogLmsSendEvent(Object source, Long id, String systemCode, String logType, String logTypeText, String command, String remoteAddress, String message, String parameters, String userId, LocalDateTime lastModifiedDate, Long modifiedMonth) {
        super(source);

        this.id = id;
        this.systemCode = systemCode;
        this.logType = logType;
        this.logTypeText = logTypeText;
        this.command = command;
        this.remoteAddress = remoteAddress;
        this.message = message;
        this.parameters = parameters;
        this.userId = userId;
        this.lastModifiedDate = lastModifiedDate;
        this.modifiedMonth = modifiedMonth;
    }
}
