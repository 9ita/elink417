package com.eactive.eai.rms.ext.kakaocard.watchtower;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;
import java.util.Objects;

public class AdapterGroupKey implements Serializable {

    private String adapterGroupName;
    private String adapterGroupDesc;

    public AdapterGroupKey(String adapterGroupName, String adapterGroupDesc) {
        this.adapterGroupName = adapterGroupName;
        this.adapterGroupDesc = adapterGroupDesc;
    }

    public String getAdapterGroupName() {
        return adapterGroupName;
    }

    public String getAdapterGroupDesc() {
        return adapterGroupDesc;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AdapterGroupKey that = (AdapterGroupKey) o;
        return Objects.equals(adapterGroupName, that.adapterGroupName) && Objects.equals(adapterGroupDesc, that.adapterGroupDesc);
    }

    @Override
    public int hashCode() {
        return Objects.hash(adapterGroupName, adapterGroupDesc);
    }

    @Override
    public String toString() {
        return "AdapterGroupKey{" +
                "adapterGroupName='" + adapterGroupName + '\'' +
                ", adapterGroupDesc='" + adapterGroupDesc + '\'' +
                '}';
    }

}
