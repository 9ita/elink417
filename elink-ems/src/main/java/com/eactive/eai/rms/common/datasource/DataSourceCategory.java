package com.eactive.eai.rms.common.datasource;

public enum DataSourceCategory {
    ONL("ONL"), GW("GW"), BAT("BAT"), BAP("BAP"), MON("MON"), META("META"), UNKNOWN("UNKNOWN");
    private final String name;

    DataSourceCategory(String name) {
        this.name = name;
    }
    public String getName(){
        return this.name;
    }

}
