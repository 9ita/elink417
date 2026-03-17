package com.eactive.eai.rms.bat.web.eims.xml;

import java.util.HashMap;

import com.eactive.eai.rms.bat.web.eims.EIMSBatConstants;

public class File2flieRcvXml {

	private String tgtAppCd		;//업무코드
	private String tgtBzSystemCd	;//시스템코드
	private String tgtFilePath		;//파일경로
	private String tgtAuthor		;
	
	
	public String getTgtAppCd() {
		return tgtAppCd;
	}
	public void setTgtAppCd(String tgtAppCd) {
		this.tgtAppCd = tgtAppCd;
	}
	public String getTgtAuthor() {
		return tgtAuthor;
	}
	public void setTgtAuthor(String tgtAuthor) {
		this.tgtAuthor = tgtAuthor;
	}
	public String getTgtBzSystemCd() {
		return tgtBzSystemCd;
	}
	public void setTgtBzSystemCd(String tgtBzSystemCd) {
		this.tgtBzSystemCd = tgtBzSystemCd;
	}
	public String getTgtFilePath() {
		return tgtFilePath;
	}
	public void setTgtFilePath(String tgtFilePath) {
		this.tgtFilePath = tgtFilePath;
	}
	
	/**
	 * 
	 * @param f2FRcvMap
	 */
	public void setAllF2FRcvXml(HashMap<String,String> f2FRcvMap) {
		
		this.setTgtBzSystemCd(f2FRcvMap.get(EIMSBatConstants.TGTBZSYSTEMCD ));
		this.setTgtAppCd(f2FRcvMap.get(EIMSBatConstants.TGTAPPCD ));
		this.setTgtAuthor(f2FRcvMap.get(EIMSBatConstants.TGTAUTHOR ));
		this.setTgtFilePath(f2FRcvMap.get(EIMSBatConstants.TGTFILEPATH ));
//		this.setTgtFilePath((f2FRcvMap.get(EIMSBatParserKey.TGTFILEPATH )).toString().replace("\\", ""));
				
	}
	
}
