package com.eactive.eai.common.errorcode;

import com.eactive.eai.common.util.NullControl;

import java.io.Serializable;

public class ErrorCodeVO implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
    private String msgKey;  // 메시지[TSEAIMS01.Msg]
    private String msgTxt;  // 메시지내용[TSEAIMS01.MsgCtnt]
    private String msgEtc;  // 조치사항내용[TSEAIMS01.TreatMatrCtnt]

    public ErrorCodeVO() {
        this("");
    }
 
    public ErrorCodeVO(String msgKey) {
        this(msgKey, "");
    }
    
    public ErrorCodeVO(String msgKey, String msgTxt) {
        this.msgKey = msgKey;
        this.msgTxt = msgTxt;
    }
    
    public void setMsgKey(String msgKey) {
        this.msgKey = msgKey;
    }
    
    public String getMsgKey() {
        return this.msgKey;
    }
    
    public void setMsgTxt(String msgTxt) {
        this.msgTxt = msgTxt;
    }
    
    public String getMsgTxt() {
        return this.msgTxt;
    }
    
    public void setMsgEtc(String msgEtc) {
        this.msgEtc = msgEtc;
    }
    
    public String getMsgEtc() {
        return NullControl.trimSpace(this.msgEtc);
    }        
} 
