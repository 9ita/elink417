package com.eactive.eai.rms.onl.loader.intf.deploy;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SubMessageItemDeploy {

    @JsonProperty("BZWKSVCKEYNAME")
    private String bzwksvckeyname;

    @JsonProperty("COLUMNNAME")
    private String columnname;

    @JsonProperty("COLUMNVALUE")
    private String columnvalue;

}
