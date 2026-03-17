package com.eactive.eai.rms.onl.statistics.backup.vo;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.onl.vo.PersistentVo;

public class Tseaist04VO implements PersistentVo{

    private String statcYm;
    private String statcY;
    private String eaiBzwkDstcd;
    private String eaiSvcName;
    private String intfacPtrnCd;
    private String chnlMdiaDstcd;
    private String logPrcssSerno;
    private String stndMsgUseYn;
    private String eaiSvcDesc;
    private long mnTrsmtNoitm1, mnErrNoitm1;
    private long mnTrsmtNoitm2, mnErrNoitm2;
    private long mnTrsmtNoitm3, mnErrNoitm3;
    private long mnTrsmtNoitm4, mnErrNoitm4;
    private long mnTrsmtNoitm5, mnErrNoitm5;
    private long mnTrsmtNoitm6, mnErrNoitm6;
    private long mnTrsmtNoitm7, mnErrNoitm7;
    private long mnTrsmtNoitm8, mnErrNoitm8;
    private long mnTrsmtNoitm9, mnErrNoitm9;
    private long mnTrsmtNoitm10, mnErrNoitm10;
    private long mnTrsmtNoitm11, mnErrNoitm11;
    private long mnTrsmtNoitm12, mnErrNoitm12;
    private float mnRspnsAvgVal1;
    private float mnRspnsAvgVal2;
    private float mnRspnsAvgVal3;
    private float mnRspnsAvgVal4;
    private float mnRspnsAvgVal5;
    private float mnRspnsAvgVal6;
    private float mnRspnsAvgVal7;
    private float mnRspnsAvgVal8;
    private float mnRspnsAvgVal9;
    private float mnRspnsAvgVal10;
    private float mnRspnsAvgVal11;
    private float mnRspnsAvgVal12;
    private long ynTrsmtNoitm, ynErrNoitm;
    private long thisMonthProcColumnName, lastMonthProcColumnName;
    private long thisMonthErrColumnName, lastMonthErrColumnName;

    public String getSchemaId() {
        return DataSourceContextHolder.getDataSourceType().getSchema();
    }
    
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

    public String getIntfacPtrnCd() {
        return intfacPtrnCd;
    }

    public void setIntfacPtrnCd(String intfacPtrnCd) {
        this.intfacPtrnCd = intfacPtrnCd;
    }

    public long getLastMonthErrColumnName() {
        return lastMonthErrColumnName;
    }

    public void setLastMonthErrColumnName(long lastMonthErrColumnName) {
        this.lastMonthErrColumnName = lastMonthErrColumnName;
    }

    public long getLastMonthProcColumnName() {
        return lastMonthProcColumnName;
    }

    public void setLastMonthProcColumnName(long lastMonthProcColumnName) {
        this.lastMonthProcColumnName = lastMonthProcColumnName;
    }

    public String getLogPrcssSerno() {
        return logPrcssSerno;
    }

    public void setLogPrcssSerno(String logPrcssSerno) {
        this.logPrcssSerno = logPrcssSerno;
    }

    public long getMnErrNoitm1() {
        return mnErrNoitm1;
    }

    public void setMnErrNoitm1(long mnErrNoitm1) {
        this.mnErrNoitm1 = mnErrNoitm1;
    }

    public long getMnErrNoitm10() {
        return mnErrNoitm10;
    }

    public void setMnErrNoitm10(long mnErrNoitm10) {
        this.mnErrNoitm10 = mnErrNoitm10;
    }

    public long getMnErrNoitm11() {
        return mnErrNoitm11;
    }

    public void setMnErrNoitm11(long mnErrNoitm11) {
        this.mnErrNoitm11 = mnErrNoitm11;
    }

    public long getMnErrNoitm12() {
        return mnErrNoitm12;
    }

    public void setMnErrNoitm12(long mnErrNoitm12) {
        this.mnErrNoitm12 = mnErrNoitm12;
    }

    public long getMnErrNoitm2() {
        return mnErrNoitm2;
    }

    public void setMnErrNoitm2(long mnErrNoitm2) {
        this.mnErrNoitm2 = mnErrNoitm2;
    }

    public long getMnErrNoitm3() {
        return mnErrNoitm3;
    }

    public void setMnErrNoitm3(long mnErrNoitm3) {
        this.mnErrNoitm3 = mnErrNoitm3;
    }

    public long getMnErrNoitm4() {
        return mnErrNoitm4;
    }

