package com.eactive.eai.rms.client.service;

import java.util.Properties;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import com.eactive.eai.common.util.ContainerUtil;
import com.eactive.eai.rms.client.context.RmsProperties;
import com.eactive.eai.rms.onl.vo.EAIEngineStatusVo;

/**
 * <pre>
 * 1. 기능 : EAI Engine의 상태를 조회 합니다. 
 * 2. 처리 개요 :
 * -
 * 3. 주의사항 :
 * </pre>
 * 
 * @author  : 박기섭
 * @version : $Revision: 1.9 $
 * @since : rts 1.0
 */
public abstract class EaiEngineStatusService implements ApplicationContextAware {

    /** F/W logger. */
    protected static com.eactive.eai.common.util.Logger logger = com.eactive.eai.common.util.Logger.getLogger(com.eactive.eai.common.util.Logger.LOGGER_CLIENT);


    /** The application context. */
    protected ApplicationContext applicationContext;

    protected RmsProperties rmsProperties;

    protected Properties adminClientProperties;

    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public void setAdminClientProperties(Properties adminClientProperties) {
        this.adminClientProperties = adminClientProperties;
    }

    public void setRmsProperties(RmsProperties rmsProperties) {
        this.rmsProperties = rmsProperties;
    }

    public EaiEngineStatusService() {
        super();
    }

    public abstract EAIEngineStatusVo getEAIEngineStatus() throws Exception ;

    public abstract void setServerStatus(EAIEngineStatusVo status) ;

    public abstract void setJVMRuntimeStatus(EAIEngineStatusVo status) ;
}
