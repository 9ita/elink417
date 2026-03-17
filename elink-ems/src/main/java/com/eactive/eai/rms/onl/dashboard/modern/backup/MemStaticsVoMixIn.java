package com.eactive.eai.rms.onl.dashboard.modern.backup;

import com.fasterxml.jackson.annotation.JsonIgnore;

public abstract class MemStaticsVoMixIn {
    @JsonIgnore
    public abstract int getProcTotal();

    @JsonIgnore
    public abstract int getErrorTotal();

    @JsonIgnore
    public abstract int getSysErrorTotal();

    @JsonIgnore
    public abstract int getTimeoutTotal();
}
