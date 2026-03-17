package com.eactive.eai.rms.onl.transaction.apim.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class BizCodeVo {
    @JsonProperty("BIZCODE")
    String bizCode;
    @JsonProperty("BIZNAME")
    String bizName;
    @JsonProperty("BIZDESC")
    String bizDesc;
}
