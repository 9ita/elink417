package com.eactive.eai.common.duplication;

import lombok.Data;

@Data
public class DuplicationGuidLogVo {
    private String channelCode;
    private String guid;
    private String recvDatetime;
    private String instanceName;
    private String eaisvcname;
}