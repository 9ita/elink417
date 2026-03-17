package com.eactive.eai.rms.onl.statistics.etc.vo;

/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : music75
 * @version : $Revision: 1.1 $
 * @since : rts 1.0
 */
public class ResponseTimeTopTenVO {

    private String slowTotalCount;
    private String slowCount;
    private String eaiBzwkName;
    private String eaiSvcName;
    private String eaiSvcDesc;

    public String getEaiBzwkName() {
        return eaiBzwkName;
    }

    public String getEaiSvcName() {
        return eaiSvcName;
    }

    public String getSlowCount() {
        return slowCount;
    }

    public String getSlowTotalCount() {
        return slowTotalCount;
    }

    public void setEaiBzwkName(String eaiBzwkDstcd) {
        this.eaiBzwkName = eaiBzwkDstcd;
    }

    public void setEaiSvcName(String eaiSvcName) {
        this.eaiSvcName = eaiSvcName;
    }

    public void setSlowCount(String slowCount) {
        this.slowCount = slowCount;
    }

    public void setSlowTotalCount(String slowTotalCount) {
        this.slowTotalCount = slowTotalCount;
    }

    public String getEaiSvcDesc() {
        return eaiSvcDesc;
    }

    public void setEaiSvcDesc(String eaiSvcDesc) {
        this.eaiSvcDesc = eaiSvcDesc;
    }
}
