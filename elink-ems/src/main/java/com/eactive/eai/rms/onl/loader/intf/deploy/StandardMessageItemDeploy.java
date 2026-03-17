package com.eactive.eai.rms.onl.loader.intf.deploy;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class StandardMessageItemDeploy {

    @JsonProperty("BisinessServiceKey")
    private String bzwksvckeyname;

    @JsonProperty("ColumnName")
    private String columnname;

    @JsonProperty("ColumnValue")
    private String columnvalue;

}
