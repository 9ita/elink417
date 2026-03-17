package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.vo;

public class ChnlMdiaDstcdYearlyVO {

    private String statcY;
    private String chnlMdiaDstcd;
    private long ynTrsmtNoitm, ynErrNoitm;

    public String getChnlMdiaDstcd() {
        return chnlMdiaDstcd;
    }

    public void setChnlMdiaDstcd(String chnlMdiaDstcd) {
        this.chnlMdiaDstcd = chnlMdiaDstcd;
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
