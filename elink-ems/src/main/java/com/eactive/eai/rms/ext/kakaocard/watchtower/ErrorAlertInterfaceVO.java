package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.jackson.Jacksonized;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
@Jacksonized
@Getter
@Setter
public class ErrorAlertInterfaceVO implements Serializable {

    private UUID key;
    private String hostName;
    private String ip;
    private String instanceName;
    private String interfaceId;
    private String interfaceDesc;
    private String threadId;
    private String logUUID;
    private List<SubErrorLog> errorVo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interfaceStartTime;

}
