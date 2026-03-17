package com.eactive.eai.rms.onl.adapter.socket2.vo;

import java.io.Serializable;

import com.eactive.eai.rms.onl.common.vo.HostInfomationForm;

/**
 * 
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : 이동철
 * @version : $Revision: 1.1 $
 * @since : rts 1.0
 */
public class SocketConnectionListForm
        extends HostInfomationForm
        implements Serializable {

    private String adapterGrpNm = "";

    private String netadminCmd = "";

    public String getAdapterGrpNm() {
        return adapterGrpNm;
    }

    public void setAdapterGrpNm(String adapterGrpNm) {
        this.adapterGrpNm = adapterGrpNm;
    }

    public String getNetadminCmd() {
        return netadminCmd;
    }

    public void setNetadminCmd(String netadminCmd) {
        this.netadminCmd = netadminCmd;
    }

}
