package com.eactive.eai.rms.bat.loader.intf.deploy;

import com.eactive.eai.rms.common.vo.SchemaIdVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class LayoutDeploy extends SchemaIdVO {

    private String adptrcd;
    private Integer intfidseq;
    private Integer layoutseq;
    private String intfid;
    private Integer orderseq;
    private String colsize;
    private Integer coldepth;
    private String coldesc;
    private String coltype;
    private String coldesceng;
    private String colkind;

}
