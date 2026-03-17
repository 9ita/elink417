package com.eactive.eai.rms.onl.statistics.intfacptrncd.vo;

public class IntfacPtrnCdYearlyVO {

    private String statcY;
    private String intfacPtrnCd;
    private long ynTrsmtNoitm, ynErrNoitm;

    public String getIntfacPtrnCd() {
        return intfacPtrnCd;
    }

    public void setIntfacPtrnCd(String intfacPtrnCd) {
        this.intfacPtrnCd = intfacPtrnCd;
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
