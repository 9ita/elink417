package com.eactive.eai.rms.onl.statistics.eaisvcname.vo;

import com.eactive.eai.rms.onl.common.vo.SearchForm;

public class StatisticsForm
        extends SearchForm {

    private String startDate = "";

    private String endDate = "";

    private String eaiSvcName = "";

    private String eaiBzwkDstcd = "";

    private String chnlMdiaDstcd = "";

    private String stndMsgUseYn = "";

    private String intfacPtrnCd = "";

    public String getChnlMdiaDstcd() {
        return chnlMdiaDstcd;
    }

    public void setChnlMdiaDstcd(String chnlMdiaDstcd) {
        this.chnlMdiaDstcd = chnlMdiaDstcd;
    }

    public String getEaiBzwkDstcd() {
        return eaiBzwkDstcd;
    }

    public void setEaiBzwkDstcd(String eaiBzwkDstcd) {
        this.eaiBzwkDstcd = eaiBzwkDstcd;
    }

    public String getEaiSvcName() {
        return eaiSvcName;
    }

    public void setEaiSvcName(String eaiSvcName) {
        this.eaiSvcName = eaiSvcName;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getIntfacPtrnCd() {
        return intfacPtrnCd;
    }

    public void setIntfacPtrnCd(String intfacPtrnCd) {
        this.intfacPtrnCd = intfacPtrnCd;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStndMsgUseYn() {
        return stndMsgUseYn;
    }

    public void setStndMsgUseYn(String stndMsgUseYn) {
        this.stndMsgUseYn = stndMsgUseYn;
    }


}
