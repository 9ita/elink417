package com.eactive.eai.rms.onl.tracking.vo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.eactive.eai.rms.onl.common.vo.BaseForm;

/**
 *
 * <pre>
 * 1. ��� :
 * 2. ó�� ���� :
 *     -
 * 3. ���ǻ��� :
 * </pre>
 * @author  : �̵�ö
 * @version : $Revision: 1.4 $
 * @since : rts 1.0
 */
public class TransactionTrackingForm
        extends BaseForm
        implements Serializable {
	private String errorYn = "";

    private String svcOgNo = "";

    private String eaiSvcCd = "";

    private String keyMgtMsgCtnt = "";

    private String trceAltkey1 = "";

    private String trceAltkey2 = "";

    private String startTime = "";

    private String endTime = "";

    private String eaiBzwkDstcd = "";
    
    private String logPssSno = "";

    public String getLogPssSno() {
        return this.logPssSno;
    }

    public void setLogPssSno(String logPssSno) {
        this.logPssSno = logPssSno;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getSvcOgNo() {
        return svcOgNo;
    }

    public void setSvcOgNo(String svcOgNo) {
        this.svcOgNo = svcOgNo;
    }

    public String getTrceAltkey2() {
        return trceAltkey2;
    }

    public void setTrceAltkey2(String taceAltkey2) {
        this.trceAltkey2 = taceAltkey2;
    }

    public String getTrceAltkey1() {
        return trceAltkey1;
    }

    public void setTrceAltkey1(String trceAltkey1) {
        this.trceAltkey1 = trceAltkey1;
    }

    public String getEaiSvcCd() {
        return eaiSvcCd;
    }

    public void setEaiSvcCd(String eaiSvcCd) {
        this.eaiSvcCd = eaiSvcCd;
    }

    /**
     * @see Object#toString()
     */
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.DEFAULT_STYLE).appendSuper(
            super.toString()).append("taceAltkey2", this.trceAltkey2).append(
            "eaiSvcCd", this.eaiSvcCd).append("svcOgNo", this.svcOgNo).append(
            "startTime", this.startTime).append("trceAltkey1", this.trceAltkey1).append(
            "endTime", this.endTime).toString();
    }

    public String getKeyMgtMsgCtnt() {
        return keyMgtMsgCtnt;
    }

    public void setKeyMgtMsgCtnt(String keyMgtMsgCtnt) {
        this.keyMgtMsgCtnt = keyMgtMsgCtnt;
    }

    public String getEaiBzwkDstcd() {
        return eaiBzwkDstcd;
    }

    public void setEaiBzwkDstcd(String eaiBzwkDstcd) {
        this.eaiBzwkDstcd = eaiBzwkDstcd;
    }

	public String getErrorYn() {
		return errorYn;
	}

	public void setErrorYn(String errorYn) {
		this.errorYn = errorYn;
	}

}
