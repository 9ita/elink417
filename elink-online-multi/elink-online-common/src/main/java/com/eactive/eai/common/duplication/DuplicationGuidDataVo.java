package com.eactive.eai.common.duplication;

import lombok.Data;

@Data
public class DuplicationGuidDataVo {
    private String recvDatetime;
    private String uuid;
    private String channelCode;
    private String guid;
    private String instanceName;
    private String eaisvcname;
    private String encode;
    private String bizData;
}