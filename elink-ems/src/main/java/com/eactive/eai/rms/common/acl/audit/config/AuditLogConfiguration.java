package com.eactive.eai.rms.common.acl.audit.config;

import jakarta.servlet.ServletContext;

import com.eactive.eai.rms.common.acl.audit.adapter.out.file.ExceptAuditPointsFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.eactive.eai.rms.common.acl.audit.adapter.out.file.AuditPointsFactoryBean;
import com.eactive.eai.rms.common.context.MonitoringContext;

@Configuration
public class AuditLogConfiguration {

	@Bean
	public AuditProperties auditProperties(MonitoringContext monitoringContext) {
		String filePath = monitoringContext.getStringProperty("audit.filepath", "/WEB-INF/auditpoints.txt");
		String exceptFilePath = monitoringContext.getStringProperty("audit.exceptFilepath", "/WEB-INF/exceptAuditpoints.txt");
		boolean auditable = monitoringContext.getBooleanProperty("audit.auditable", false);
		return new AuditProperties(filePath, exceptFilePath, auditable);
	}

	@Bean("auditPoints")
	public AuditPointsFactoryBean auditPointsFactoryBean(ServletContext servletContext,
														 MonitoringContext monitoringContext) {
		return new AuditPointsFactoryBean(servletContext, auditProperties(monitoringContext));
	}

	@Bean("exceptAuditPoints")
	public ExceptAuditPointsFactoryBean exceptAuditPointsFactoryBean(ServletContext servletContext,
																	 MonitoringContext monitoringContext) {
		return new ExceptAuditPointsFactoryBean(servletContext, auditProperties(monitoringContext));
	}

}
