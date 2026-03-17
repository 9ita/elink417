package com.eactive.eai.rms.bat.loader.intf.deploy;

import com.eactive.eai.rms.common.vo.SchemaIdVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ScheduleDeploy extends SchemaIdVO {

    private String bjobmsgscheid;
    private String batchtype;
    private String schekind;
    private String sndrcvstarthms;
    private String sndrcvendhms;
    private String msgsndrid;
    private String schefrstregihms;
    private String rqstrecvfilestorgdirname;
    private String thismsguseyn;
    private String thismsgschedesc;
    private String thismsgregsntid;
    private String thismsgregihms;
    private String thismsgamndrid;
    private String thismsgamndhms;
    private String cyclekind;
    private String cyclecode;
    private String monweekcode1;
    private String monweekcode2;
    private String daycycletime;
    private String acttime1;
    private String acttime2;
    private String acttime3;
    private String acttime4;
    private String acttime5;
    private String acttime6;
    private String actday;
    private String actday2;
    private String actday3;
    private String actday4;
    private String cronexp;
    
}
