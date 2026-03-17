package com.eactive.eai.rms.onl.statistics.eaisvcname.vo;

public class EaiSvcNameErrMonthlyVO {
    private String eaiSvcName;
    private String eaiSvcDesc;
    private long thisMonthErrColumnName, lastMonthErrColumnName;
    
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

    public long getLastMonthErrColumnName() {
        return lastMonthErrColumnName;
    }

    public void setLastMonthErrColumnName(long lastMonthErrColumnName) {
        this.lastMonthErrColumnName = lastMonthErrColumnName;
    }

    public long getThisMonthErrColumnName() {
        return thisMonthErrColumnName;
    }

    public void setThisMonthErrColumnName(long thisMonthErrColumnName) {
        this.thisMonthErrColumnName = thisMonthErrColumnName;
    }

}