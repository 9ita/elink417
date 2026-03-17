package com.eactive.eai.rms.onl.statistics.eaisvcname.vo;

public class EaiSvcNameErrTopTenVO {

    private String eaiSvcName;
    private String eaiSvcDesc;
    private long errNoitm;

    public String getEaiSvcDesc() {
        return eaiSvcDesc;
    }
    public void setEaiSvcDesc(String eaiSvcDesc) {
        this.eaiSvcDesc = eaiSvcDesc;
    }
    public String getEaiSvcName() {
        return eaiSvcName;
    }
    public void setEaiSvcName(String eaiSvcName) {
        this.eaiSvcName = eaiSvcName;
    }
    public long getErrNoitm() {
        return errNoitm;
    }
    public void setErrNoitm(long errNoitm) {
        this.errNoitm = errNoitm;
    }
}
