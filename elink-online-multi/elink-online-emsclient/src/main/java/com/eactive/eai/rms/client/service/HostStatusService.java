package com.eactive.eai.rms.client.service;

import org.springframework.beans.factory.InitializingBean;

import com.eactive.eai.rms.client.util.CommandParser;
import com.eactive.eai.rms.client.util.CommandUtils;
import com.eactive.eai.rms.client.util.WindowsSystemMon;

/**
 * The Class HostStatusService.
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * <pre> 
 * </pre>
 * 
 * 
 * 
 * @author  : $Author: 박기섭 $
 * @version : $Revision: 1.7 $
 */
public abstract class HostStatusService implements InitializingBean {

    /** F/W logger. */
    protected static com.eactive.eai.common.util.Logger logger = com.eactive.eai.common.util.Logger.getLogger(com.eactive.eai.common.util.Logger.LOGGER_CLIENT);

    protected static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().startsWith("windows") ? true : false;

    protected int TOTAL_MEMORY = 0;

    /**
     * Gets the cpu percentage.
     * 
     * @return the cpu percentage
     */
    public abstract int getCpuPercentage();

    /**
     * Gets the disk percentage.
     * 
     * @param path the path
     * 
     * @return the disk percentage
     */
    public abstract int getDiskPercentage(String path) ;

    /**
     * Gets the memory percentage.
     * 
     * @return the memory percentage
     */
    public abstract int getMemoryPercentage() ;

    /**
     * 시스템의 전체 메모리 값을 구한다.
     *  
     * @see org.springframework.beans.factory.InitializingBean#afterPropertiesSet()
     */
    public abstract void afterPropertiesSet() throws Exception ;


}
