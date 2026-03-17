package com.eactive.eai.rms.ext.kakaocard.watchtower;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Getter
public class KakaoAlertMessageSendEvent extends ApplicationEvent {

    private final String datasourcename;
    private final String channel;
    private final String level;
    private final String type;
    private final String adaptergroup;
    private final String instance;
    private final String status;
    private final LocalDateTime sendtime;

    public KakaoAlertMessageSendEvent(Object source, String datasourcename, String channel, String level, String type, String adaptergroup, String instance, String status, LocalDateTime sendtime) {
        super(source);
        this.datasourcename = datasourcename;
        this.channel = channel;
        this.level = level;
        this.type = type;
        this.adaptergroup = adaptergroup;
        this.instance = instance;
        this.status = status;
        this.sendtime = sendtime;
    }

}
