package com.eactive.eai.rms.config;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterRegistration;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;

import org.springframework.orm.jpa.support.OpenEntityManagerInViewFilter;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.filter.DelegatingFilterProxy;

import com.eactive.eai.rms.common.filter.MonitoringFrontFilter;

public class FilterConfigInitializer implements WebApplicationInitializer {

   @Override
   public void onStartup(ServletContext servletContext) throws ServletException {
      
//      // Redis Session Clustering Config
//      if(!"LOCAL".equals(System.getProperty("eai.datasource.type"))) {
//         
//    	 //redis 때문에 추가
//         FilterRegistration.Dynamic springSessionRepositoryFilter = servletContext.addFilter("springSessionRepositoryFilter", DelegatingFilterProxy.class);
//         springSessionRepositoryFilter.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST, DispatcherType.ERROR), false, "/*");
//         
//      }
      
      FilterRegistration.Dynamic encodingFilter = servletContext.addFilter("encodingFilter", new CharacterEncodingFilter());
      encodingFilter.setInitParameters(new HashMap<String,String>(){{put("encoding", "UTF-8");put( "forceEncoding", "true");}});
      encodingFilter.addMappingForUrlPatterns(null, true, "*.file");
      
      FilterRegistration.Dynamic encodingFilterEUCKR = servletContext.addFilter("encodingFilterEUCKR", new CharacterEncodingFilter());
      encodingFilterEUCKR.setInitParameters(new HashMap<String,String>(){{put("encoding", "UTF-8");put( "forceEncoding", "true");}});
      encodingFilterEUCKR.addMappingForUrlPatterns(null, true, "*.excel");
      
      FilterRegistration.Dynamic monitoringFrontFilter = servletContext.addFilter("MonitoringFrontFilter", new MonitoringFrontFilter());
      monitoringFrontFilter.addMappingForUrlPatterns(null, true, "/*");
      
   }

}