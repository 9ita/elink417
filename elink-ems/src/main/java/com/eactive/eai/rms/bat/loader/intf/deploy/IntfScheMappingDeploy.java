package com.eactive.eai.rms.bat.loader.intf.deploy;

import com.eactive.eai.rms.common.vo.SchemaIdVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class IntfScheMappingDeploy extends SchemaIdVO {

    private String bjobmsgscheid;
    private String intfid;
    private String regid;
    private String regdate;
    private String modid;
    private String moddate;
    private String delyn;

    private ScheduleDeploy scheduleDeploy;
    
}
