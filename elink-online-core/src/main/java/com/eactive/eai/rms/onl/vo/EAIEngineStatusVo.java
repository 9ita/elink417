package com.eactive.eai.rms.onl.vo;

import java.util.List;

/**
 * The Class EAIEngineStatusVo.
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @author  : $Author: 박기섭 $
 * @version : $Revision: 1.6 $
 */
public class EAIEngineStatusVo extends MonitorDataVo {

    private static final long serialVersionUID = -5013332658305212088L;

    public static final int JMS_STATUS_NOMAL = 2;
    public static final int JMS_STATUS_WARN = 1;
    public static final int JMS_STATUS_FATAL = 0;
    public static final String JMS_STATUS_NOMAL_STR = "정상";
    public static final String JMS_STATUS_WARN_STR = "경고";
    public static final String JMS_STATUS_FATAL_STR = "장애";

    String service = "";

    // Server State Field
    private String serverName = null;
    private int port = 0;
    private String address = null;
    private long openSocketsCurrentCount = 0;
    private int acceptBacklog = 0;

    // TotalState Field
    private String serverState = null;
    private int serverStateImage = 0;
    private int memoryState = 0;
    private int jmsState = 0;
    private int ejbState = 0;
    private int jdbcState = 0;
    private int jmsFileStoreStatus = 0;

    // QUEUE 
    private int pendingRequestCurrentCount = 0;

    // MEMORY
    private long heapFreeCurrent = 0;
    private long heapSizeCurrent = 0;
    private long heapSizeMax = 0;
    private int heapFreePercent = 0;

    // JMS
    private int jmsFileStoreUseAge = 0;

    private List jmsStatusList = null;

    // EJB
    private List ejbPoolRuntimes = null;

    // JDBC
    private List jdbcConnectionPoolStateList = null;

    private boolean isAdminServer = false;

    public int getAcceptBacklog() {
        return acceptBacklog;
    }

    public void setAcceptBacklog(int acceptBacklog) {
        this.acceptBacklog = acceptBacklog;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List getEjbPoolRuntimes() {
        return ejbPoolRuntimes;
    }

    public void setEjbPoolRuntimes(List ejbPoolRuntimes) {
        this.ejbPoolRuntimes = ejbPoolRuntimes;
    }

    public int getEjbState() {
        return ejbState;
    }

    public void setEjbState(int ejbState) {
        this.ejbState = ejbState;
    }

    public long getHeapFreeCurrent() {
        return heapFreeCurrent;
    }

    public void setHeapFreeCurrent(long heapFreeCurrent) {
        this.heapFreeCurrent = heapFreeCurrent;
    }

    public long getHeapSizeCurrent() {
        return heapSizeCurrent;
    }

    public void setHeapSizeCurrent(long heapSizeCurrent) {
        this.heapSizeCurrent = heapSizeCurrent;
    }

    public boolean isAdminServer() {
        return isAdminServer;
    }

    public void setAdminServer(boolean isAdminServer) {
        this.isAdminServer = isAdminServer;
    }

    public List getJdbcConnectionPoolStateList() {
        return jdbcConnectionPoolStateList;
    }

    public void setJdbcConnectionPoolStateList(List jdbcConnectionPoolStateList) {
        this.jdbcConnectionPoolStateList = jdbcConnectionPoolStateList;
    }

    public int getJdbcState() {
        return jdbcState;
    }

    public void setJdbcState(int jdbcState) {
        this.jdbcState = jdbcState;
    }

    public int getJmsFileStoreStatus() {
        return jmsFileStoreStatus;
    }

    public void setJmsFileStoreStatus(int jmsFileStoreStatus) {
        this.jmsFileStoreStatus = jmsFileStoreStatus;
    }

    public int getJmsState() {
        return jmsState;
    }

    public void setJmsState(int jmsState) {
        this.jmsState = jmsState;
    }

    public List getJmsStatusList() {
        return jmsStatusList;
    }

    public void setJmsStatusList(List jmsStatusList) {
        this.jmsStatusList = jmsStatusList;
    }

    public int getMemoryState() {
        return memoryState;
    }

    public void setMemoryState(int memoryState) {
        this.memoryState = memoryState;
    }

    public long getOpenSocketsCurrentCount() {
        return openSocketsCurrentCount;
    }

    public void setOpenSocketsCurrentCount(long openSocketsCurrentCount) {
        this.openSocketsCurrentCount = openSocketsCurrentCount;
    }

    public int getPendingRequestCurrentCount() {
        return pendingRequestCurrentCount;
    }

    public void setPendingRequestCurrentCount(int pendingRequestCurrentCount) {
        this.pendingRequestCurrentCount = pendingRequestCurrentCount;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getServerState() {
        return serverState;
    }

    public void setServerState(String serverState) {
        this.serverState = serverState;
    }

    public int getServerStateImage() {
        return serverStateImage;
    }

    public void setServerStateImage(int serverStateImage) {
        this.serverStateImage = serverStateImage;
    }

    public int getJmsFileStoreUseAge() {
        return jmsFileStoreUseAge;
    }

    public void setJmsFileStoreUseAge(int jmsFileStoreUseAge) {
        this.jmsFileStoreUseAge = jmsFileStoreUseAge;
    }

    /**
     * @return the service
     */
    public String getService() {
        return service;
    }

    /**
     * @param service the service to set
     */
    public void setService(String service) {
        this.service = service;
    }

    public long getHeapSizeMax() {
        return heapSizeMax;
    }

    public void setHeapSizeMax(long heapSizeMax) {
        this.heapSizeMax = heapSizeMax;
    }

    public int getHeapFreePercent() {
        return heapFreePercent;
    }

    public void setHeapFreePercent(int heapFreePercent) {
        this.heapFreePercent = heapFreePercent;
    }

	@Override
	public String toString() {
		return "EAIEngineStatusVo [service=" + service + ", serverName=" + serverName + ", port=" + port + ", address="
				+ address + ", openSocketsCurrentCount=" + openSocketsCurrentCount + ", acceptBacklog=" + acceptBacklog
				+ ", serverState=" + serverState + ", serverStateImage=" + serverStateImage + ", memoryState="
				+ memoryState + ", jmsState=" + jmsState + ", ejbState=" + ejbState + ", jdbcState=" + jdbcState
				+ ", jmsFileStoreStatus=" + jmsFileStoreStatus + ", pendingRequestCurrentCount="
				+ pendingRequestCurrentCount + ", heapFreeCurrent=" + heapFreeCurrent + ", heapSizeCurrent="
				+ heapSizeCurrent + ", heapSizeMax=" + heapSizeMax + ", heapFreePercent=" + heapFreePercent
				+ ", jmsFileStoreUseAge=" + jmsFileStoreUseAge + ", jmsStatusList=" + jmsStatusList
				+ ", ejbPoolRuntimes=" + ejbPoolRuntimes + ", jdbcConnectionPoolStateList="
				+ jdbcConnectionPoolStateList + ", isAdminServer=" + isAdminServer + "]";
	}

}
