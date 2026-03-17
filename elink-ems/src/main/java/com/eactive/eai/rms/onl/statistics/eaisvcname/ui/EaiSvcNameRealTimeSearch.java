package com.eactive.eai.rms.onl.statistics.eaisvcname.ui;

import lombok.Data;

@Data
public class EaiSvcNameRealTimeSearch {
    private String searchStartTime;
    private String searchEndTime;
    private String searchEaiSvcName;
    private String searchTimeType;
}
