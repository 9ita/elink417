package com.eactive.eai.rms.common.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;

import lombok.extern.slf4j.Slf4j;
/**
@formatter:off
@startuml
interface HandlerInterceptor {
}

class DataSourceTypeInterceptor [[java:com.eactive.eai.rms.common.interceptor.DataSourceTypeInterceptor]] {
    +preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Object): boolean
    +afterCompletion(request: HttpServletRequest, response: HttpServletResponse, handler: Object, ex: Exception): void
}
HandlerInterceptor <|.. DataSourceTypeInterceptor

class DataSourceContextHolder [[java:com.eactive.eai.rms.common.datasource.DataSourceContextHolder]] {
    -{static} contextHolder: ThreadLocal<DataSourceType>
    +{static} setDataSourceType(dataSourceType: DataSourceType): void
    +{static} getDataSourceType(): DataSourceType
    +{static} clearDataSourceType(): void
    +{static} getDataSourceType(request: HttpServletRequest): DataSourceType
    +{static} getRender(request: HttpServletRequest): List<String>
}

DataSourceTypeInterceptor::preHandle ..> DataSourceContextHolder::setDataSourceType : setDataSourceType()
DataSourceTypeInterceptor::afterCompletion ..> DataSourceContextHolder::clearDataSourceType : clearDataSourceType()

@enduml

@formatter:on
 * 
 */
@Slf4j
public class DataSourceTypeInterceptor implements HandlerInterceptor {
	
    @Override
    public void afterCompletion(HttpServletRequest request,
            HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
    	//DataSourceType d =DataSourceContextHolder.getDataSourceType();
        DataSourceContextHolder.clearDataSourceType();
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler) throws Exception {
    	
		DataSourceType dataSourceType = DataSourceContextHolder.getDataSourceType(request);
		DataSourceContextHolder.setDataSourceType(dataSourceType);
		log.trace("dataSourceType : {}", dataSourceType);
		return true;
    }
}
