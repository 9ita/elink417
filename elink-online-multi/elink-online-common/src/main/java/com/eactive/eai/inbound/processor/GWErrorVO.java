package com.eactive.eai.inbound.processor;

public class GWErrorVO {
    String eaiBizCode;
    String adapter;
    String io;
    String encode;
    String errMsg;
    public GWErrorVO() {
    }
    public GWErrorVO(String eaiBizCode, String adapter, String io, String encode, String errMsg) {
        this.eaiBizCode = eaiBizCode;
        this.adapter = adapter;
        this.io = io;
        this.encode = encode;
        this.errMsg = errMsg;
    }

    public String getEaiBizCode() {
        return eaiBizCode;
    }

    public void setEaiBizCode(String eaiBizCode) {
        this.eaiBizCode = eaiBizCode;
    }


    public String getAdapter() {
        return adapter;
    }

    public void setAdapter(String adapter) {
        this.adapter = adapter;
    }

    public String getIo() {
        return io;
    }

    public void setIo(String io) {
        this.io = io;
    }

    public String getEncode() {
        return encode;
    }

    public void setEncode(String encode) {
        this.encode = encode;
    }

    public String getErrMsg() {
        return errMsg;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }

}
