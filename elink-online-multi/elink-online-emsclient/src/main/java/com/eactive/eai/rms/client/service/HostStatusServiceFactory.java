package com.eactive.eai.rms.client.service;

import com.eactive.eai.rms.client.context.RmsProperties;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;

import java.util.Properties;

public class HostStatusServiceFactory implements FactoryBean<HostStatusService>, InitializingBean {

    private String implType;

    protected RmsProperties rmsProperties;

    public void setRmsProperties(RmsProperties rmsProperties) {
        this.rmsProperties = rmsProperties;
    }
    @Override
    public void afterPropertiesSet() {
        if (rmsProperties != null) {
            this.implType = rmsProperties.getStringProperty("SERVICE_IMPL_HOSTSTATUS","");
        }
    }
    @Override
    public HostStatusService getObject() {
        try{
            if (StringUtils.isBlank(implType) ){
                return new HostStatusServiceImpl();
            }else{
                Class cl = Class.forName(implType);
                return (HostStatusService)cl.newInstance();
            }
        }catch (Exception e){
            return new HostStatusServiceImpl();
        }
    }

    @Override
    public Class<?> getObjectType() {
        return HostStatusService.class;
    }

}
