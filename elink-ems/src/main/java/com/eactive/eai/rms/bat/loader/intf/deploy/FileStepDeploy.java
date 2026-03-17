package com.eactive.eai.rms.bat.loader.intf.deploy;

import com.eactive.eai.rms.common.vo.SchemaIdVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class FileStepDeploy extends SchemaIdVO {

    private String adptrcd;
    private Integer intfidseq;
    private String intfid;
    private String ftpname;
    private String ftpnamedesc;
    private String ftparchivedir;
    private String ftpstorefilepattern;
    private String nextoption;
    private String checkname;
    private String ftpcheckdir;
    private String sectionval;
    private String ftpbackupdir;
    private String layoutkey;
    private String workgrpcd;
    private String delyn;
    private String checkyn;
    private String file_enc;

    private final List<LayoutDeploy> layoutDeployList = new ArrayList<>();
    
}
