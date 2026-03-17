package com.eactive.eai.rms.bat.web.eims.vo;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.onl.vo.PersistentVo;


/**
 * TSEAIES09
 * @author jjh
 *
 */
public class BatScheduleSubVo implements PersistentVo{

	private String bjobmsgscheid;
	private String intfid       ;
	private String regid        ;
	private String regdate      ;
	private String modid        ;
	private String moddate      ;
	private String delyn        ;
	
	
	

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

	public String getRegid() {
		return regid;
	}

	public void setRegid(String regid) {
		this.regid = regid;
	}

	public String getRegdate() {
		return regdate;
	}

	public void setRegdate(String regdate) {
		this.regdate = regdate;
	}

	public String getModid() {
		return modid;
	}

	public void setModid(String modid) {
		this.modid = modid;
	}

	public String getModdate() {
		return moddate;
	}

	public void setModdate(String moddate) {
		this.moddate = moddate;
	}

	public String getDelyn() {
		return delyn;
	}

	public void setDelyn(String delyn) {
		this.delyn = delyn;
	}


	@Override
	public String getSchemaId() {
		return DataSourceContextHolder.getDataSourceType().getSchema();
	}

}
