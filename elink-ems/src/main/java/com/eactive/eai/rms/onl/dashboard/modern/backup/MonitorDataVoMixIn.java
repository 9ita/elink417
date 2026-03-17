package com.eactive.eai.rms.onl.dashboard.modern.backup;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.CLASS,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "category",
        visible = true
)
public abstract class MonitorDataVoMixIn {

}