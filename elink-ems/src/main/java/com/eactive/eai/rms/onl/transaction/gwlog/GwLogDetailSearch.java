package com.eactive.eai.rms.onl.transaction.gwlog;

import lombok.Data;

@Data
public class GwLogDetailSearch {
    private String weekday;
    private String appCode;
    private String msgYms;
    private String uuid;
    private String logSeq;
}