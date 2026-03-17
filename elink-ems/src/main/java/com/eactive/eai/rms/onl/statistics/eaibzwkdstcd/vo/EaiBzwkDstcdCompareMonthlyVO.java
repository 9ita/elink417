package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.vo;

public class EaiBzwkDstcdCompareMonthlyVO {


    private String eaiBzwkDstcd;

    private long thisMonthProcColumnName, lastMonthProcColumnName;


    public String getEaiBzwkDstcd() {
        return eaiBzwkDstcd;
    }

    public void setEaiBzwkDstcd(String eaiBzwkDstcd) {
        this.eaiBzwkDstcd = eaiBzwkDstcd;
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
