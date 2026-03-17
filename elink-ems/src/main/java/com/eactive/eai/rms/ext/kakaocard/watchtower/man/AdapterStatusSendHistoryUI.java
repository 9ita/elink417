package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdapterStatusSendHistoryUI {

    private final String datasourcename;
    private final String channel;
    private final String level;
    private final String type;
    private final String adaptergroup;
    private final String instance;
    private final String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime sendtime;

}
