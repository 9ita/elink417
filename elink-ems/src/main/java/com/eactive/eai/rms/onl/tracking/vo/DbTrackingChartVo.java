package com.eactive.eai.rms.onl.tracking.vo;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.onl.vo.PersistentVo;

public class DbTrackingChartVo implements PersistentVo  {
	private String eaiSvcName        ; // FEP서비스코드
	private String eaiSvcDesc        ; // FEP서비스명
	private String refMsgIDName      ; // 
	private String refMsgIDName2     ; // 
	private String refMsgIDName3     ; // 
	private String bzwkFldName       ; // 
	private int    msgFldStartSituVal; // 
	private int    msgFldLen         ; //
	private int    fldPrcssNo        ; // 
	private String recvTranName      ; //
	private String svcMotivUseDstcd  ; // ASYN, SYNC 2012.08.21
    private String gstatSysAdptrName ; // 기동 어댑터     2012.08.21
    private String psvSysAdptrName   ; // 수동 어댑터     2012.08.21
	private String reqCnvsName       ; // 
	private String reqSrcCnvsName    ; // 
	private String reqTgtCnvsName    ; // 
	private String resCnvsName       ; // 
	private String resSrcCnvsName    ; // 
	private String resTgtCnvsName    ; // 
	private String errCnvsName       ; // 
	private String errSrcCnvsName    ; // 
	private String errTgtCnvsName    ; // 
	
    public String getSchemaId() {
        return DataSourceContextHolder.getDataSourceType().getSchema();
    }
	
	
	public String getGstatSysAdptrName() {
		return gstatSysAdptrName;
	}
	public void setGstatSysAdptrName(String gstatSysAdptrName) {
		this.gstatSysAdptrName = gstatSysAdptrName;
	}
	public String getPsvSysAdptrName() {
		return psvSysAdptrName;
	}
	public void setPsvSysAdptrName(String psvSysAdptrName) {
		this.psvSysAdptrName = psvSysAdptrName;
	}
	
	public String getEaiSvcName() {
		return eaiSvcName;
	}
	public void setEaiSvcName(String eaiSvcName) {
		this.eaiSvcName = eaiSvcName;
	}
	public String getSvcMotivUseDstcd() {
		return svcMotivUseDstcd;
	}
	public void setSvcMotivUseDstcd(String svcMotivUseDstcd) {
		this.svcMotivUseDstcd = svcMotivUseDstcd;
	}
	public String getEaiSvcDesc() {
		return eaiSvcDesc;
	}
	public void setEaiSvcDesc(String eaiSvcDesc) {
		this.eaiSvcDesc = eaiSvcDesc;
	}
	public String getRefMsgIDName() {
		return refMsgIDName;
	}
	public void setRefMsgIDName(String refMsgIDName) {
		this.refMsgIDName = refMsgIDName;
	}
	public String getRefMsgIDName2() {
		return refMsgIDName2;
	}
	public void setRefMsgIDName2(String refMsgIDName2) {
		this.refMsgIDName2 = refMsgIDName2;
	}
	public String getRefMsgIDName3() {
		return refMsgIDName3;
	}
	public void setRefMsgIDName3(String refMsgIDName3) {
		this.refMsgIDName3 = refMsgIDName3;
	}
	public String getBzwkFldName() {
		return bzwkFldName;
	}
	public void setBzwkFldName(String bzwkFldName) {
		this.bzwkFldName = bzwkFldName;
	}
	public int getMsgFldStartSituVal() {
		return msgFldStartSituVal;
	}
	public void setMsgFldStartSituVal(int msgFldStartSituVal) {
		this.msgFldStartSituVal = msgFldStartSituVal;
	}
	public int getMsgFldLen() {
		return msgFldLen;
	}
	public void setMsgFldLen(int msgFldLen) {
		this.msgFldLen = msgFldLen;
	}
	public int getFldPrcssNo() {
		return fldPrcssNo;
	}
	public void setFldPrcssNo(int fldPrcssNo) {
		this.fldPrcssNo = fldPrcssNo;
	}
	public String getRecvTranName() {
		return recvTranName;
	}
	public void setRecvTranName(String recvTranName) {
		this.recvTranName = recvTranName;
	}
	public String getReqCnvsName() {
		return reqCnvsName;
	}
	public void setReqCnvsName(String reqCnvsName) {
		this.reqCnvsName = reqCnvsName;
	}
	public String getReqSrcCnvsName() {
		return reqSrcCnvsName;
	}
	public void setReqSrcCnvsName(String reqSrcCnvsName) {
		this.reqSrcCnvsName = reqSrcCnvsName;
	}
	public String getReqTgtCnvsName() {
		return reqTgtCnvsName;
	}
	public void setReqTgtCnvsName(String reqTgtCnvsName) {
		this.reqTgtCnvsName = reqTgtCnvsName;
	}
	public String getResCnvsName() {
		return resCnvsName;
	}
	public void setResCnvsName(String resCnvsName) {
		this.resCnvsName = resCnvsName;
	}
	public String getResSrcCnvsName() {
		return resSrcCnvsName;
	}
	public void setResSrcCnvsName(String resSrcCnvsName) {
		this.resSrcCnvsName = resSrcCnvsName;
	}
	public String getResTgtCnvsName() {
		return resTgtCnvsName;
	}
	public void setResTgtCnvsName(String resTgtCnvsName) {
		this.resTgtCnvsName = resTgtCnvsName;
	}
	public String getErrCnvsName() {
		return errCnvsName;
	}
	public void setErrCnvsName(String errCnvsName) {
		this.errCnvsName = errCnvsName;
	}
	public String getErrSrcCnvsName() {
		return errSrcCnvsName;
	}
	public void setErrSrcCnvsName(String errSrcCnvsName) {
		this.errSrcCnvsName = errSrcCnvsName;
	}
	public String getErrTgtCnvsName() {
		return errTgtCnvsName;
	}
	public void setErrTgtCnvsName(String errTgtCnvsName) {
		this.errTgtCnvsName = errTgtCnvsName;
	}

}
