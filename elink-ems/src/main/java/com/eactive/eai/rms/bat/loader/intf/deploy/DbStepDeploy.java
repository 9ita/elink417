package com.eactive.eai.rms.bat.loader.intf.deploy;

import com.eactive.eai.rms.common.vo.SchemaIdVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class DbStepDeploy extends SchemaIdVO {

    private String adptrcd;
    private Integer intfidseq;
    private String sqlname;
    private String intfid;
    private String sqlnamedesc;
    private String dbsql;
    private String dbeventwhere;
    private Integer txcommitunitcnt;
    private Integer selectunitcnt;
    private String delyn;
    private String layoutkey;
    private Integer divfieldorder;
    private String workgrpcd;

    private final List<LayoutDeploy> layoutDeployList = new ArrayList<>();

}
