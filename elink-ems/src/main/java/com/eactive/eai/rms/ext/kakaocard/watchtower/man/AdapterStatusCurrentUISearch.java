package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdapterStatusCurrentUISearch {

    private String serviceType;
    private String searchAdapterGroupName;
    private String searchAdapterGroupDesc;
    private String searchInstanceName;
    private Boolean searchStatus;

}
