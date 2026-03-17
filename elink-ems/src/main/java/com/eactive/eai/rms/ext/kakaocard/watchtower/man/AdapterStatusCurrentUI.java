package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdapterStatusCurrentUI {

    private String datasourceName;
    private String adapterGroupName;
    private String adapterGroupDesc;
    private String instanceName;
    private Boolean status;

}
