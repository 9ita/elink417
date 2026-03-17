package com.eactive.eai.rms.ext.kakaocard.watchtower;

import lombok.Data;

@Data
public class WatchTowerCommonParams {

    private String url;
    private String hostname;
    private String ip;
    private String instanceId;
    private String warnChannelName;
    private String critChannelName;

}

