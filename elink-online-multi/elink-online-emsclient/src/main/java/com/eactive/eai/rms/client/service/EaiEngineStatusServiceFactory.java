package com.eactive.eai.rms.client.service;

import com.eactive.eai.rms.client.context.RmsProperties;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.Properties;

public class EaiEngineStatusServiceFactory implements FactoryBean<EaiEngineStatusService> , ApplicationContextAware, InitializingBean {

    private String implType;

    protected ApplicationContext applicationContext;

    private RmsProperties rmsProperties;

    private Properties adminClientProperties;

    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public void setAdminClientProperties(Properties adminClientProperties) {
        this.adminClientProperties = adminClientProperties;
    }

    public void setRmsProperties(RmsProperties rmsProperties) {
        this.rmsProperties = rmsProperties;
    }
    @Override
    public void afterPropertiesSet() {
        if (rmsProperties != null) {
            this.implType = rmsProperties.getStringProperty("SERVICE_IMPL_EAIENGINESTATUS", "");
        }
    }

    @Override
    public EaiEngineStatusService getObject() {
        EaiEngineStatusService service = null;
        try{
            if (StringUtils.isBlank(implType) ){
                service = new EaiEngineStatusServiceImpl();
            }else{
                Class cl = Class.forName(implType);
                service =  (EaiEngineStatusService)cl.newInstance();
            }
        }catch (Exception e){
            service = new EaiEngineStatusServiceImpl();
        }
        applicationContext.getAutowireCapableBeanFactory().autowireBean(service);
        applicationContext.getAutowireCapableBeanFactory().initializeBean(service, "eaiEngineStatusService");
        service.setRmsProperties(rmsProperties);
        service.setAdminClientProperties(adminClientProperties);
        return service;
    }

    @Override
    public Class<?> getObjectType() {
        return EaiEngineStatusService.class;
    }
}
