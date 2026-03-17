package com.eactive.eai.rms.onl.loader.intf.deploy;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EAIReferenceMessageDeploy {

    @JsonProperty("InterfaceServcieCode")
    private String eaisvcname;

    @JsonProperty("Sequence")
    private Integer svcprcssno;

    /*참조메세지번호명*/
    @JsonProperty("ReferenceMessageSequence")
    private Integer refmsgidno;
    
    /*참조메시지ID명*/
    @JsonProperty("ReferenceMessageName")
    private String refmsgidname;

}
