package com.eactive.eai.rms.onl.vo;

import java.util.Date;

public class TodaysHostStatusVo extends HostStatusVo {

    private static final long serialVersionUID = 1L;

    private Date today = new Date();

    private String cpuHostName = "";
    private String memoryHostName = "";
    private String diskHostName = "";

    public String getCpuHostName() {
        return cpuHostName;
    }

    public void setCpuHostName(String cpuHostName) {
        this.cpuHostName = cpuHostName;
    }

    public String getMemoryHostName() {
        return memoryHostName;
    }

    public void setMemoryHostName(String memoryHostName) {
        this.memoryHostName = memoryHostName;
    }

    public String getDiskHostName() {
        return diskHostName;
    }

    public void setDiskHostName(String diskHostName) {
        this.diskHostName = diskHostName;
    }

    public Date getToday() {
        return today;
    }

    public void setToday(Date today) {
        this.today = today;
    }

}