    public void setMnErrNoitm4(long mnErrNoitm4) {
        this.mnErrNoitm4 = mnErrNoitm4;
    }

    public long getMnErrNoitm5() {
        return mnErrNoitm5;
    }

    public void setMnErrNoitm5(long mnErrNoitm5) {
        this.mnErrNoitm5 = mnErrNoitm5;
    }

    public long getMnErrNoitm6() {
        return mnErrNoitm6;
    }

    public void setMnErrNoitm6(long mnErrNoitm6) {
        this.mnErrNoitm6 = mnErrNoitm6;
    }

    public long getMnErrNoitm7() {
        return mnErrNoitm7;
    }

    public void setMnErrNoitm7(long mnErrNoitm7) {
        this.mnErrNoitm7 = mnErrNoitm7;
    }

    public long getMnErrNoitm8() {
        return mnErrNoitm8;
    }

    public void setMnErrNoitm8(long mnErrNoitm8) {
        this.mnErrNoitm8 = mnErrNoitm8;
    }

    public long getMnErrNoitm9() {
        return mnErrNoitm9;
    }

    public void setMnErrNoitm9(long mnErrNoitm9) {
        this.mnErrNoitm9 = mnErrNoitm9;
    }

    public float getMnRspnsAvgVal1() {
        return mnRspnsAvgVal1;
    }

    public void setMnRspnsAvgVal1(float mnRspnsAvgVal1) {
        this.mnRspnsAvgVal1 = mnRspnsAvgVal1;
    }

    public float getMnRspnsAvgVal10() {
        return mnRspnsAvgVal10;
    }

    public void setMnRspnsAvgVal10(float mnRspnsAvgVal10) {
        this.mnRspnsAvgVal10 = mnRspnsAvgVal10;
    }

    public float getMnRspnsAvgVal11() {
        return mnRspnsAvgVal11;
    }

    public void setMnRspnsAvgVal11(float mnRspnsAvgVal11) {
        this.mnRspnsAvgVal11 = mnRspnsAvgVal11;
    }

    public float getMnRspnsAvgVal12() {
        return mnRspnsAvgVal12;
    }

    public void setMnRspnsAvgVal12(float mnRspnsAvgVal12) {
        this.mnRspnsAvgVal12 = mnRspnsAvgVal12;
    }

    public float getMnRspnsAvgVal2() {
        return mnRspnsAvgVal2;
    }

    public void setMnRspnsAvgVal2(float mnRspnsAvgVal2) {
        this.mnRspnsAvgVal2 = mnRspnsAvgVal2;
    }

    public float getMnRspnsAvgVal3() {
        return mnRspnsAvgVal3;
    }

    public void setMnRspnsAvgVal3(float mnRspnsAvgVal3) {
        this.mnRspnsAvgVal3 = mnRspnsAvgVal3;
    }

    public float getMnRspnsAvgVal4() {
        return mnRspnsAvgVal4;
    }

    public void setMnRspnsAvgVal4(float mnRspnsAvgVal4) {
        this.mnRspnsAvgVal4 = mnRspnsAvgVal4;
    }

    public float getMnRspnsAvgVal5() {
        return mnRspnsAvgVal5;
    }

    public void setMnRspnsAvgVal5(float mnRspnsAvgVal5) {
        this.mnRspnsAvgVal5 = mnRspnsAvgVal5;
    }

    public float getMnRspnsAvgVal6() {
        return mnRspnsAvgVal6;
    }

    public void setMnRspnsAvgVal6(float mnRspnsAvgVal6) {
        this.mnRspnsAvgVal6 = mnRspnsAvgVal6;
    }

    public float getMnRspnsAvgVal7() {
        return mnRspnsAvgVal7;
    }

    public void setMnRspnsAvgVal7(float mnRspnsAvgVal7) {
        this.mnRspnsAvgVal7 = mnRspnsAvgVal7;
    }

    public float getMnRspnsAvgVal8() {
        return mnRspnsAvgVal8;
    }

    public void setMnRspnsAvgVal8(float mnRspnsAvgVal8) {
        this.mnRspnsAvgVal8 = mnRspnsAvgVal8;
    }

    public float getMnRspnsAvgVal9() {
        return mnRspnsAvgVal9;
    }

    public void setMnRspnsAvgVal9(float mnRspnsAvgVal9) {
        this.mnRspnsAvgVal9 = mnRspnsAvgVal9;
    }

    public long getMnTrsmtNoitm1() {
        return mnTrsmtNoitm1;
    }

