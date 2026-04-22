package com.eactive.eai.rms.onl.adapter.common.vo;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.eactive.eai.rms.onl.common.vo.SearchForm;

/**
 * <pre>
 * 1. ��� : 
 * 2. ó�� ���� : 
 *     - 
 * 3. ���ǻ��� : 
 * </pre>
 * @author  : �ڱ⼷
 * @version : $Revision: 1.3 $
 * @since : rts 1.0
 */
public class ErrorContentForm
        extends SearchForm {

    /** log level */
    private String logLevel = "TOTAL";

    private String componentId = "";

    /** log type */
    private String logType = "WCA";

    private String adapterGroupNm;
    
    private String luGroupNm;
    
    private String luNm;

    /** @return Returns the logLevel. */
    public String getLogLevel() {
        return logLevel;
    }

    /** @param logLevel The logLevel to set. */
    public void setLogLevel(String logLevel) {
        this.logLevel = logLevel;
    }

    /** @return Returns the logType. */
    public String getLogType() {
        if (logType == null) {
            return null;
        } else {
            return logType.trim();
        }
    }

    /** @param logType The logType to set. */
    public void setLogType(String logType) {
        this.logType = logType;
    }

    public String getComponentId() {
        return componentId;
    }

    public void setComponentId(String componentId) {
        this.componentId = componentId;
    }

    /**
     * @see Object#toString()
     */
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.DEFAULT_STYLE).appendSuper(super.toString()).append("logLevel",
            this.logLevel).append("componentId", this.componentId).append("logType",
            this.logType).toString();
    }

    public String getAdapterGroupNm() {
        return adapterGroupNm;
    }

    public void setAdapterGroupNm(String adapterGroupNm) {
        this.adapterGroupNm = adapterGroupNm;
    }

    public String getLuGroupNm() {
        return luGroupNm;
    }

    public void setLuGroupNm(String luGroupNm) {
        this.luGroupNm = luGroupNm;
    }

    public String getLuNm() {
        return luNm;
    }

    public void setLuNm(String luNm) {
        this.luNm = luNm;
    }

}
