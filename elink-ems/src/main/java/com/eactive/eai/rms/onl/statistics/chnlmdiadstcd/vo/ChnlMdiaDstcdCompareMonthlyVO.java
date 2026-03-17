package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.vo;

public class ChnlMdiaDstcdCompareMonthlyVO {

    private String chnlMdiaDstcd;

    private long thisMonthProcColumnName, lastMonthProcColumnName;

    public String getChnlMdiaDstcd() {
        return chnlMdiaDstcd;
    }

    public void setChnlMdiaDstcd(String chnlMdiaDstcd) {
        this.chnlMdiaDstcd = chnlMdiaDstcd;
    }

    public long getLastMonthProcColumnName() {
        return lastMonthProcColumnName;
    }

    public void setLastMonthProcColumnName(long lastMonthProcColumnName) {
        this.lastMonthProcColumnName = lastMonthProcColumnName;
    }

    public long getThisMonthProcColumnName() {
        return thisMonthProcColumnName;
    }

    public void setThisMonthProcColumnName(long thisMonthProcColumnName) {
        this.thisMonthProcColumnName = thisMonthProcColumnName;
    }
}
