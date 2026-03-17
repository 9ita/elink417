package com.eactive.eai.rms.onl.vo;

public class JDBCConnectionPoolStateVO {

    private String serverName = null;
    private String poolName = null;

    private int activeConnectionsCurrentCount = 0;
    private int activeConnectionsAverageCount = 0;
    private int activeConnectionsHighCount = 0;
    private int connectionsTotalCount = 0;

    private String poolState = null;

    public JDBCConnectionPoolStateVO() {
        super();
    }

    public int getActiveConnectionsAverageCount() {
        return activeConnectionsAverageCount;
    }

    public void setActiveConnectionsAverageCount(
            int activeConnectionsAverageCount) {
        this.activeConnectionsAverageCount = activeConnectionsAverageCount;
    }

    public int getActiveConnectionsCurrentCount() {
        return activeConnectionsCurrentCount;
    }

    public void setActiveConnectionsCurrentCount(
            int activeConnectionsCurrentCount) {
        this.activeConnectionsCurrentCount = activeConnectionsCurrentCount;
    }

    public int getActiveConnectionsHighCount() {
        return activeConnectionsHighCount;
    }

    public void setActiveConnectionsHighCount(int activeConnectionsHighCount) {
        this.activeConnectionsHighCount = activeConnectionsHighCount;
    }

    public int getConnectionsTotalCount() {
        return connectionsTotalCount;
    }

    public void setConnectionsTotalCount(int connectionsTotalCount) {
        this.connectionsTotalCount = connectionsTotalCount;
    }

    public String getPoolName() {
        return poolName;
    }

    public void setPoolName(String poolName) {
        this.poolName = poolName;
    }

    public String getPoolState() {
        return poolState;
    }

    public void setPoolState(String poolState) {
        this.poolState = poolState;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

}
