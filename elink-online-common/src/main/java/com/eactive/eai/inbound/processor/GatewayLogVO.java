package com.eactive.eai.inbound.processor;

public class GatewayLogVO {
    String uuid;
    String logSeq;
    String bizCode;
    String adapterGroupName;
    String io;

    String encode;
    String errMsg;
    String msgKey;
    String traceKey;

    public GatewayLogVO() {

    }
    public GatewayLogVO(String bizCode, String uuid, String logSeq, String adapterGroupName, String io, String encode, String errMsg, String msgKey, String traceKey  ) {
        this.bizCode = bizCode;
        this.uuid = uuid;
        this.logSeq = logSeq;
        this.adapterGroupName = adapterGroupName;
        this.io = io;
        this.encode = encode;
        this.errMsg = errMsg;
        this.msgKey = msgKey;
        this.traceKey = traceKey;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getAdapterGroupName() {
        return adapterGroupName;
    }

    public void setAdapterGroupName(String adapterGroupName) {
        this.adapterGroupName = adapterGroupName;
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

    public String getMsgKey() {
        return msgKey;
    }

    public void setMsgKey(String msgKey) {
        this.msgKey = msgKey;
    }

    public String getTraceKey() {
        return traceKey;
    }

    public void setTraceKey(String traceKey) {
        this.traceKey = traceKey;
    }

    public String getLogSeq() {
        return logSeq;
    }

    public void setLogSeq(String logSeq) {
        this.logSeq = logSeq;
    }

    public GatewayLogVO setDirectionMsg(String io, String errMsg){
        this.io = io;
        this.errMsg = errMsg;
        return this;
    }


}
