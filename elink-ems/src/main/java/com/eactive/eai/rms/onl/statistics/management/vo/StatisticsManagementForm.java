package com.eactive.eai.rms.onl.statistics.management.vo;

import com.eactive.eai.rms.onl.common.vo.BaseForm;
import com.eactive.eai.rms.onl.statistics.backup.vo.Tseaist01VO;

/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : music75
 * @version : $Revision: 1.4 $
 * @since : rts 1.0
 */
public class StatisticsManagementForm
        extends BaseForm {

    private String startDate;
    private String endDate;
    private String backupDate;
    private String backupMode;
    private Tseaist01VO tseaist01VO = new Tseaist01VO();

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getBackupDate() {
        return backupDate;
    }

    public void setBackupDate(String backupDate) {
        this.backupDate = backupDate;
    }

    public String getBackupMode() {
        return backupMode;
    }

    public void setBackupMode(String backupMode) {
        this.backupMode = backupMode;
    }

    public Tseaist01VO getTseaist01VO() {
        return tseaist01VO;
    }

    public void setTseaist01VO(Tseaist01VO tseaist01VO) {
        this.tseaist01VO = tseaist01VO;
    }
}
