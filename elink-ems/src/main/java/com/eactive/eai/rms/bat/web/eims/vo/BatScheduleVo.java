package com.eactive.eai.rms.bat.web.eims.vo;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.onl.vo.PersistentVo;


/**
 * TSEAIES07
 * @author jjh
 *
 */
public class BatScheduleVo implements PersistentVo{

	private String bjobmsgscheid             ;
	private String intfid                    ;
	private String batchtype                 ;
	private String schekind                  ;
	private String sndrcvstarthms            ;
	private String sndrcvendhms              ;
	private String msgsndrid                 ;
	private String schefrstregihms           ;
	private String rqstrecvfilestorgdirname  ;
	private String thismsguseyn = "1"             ; //스케쥴 사용유무
	private String thismsgschedesc           ;
	private String thismsgregsntid           ;
	private String thismsgregihms            ;
	private String thismsgamndrid            ;
	private String thismsgamndhms            ;
	private String cyclekind                 ;
	private String cyclecode                 ;
	private String monweekcode1              ;
	private String monweekcode2              ;
	private String daycycletime              ;
	private String acttime1                  ;
	private String acttime2                  ;
	private String acttime3                  ;
	private String acttime4                  ;
	private String acttime5                  ;
	private String acttime6                  ;
	private String actday                    ;
	private String actday2                   ;
	private String actday3                   ;
	private String actday4                   ;
	
	
	
	
	public String getBjobmsgscheid() {
		return bjobmsgscheid;
	}

	public void setBjobmsgscheid(String bjobmsgscheid) {
		this.bjobmsgscheid = bjobmsgscheid;
	}

	public String getIntfid() {
		return intfid;
	}

	public void setIntfid(String intfid) {
		this.intfid = intfid;
	}

	public String getBatchtype() {
		return batchtype;
	}

	public void setBatchtype(String batchtype) {
		this.batchtype = batchtype;
	}

	public String getSchekind() {
		return schekind;
	}

	public void setSchekind(String schekind) {
		this.schekind = schekind;
	}

	public String getSndrcvstarthms() {
		return sndrcvstarthms;
	}

	public void setSndrcvstarthms(String sndrcvstarthms) {
		this.sndrcvstarthms = sndrcvstarthms;
	}

	public String getSndrcvendhms() {
		return sndrcvendhms;
	}

	public void setSndrcvendhms(String sndrcvendhms) {
		this.sndrcvendhms = sndrcvendhms;
	}

	public String getMsgsndrid() {
		return msgsndrid;
	}

	public void setMsgsndrid(String msgsndrid) {
		this.msgsndrid = msgsndrid;
	}

	public String getSchefrstregihms() {
		return schefrstregihms;
	}

	public void setSchefrstregihms(String schefrstregihms) {
		this.schefrstregihms = schefrstregihms;
	}

	public String getRqstrecvfilestorgdirname() {
		return rqstrecvfilestorgdirname;
	}

	public void setRqstrecvfilestorgdirname(String rqstrecvfilestorgdirname) {
		this.rqstrecvfilestorgdirname = rqstrecvfilestorgdirname;
	}

	public String getThismsguseyn() {
		return thismsguseyn;
	}

	public void setThismsguseyn(String thismsguseyn) {
		this.thismsguseyn = thismsguseyn;
	}

	public String getThismsgschedesc() {
		return thismsgschedesc;
	}

	public void setThismsgschedesc(String thismsgschedesc) {
		this.thismsgschedesc = thismsgschedesc;
	}

	public String getThismsgregsntid() {
		return thismsgregsntid;
	}

	public void setThismsgregsntid(String thismsgregsntid) {
		this.thismsgregsntid = thismsgregsntid;
	}

	public String getThismsgregihms() {
		return thismsgregihms;
	}

	public void setThismsgregihms(String thismsgregihms) {
		this.thismsgregihms = thismsgregihms;
	}

	public String getThismsgamndrid() {
		return thismsgamndrid;
	}

	public void setThismsgamndrid(String thismsgamndrid) {
		this.thismsgamndrid = thismsgamndrid;
	}

	public String getThismsgamndhms() {
		return thismsgamndhms;
	}

	public void setThismsgamndhms(String thismsgamndhms) {
		this.thismsgamndhms = thismsgamndhms;
	}

	public String getCyclekind() {
		return cyclekind;
	}

	public void setCyclekind(String cyclekind) {
		this.cyclekind = cyclekind;
	}

	public String getCyclecode() {
		return cyclecode;
	}

	public void setCyclecode(String cyclecode) {
		this.cyclecode = cyclecode;
	}

	public String getMonweekcode1() {
		return monweekcode1;
	}

	public void setMonweekcode1(String monweekcode1) {
		this.monweekcode1 = monweekcode1;
	}

	public String getMonweekcode2() {
		return monweekcode2;
	}

	public void setMonweekcode2(String monweekcode2) {
		this.monweekcode2 = monweekcode2;
	}

	public String getDaycycletime() {
		return daycycletime;
	}

	public void setDaycycletime(String daycycletime) {
		this.daycycletime = daycycletime;
	}

	public String getActtime1() {
		return acttime1;
	}

	public void setActtime1(String acttime1) {
		this.acttime1 = acttime1;
	}

	public String getActtime2() {
		return acttime2;
	}

	public void setActtime2(String acttime2) {
		this.acttime2 = acttime2;
	}

	public String getActtime3() {
		return acttime3;
	}

	public void setActtime3(String acttime3) {
		this.acttime3 = acttime3;
	}

	public String getActtime4() {
		return acttime4;
	}

	public void setActtime4(String acttime4) {
		this.acttime4 = acttime4;
	}

	public String getActtime5() {
		return acttime5;
	}

	public void setActtime5(String acttime5) {
		this.acttime5 = acttime5;
	}

	public String getActtime6() {
		return acttime6;
	}

	public void setActtime6(String acttime6) {
		this.acttime6 = acttime6;
	}

	public String getActday() {
		return actday;
	}

	public void setActday(String actday) {
		this.actday = actday;
	}

	public String getActday2() {
		return actday2;
	}

	public void setActday2(String actday2) {
		this.actday2 = actday2;
	}

	public String getActday3() {
		return actday3;
	}

	public void setActday3(String actday3) {
		this.actday3 = actday3;
	}

	public String getActday4() {
		return actday4;
	}

	public void setActday4(String actday4) {
		this.actday4 = actday4;
	}

	@Override
	public String getSchemaId() {
		return DataSourceContextHolder.getDataSourceType().getSchema();
	}

}
