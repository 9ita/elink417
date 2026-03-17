package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.jackson.Jacksonized;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Jacksonized
@Getter
@Setter
public class RunningInterfaceVO implements Serializable {

    private final UUID key;
    private final String hostName;
    private final String ip;
    private final String instanceName;
    private final String threadId;
    private final String interfaceId;
    private final String interfaceDesc;
    private final String logUUID;
    private boolean sendCheckFlag;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime interfaceStartTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime jobCheckStartTime;

}
