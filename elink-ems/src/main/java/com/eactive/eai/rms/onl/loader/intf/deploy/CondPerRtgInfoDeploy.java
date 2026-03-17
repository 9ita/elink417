package com.eactive.eai.rms.onl.loader.intf.deploy;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CondPerRtgInfoDeploy {

    @JsonProperty("InterfaceServcieCode")
    private String eaisvcname;

    @JsonProperty("Sequence")
    private Integer svcprcssno;

    /*규칙번호*/
    @JsonProperty("RuleSequence")
    private Integer ruleserno;
    
    /*비교값*/
    @JsonProperty("Compare")
    private String cmprctnt;

    /*결과처리번호*/
    @JsonProperty("ResultSequence")
    private Integer rsultprcssno;

    /*규칙필드그룹명*/
    @JsonProperty("RuleFieldGroup")
    private String rulefldgroupname;
    
    /*규칙필드명*/
    @JsonProperty("RuleField")
    private String rulefldname;

}
