package com.eactive.eai.rms.onl.transaction.gwlog;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GwLogSearch {
    private String searchStartTime;
    private String searchEndTime;
    private String searchUuid;
    private String searchLogSeq;
    private String searchSendrecv;
    private String searchAdapterName;
    private String searchAppcode;
    private String searchTraceKey;
    private String searchErrorYn;
}