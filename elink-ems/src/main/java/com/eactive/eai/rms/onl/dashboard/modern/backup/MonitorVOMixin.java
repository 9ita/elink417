package com.eactive.eai.rms.onl.dashboard.modern.backup;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class MonitorVOMixin {
    @JsonCreator
    public MonitorVOMixin(@JsonProperty("eaiServiceCode") String eaiServiceCode) {}
}