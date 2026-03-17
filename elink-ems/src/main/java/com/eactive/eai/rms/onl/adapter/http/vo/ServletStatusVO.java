package com.eactive.eai.rms.onl.adapter.http.vo;

public class ServletStatusVO {

    private String serverName = null;
    private String servletName = null;
    private int executionTimeAverage = 0;
    private int executionTimeHigh = 0;
    private int executionTimeLow = 0;
    private int executionTimeTotal = 0;
    private int invocationTotalCount = 0;
    private int poolMaxCapacity = 0;
    private int reloadTotalCount = 0;
    private String servletPath = null;

    public ServletStatusVO() {
        super();
    }

    public int getExecutionTimeAverage() {
        return executionTimeAverage;
    }

    public void setExecutionTimeAverage(int executionTimeAverage) {
        this.executionTimeAverage = executionTimeAverage;
    }

    public int getExecutionTimeHigh() {
        return executionTimeHigh;
    }

    public void setExecutionTimeHigh(int executionTimeHigh) {
        this.executionTimeHigh = executionTimeHigh;
    }

    public int getExecutionTimeLow() {
        return executionTimeLow;
    }

    public void setExecutionTimeLow(int executionTimeLow) {
        this.executionTimeLow = executionTimeLow;
    }

    public int getExecutionTimeTotal() {
        return executionTimeTotal;
    }

    public void setExecutionTimeTotal(int executionTimeTotal) {
        this.executionTimeTotal = executionTimeTotal;
    }

    public int getInvocationTotalCount() {
        return invocationTotalCount;
    }

    public void setInvocationTotalCount(int invocationTotalCount) {
        this.invocationTotalCount = invocationTotalCount;
    }

    public int getPoolMaxCapacity() {
        return poolMaxCapacity;
    }

    public void setPoolMaxCapacity(int poolMaxCapacity) {
        this.poolMaxCapacity = poolMaxCapacity;
    }

    public int getReloadTotalCount() {
        return reloadTotalCount;
    }

    public void setReloadTotalCount(int reloadTotalCount) {
        this.reloadTotalCount = reloadTotalCount;
    }

    public String getServletName() {
        return servletName;
    }

    public void setServletName(String servletName) {
        this.servletName = servletName;
    }

    public String getServletPath() {
        return servletPath;
    }

    public void setServletPath(String servletPath) {
        this.servletPath = servletPath;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

}
