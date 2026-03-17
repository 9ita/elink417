package com.eactive.eai.rms.onl.statistics.eaisvcname.vo;

public class EaiSvcNameYearlyVO {

    private String statcY;
    private String eaiSvcName;
    private String eaiSvcDesc;
    private long ynTrsmtNoitm, ynErrNoitm;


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

    public String getStatcY() {
        return statcY;
    }

    public void setStatcY(String statcY) {
        this.statcY = statcY;
    }

     public long getYnErrNoitm() {
        return ynErrNoitm;
    }

    public void setYnErrNoitm(long ynErrNoitm) {
        this.ynErrNoitm = ynErrNoitm;
    }

    public long getYnTrsmtNoitm() {
        return ynTrsmtNoitm;
    }

    public void setYnTrsmtNoitm(long ynTrsmtNoitm) {
        this.ynTrsmtNoitm = ynTrsmtNoitm;
    }

}
