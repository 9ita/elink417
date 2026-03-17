package com.eactive.eai.rms.onl.statistics.stndmsguseyn.vo;

public class StndMsgUseYnCompareMonthlyVO {

    private String stndMsgUseYn;

    private long thisMonthProcColumnName, lastMonthProcColumnName;

    public String getStndMsgUseYn() {
        return stndMsgUseYn;
    }

    public void setStndMsgUseYn(String stndMsgUseYn) {
        this.stndMsgUseYn = stndMsgUseYn;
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
