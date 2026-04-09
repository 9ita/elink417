package com.eactive.eai.rms.client.service;

import com.eactive.eai.common.util.ContainerUtil;
import com.eactive.eai.rms.client.context.RmsProperties;
import com.eactive.eai.rms.onl.vo.EAIEngineStatusVo;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.Properties;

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
public class EaiEngineStatusServiceImpl extends EaiEngineStatusService {


    public EaiEngineStatusServiceImpl() {
        super();
    }

    public EAIEngineStatusVo getEAIEngineStatus() throws Exception {

        EAIEngineStatusVo eaiEngineStatusVo = (EAIEngineStatusVo) applicationContext.getBean("eaiEngineStatusVo");
        try {
            setServerStatus(eaiEngineStatusVo);
            this.setJVMRuntimeStatus(eaiEngineStatusVo);

        } catch (Exception e) {
            logger.warn(e.getMessage(), e);
        }
        return eaiEngineStatusVo;
    }

    public void setServerStatus(EAIEngineStatusVo status) {

    	String instName     = rmsProperties.getStringProperty(RmsProperties.EAI_SERVER_INSTANCE_NAME);
    	status.setServerName(instName);
    	
		int state = 0;
		try {
			JMXMonitoring monitoring = JMXMonitoringFactory.createServerMonitoring(ContainerUtil.get());
			//JMX가 없을경우 무조건 정상
			if (monitoring == null) {
				status.setServerState(Integer.toString(2));
				return;
			}
			monitoring.init(this.adminClientProperties);
			state = (int)monitoring.getState(instName);
			status.setServerState(Integer.toString(state));
		} catch (Exception e) {
			status.setServerState(Integer.toString(state));
		}
        
    }

    public void setJVMRuntimeStatus(EAIEngineStatusVo status) {
        Runtime runtime = Runtime.getRuntime();

        status.setHeapFreeCurrent(runtime.freeMemory());
        status.setHeapSizeCurrent(runtime.totalMemory());
        status.setHeapSizeMax(runtime.maxMemory());

        long precent = (((status.getHeapSizeMax() - status.getHeapSizeCurrent()) + status.getHeapFreeCurrent()) * 100)
                / status.getHeapSizeMax();

        status.setHeapFreePercent(new Long(precent).intValue());
    }
}
