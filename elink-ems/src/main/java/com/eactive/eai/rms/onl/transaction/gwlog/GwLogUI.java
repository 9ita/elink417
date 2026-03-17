package com.eactive.eai.rms.onl.transaction.gwlog;

import com.eactive.eai.data.entity.onl.logger.GatewayLogId;
import com.eactive.eai.rms.onl.transaction.tracking.BizGridItem;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class GwLogUI {
    @JsonProperty("INSTANCENAME")
    private String instanceName;

    @JsonProperty("ADAPTERNAME")
    private String adapterName;

    @JsonProperty("ENCODE")
    private String encode;

    @JsonProperty("DATACONTEXT")
    private String dataContext;

    @JsonProperty("WEEKDAY")
    private Integer weekday;

    @JsonProperty("MSGYMS")
    private String msgYms;

    @JsonProperty("APPCODE")
    private String appCode;

    @JsonProperty("UUID")
    private String uuid;

    @JsonProperty("LOGSEQ")
    private String logSeq;

    @JsonProperty("SENDRECV")
    private String sendRecv;

    @JsonProperty("MSGKEY")
    private String msgKey;

    @JsonProperty("TRACEKEY")
    private String traceKey;

    @JsonProperty("ERRMSG")
    private String errMsg;

    private List<BizGridItem> bizGridRows;

    private String bizDataYn;

    @JsonProperty("WEEKDAY_TMP")
    private Integer getWeekdayTmp() {
        return weekday;
    }
    @JsonProperty("APPCODE_TMP")
    private String getAppCodTmp() {
        return appCode;
    }

    @JsonProperty("MSGYMS_TMP")
    private String getMsgymsTmp() {
        return msgYms;
    }

    @JsonProperty("UUID_TMP")
    private String getUuidTmp() {
        return uuid;
    }

}
