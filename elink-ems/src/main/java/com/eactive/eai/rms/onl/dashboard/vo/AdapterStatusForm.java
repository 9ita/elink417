package com.eactive.eai.rms.onl.dashboard.vo;

import com.eactive.eai.rms.onl.common.vo.HostInfomationForm;

/**
 * <pre>
 * 1. 기능 :
 * 2. 처리 개요 :
 *     -
 * 3. 주의사항 :
 * </pre>
 */
public class AdapterStatusForm
        extends HostInfomationForm {

    private String cmd = "";

    private String adapterType = "";

    private String adapterGroupNm = "";

    private String adapterNm = "";

    private String adapterStartStop = "";
    

    public String getAdapterType() {
        return adapterType;
    }

    public void setAdapterType(String adapterType) {
        this.adapterType = adapterType;
    }

    public String getCmd() {
        return cmd;
    }

    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    public String getAdapterGroupNm() {
        return adapterGroupNm;
    }

    public void setAdapterGroupNm(String adapterGroupNm) {
        this.adapterGroupNm = adapterGroupNm;
    }

    public String getAdapterNm() {
        return adapterNm;
    }

    public void setAdapterNm(String adapterNm) {
        this.adapterNm = adapterNm;
    }

    public String getAdapterStartStop() {
        return adapterStartStop;
    }

    public void setAdapterStartStop(String adapterStartStop) {
        this.adapterStartStop = adapterStartStop;
    }    
}
