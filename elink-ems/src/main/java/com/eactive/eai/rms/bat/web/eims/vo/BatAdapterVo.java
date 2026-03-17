package com.eactive.eai.rms.bat.web.eims.vo;

import java.util.HashMap;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.onl.vo.PersistentVo;


/**
 * TSEAIES02
 * @author jjh
 *
 */
public class BatAdapterVo implements PersistentVo{

	private String adptrcd;
	private String workgrpcd;
	private String adptrbzwkname;
	private String adptrdesc;
	private String sndrcvkind;
	private String adptrkind;
	private String jndidatasource;
	private String enc1;
	private String delyn = "1";
	
		
	
	public String getAdptrcd() {
		return adptrcd;
	}
	public void setAdptrcd(String adptrcd) {
		this.adptrcd = adptrcd;
	}
	public String getWorkgrpcd() {
		return workgrpcd;
	}
	public void setWorkgrpcd(String workgrpcd) {
		this.workgrpcd = workgrpcd;
	}
	public String getAdptrbzwkname() {
		return adptrbzwkname;
	}
	public void setAdptrbzwkname(String adptrbzwkname) {
		this.adptrbzwkname = adptrbzwkname;
	}
	public String getAdptrdesc() {
		return adptrdesc;
	}
	public void setAdptrdesc(String adptrdesc) {
		this.adptrdesc = adptrdesc;
	}
	public String getSndrcvkind() {
		return sndrcvkind;
	}
	public void setSndrcvkind(String sndrcvkind) {
		this.sndrcvkind = sndrcvkind;
	}
	public String getAdptrkind() {
		return adptrkind;
	}
	public void setAdptrkind(String adptrkind) {
		this.adptrkind = adptrkind;
	}
	public String getJndidatasource() {
		return jndidatasource;
	}
	public void setJndidatasource(String jndidatasource) {
		this.jndidatasource = jndidatasource;
	}
	public String getEnc1() {
		return enc1;
	}
	public void setEnc1(String enc1) {
		this.enc1 = enc1;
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
	
	public void setAllAdp(HashMap<String,String> adpMap) {
		
	}
}