    public void setMnTrsmtNoitm1(long mnTrsmtNoitm1) {
        this.mnTrsmtNoitm1 = mnTrsmtNoitm1;
    }

    public long getMnTrsmtNoitm10() {
        return mnTrsmtNoitm10;
    }

    public void setMnTrsmtNoitm10(long mnTrsmtNoitm10) {
        this.mnTrsmtNoitm10 = mnTrsmtNoitm10;
    }

    public long getMnTrsmtNoitm11() {
        return mnTrsmtNoitm11;
    }

    public void setMnTrsmtNoitm11(long mnTrsmtNoitm11) {
        this.mnTrsmtNoitm11 = mnTrsmtNoitm11;
    }

    public long getMnTrsmtNoitm12() {
        return mnTrsmtNoitm12;
    }

    public void setMnTrsmtNoitm12(long mnTrsmtNoitm12) {
        this.mnTrsmtNoitm12 = mnTrsmtNoitm12;
    }

    public long getMnTrsmtNoitm2() {
        return mnTrsmtNoitm2;
    }

    public void setMnTrsmtNoitm2(long mnTrsmtNoitm2) {
        this.mnTrsmtNoitm2 = mnTrsmtNoitm2;
    }

    public long getMnTrsmtNoitm3() {
        return mnTrsmtNoitm3;
    }

    public void setMnTrsmtNoitm3(long mnTrsmtNoitm3) {
        this.mnTrsmtNoitm3 = mnTrsmtNoitm3;
    }

    public long getMnTrsmtNoitm4() {
        return mnTrsmtNoitm4;
    }

    public void setMnTrsmtNoitm4(long mnTrsmtNoitm4) {
        this.mnTrsmtNoitm4 = mnTrsmtNoitm4;
    }

    public long getMnTrsmtNoitm5() {
        return mnTrsmtNoitm5;
    }

    public void setMnTrsmtNoitm5(long mnTrsmtNoitm5) {
        this.mnTrsmtNoitm5 = mnTrsmtNoitm5;
    }

    public long getMnTrsmtNoitm6() {
        return mnTrsmtNoitm6;
    }

    public void setMnTrsmtNoitm6(long mnTrsmtNoitm6) {
        this.mnTrsmtNoitm6 = mnTrsmtNoitm6;
    }

    public long getMnTrsmtNoitm7() {
        return mnTrsmtNoitm7;
    }

    public void setMnTrsmtNoitm7(long mnTrsmtNoitm7) {
        this.mnTrsmtNoitm7 = mnTrsmtNoitm7;
    }

    public long getMnTrsmtNoitm8() {
        return mnTrsmtNoitm8;
    }

    public void setMnTrsmtNoitm8(long mnTrsmtNoitm8) {
        this.mnTrsmtNoitm8 = mnTrsmtNoitm8;
    }

    public long getMnTrsmtNoitm9() {
        return mnTrsmtNoitm9;
    }

    public void setMnTrsmtNoitm9(long mnTrsmtNoitm9) {
        this.mnTrsmtNoitm9 = mnTrsmtNoitm9;
    }

    public String getStatcY() {
        return statcY;
    }

    public void setStatcY(String statcY) {
        this.statcY = statcY;
    }

    public String getStatcYm() {
        return statcYm;
    }

    public void setStatcYm(String statcYm) {
        this.statcYm = statcYm;
    }

    public String getStndMsgUseYn() {
        return stndMsgUseYn;
    }

    public void setStndMsgUseYn(String stndMsgUseYn) {
        this.stndMsgUseYn = stndMsgUseYn;
    }

    public long getThisMonthErrColumnName() {
        return thisMonthErrColumnName;
    }

    public void setThisMonthErrColumnName(long thisMonthErrColumnName) {
        this.thisMonthErrColumnName = thisMonthErrColumnName;
    }

    public long getThisMonthProcColumnName() {
        return thisMonthProcColumnName;
    }

    public void setThisMonthProcColumnName(long thisMonthProcColumnName) {
        this.thisMonthProcColumnName = thisMonthProcColumnName;
    }

    public long getYnErrNoitm() {
        return ynErrNoitm;
    }

    public void setYnErrNoitm(long ynErrNoitm) {
        this.ynErrNoitm = ynErrNoitm;
    }

    public long getYnTrsmtNoitm() {
        return ynTrsmtNoitm;
    }

    public void setYnTrsmtNoitm(long ynTrsmtNoitm) {
        this.ynTrsmtNoitm = ynTrsmtNoitm;
    }



}
