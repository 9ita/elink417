package com.eactive.eai.rms.onl.server.handler;

import com.eactive.eai.common.util.SystemUtil;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.StringUtils;
import com.eactive.eai.rms.data.entity.onl.property.PropertyService;
import com.eactive.eai.rms.onl.dashboard.service.Dashboard2RepositoryService;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.eactive.eai.rms.onl.server.repository.Repository;
import com.eactive.eai.rms.onl.vo.EAIEngineStatusVo;

import java.util.List;

@Component
public class EaiEngineStatusHandler implements IMessageHandler {

    private static final Logger logger = Logger.getLogger(EaiEngineStatusHandler.class);

    @Autowired
    @Qualifier("repository")
    Repository repository;

    @Autowired
    Dashboard2RepositoryService dashboard2RepositoryService;

    @Autowired
    @Qualifier("propertyService")
    private PropertyService propertyService;

    public Class<EAIEngineStatusVo> targetClass() {
        return EAIEngineStatusVo.class;
    }

    public void messageReceived( Object message)
            throws Exception {

        EAIEngineStatusVo vo = (EAIEngineStatusVo) message;
        repository.addMonitorData(vo.getHostName(), vo.getInstanceName(),
                vo.getCategory(), vo, 20);

        logger.debug("RECV Engine data["
                + vo.getInstanceName() + "] state="
                + vo.getServerState() + ", host="
                + vo.getHostName());


        if( StringUtils.isNotBlank(vo.getService()) ){
            DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(vo.getService().toUpperCase()));
            List<String> instances =  dashboard2RepositoryService.getInstNames(vo.getHostName());
            String agentMode = propertyService.getPrpty2valById("RMIInfo", "agent.mode");
            if( agentMode.isEmpty() ){
                agentMode = "";
            }

            if( "K8S".equals(agentMode) ){
                if(!SystemUtil.isDevServer()){
                    if( vo.getInstanceName().contains("primary") ){
                        dashboard2RepositoryService.initHostInstNames(true, vo);
                    }
                } else {
                    dashboard2RepositoryService.initHostInstNames(true, vo);
                }
            } else {
                if (instances == null){
                    dashboard2RepositoryService.initHostInstNames(true, vo);
                }
            }

            DataSourceContextHolder.clearDataSourceType();
        }
    }
}
