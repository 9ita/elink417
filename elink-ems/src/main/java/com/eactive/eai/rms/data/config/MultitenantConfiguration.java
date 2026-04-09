package com.eactive.eai.rms.data.config;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Predicate;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import com.eactive.eai.common.util.ApplicationContextProvider;
import org.hibernate.cache.jcache.ConfigSettings;
import javax.cache.CacheManager;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.eactive.eai.data.jpa.BaseRepositoryImpl;
import com.eactive.eai.rms.data.EMSDataSource;
import com.eactive.kakao.rolling.TableSuffixResolver;

/**
 *
 @formatter:off
 @startuml
 set namespaceSeparator none
 package com.eactive.eai.rms.common.datasource as dataSourcePackage {
 class RoutingDataSourceTenantIdentifierResolver [[java:com.eactive.eai.rms.common.datasource.RoutingDataSourceTenantIdentifierResolver]] {
 +resolveCurrentTenantIdentifier(): String
 +validateExistingCurrentSessions(): boolean
 }

 class RoutingDataSource {
 -currentTenantIdentifierResolver : CurrentTenantIdentifierResolver
 #determineCurrentLookupKey(): Object
 }

 RoutingDataSource -[hidden]- RoutingDataSourceTenantIdentifierResolver
 }

 package org.hibernate. as hibernatePackage {
 package context.spi {
 interface CurrentTenantIdentifierResolver {
 }
 }
 package engine.jdbc.connections.spi {
 interface MultiTenantConnectionProvider {
 }
 }
 }

 package com.eactive.eai.rms.data.config as configPackage {

 class MultitenantConfiguration [[java:com.eactive.eai.rms.data.config.MultitenantConfiguration]] {
 +entityManagerFactory(dataSource: DataSource, hibernateProperties: Properties): LocalContainerEntityManagerFactoryBean
 +transactionManager(dataSource: DataSource, entityManagerFactory: EntityManagerFactory): TransactionManager
 +tableSuffixResolver(): TableSuffixResolver
 }
 class ConfigurableMultiTenantConnectionProvider {
 }
 MultitenantConfiguration --> ConfigurableMultiTenantConnectionProvider : configurableMultiTenantConnectionProvider()
 class RoutingDataSourceTenantIdentifierResolver {
 }
 MultitenantConfiguration --> CurrentTenantIdentifierResolver : tenantIdentifierResolver()
 class ConfigurableMultiTenantConnectionProvider [[java:com.eactive.eai.rms.data.config.ConfigurableMultiTenantConnectionProvider]] {
 -dataSource: DataSource
 +getAnyConnection(): Connection
 +releaseAnyConnection(connection: Connection): void
 +getConnection(tenantIdentifier: String): Connection
 +changeSchema(connection: Connection, tenantIdentifier: String): Connection
 +releaseConnection(tenantIdentifier: String, connection: Connection): void
 +supportsAggressiveRelease(): boolean
 +isUnwrappableAs(aClass: Class): boolean
 +unwrap(aClass: Class<T>): T
 }
 MultiTenantConnectionProvider <|.. ConfigurableMultiTenantConnectionProvider
 }

 RoutingDataSource ..> CurrentTenantIdentifierResolver
 RoutingDataSourceTenantIdentifierResolver ..|> CurrentTenantIdentifierResolver

 @enduml
 @formatter:on
 *
 */
@Configuration
@EnableScheduling
@EnableTransactionManagement
@EnableJpaAuditing(auditorAwareRef = "EMSAuditorAware")
@EnableJpaRepositories(entityManagerFactoryRef = "entityManagerFactory", transactionManagerRef = "transactionManager", basePackages = {
		"com.eactive.eai", }, repositoryBaseClass = BaseRepositoryImpl.class, excludeFilters = {
				@Filter(classes = EMSDataSource.class),
//				@Filter(type = FilterType.ASSIGNABLE_TYPE, classes = { DataLoaderRepository.class })
})
public class MultitenantConfiguration {

	@Bean("entityManagerFactory")
	@Primary
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(@Qualifier("dataSource") DataSource dataSource,
			@Qualifier("hibernateProperties") Properties hibernateProperties,
			CurrentTenantIdentifierResolver currentTenantIdentifierResolver,
			@Qualifier("jCacheManager") CacheManager cacheManager) {

		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource);
		bean.setPackagesToScan("com.eactive.eai.data", "com.eactive.eai.rms.data");
		bean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		bean.setJpaProperties(hibernateProperties);

		Map<String, Object> settings = new HashMap<>();
		settings.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER,
				configurableMultiTenantConnectionProvider(dataSource));
		settings.put(AvailableSettings.MULTI_TENANT_IDENTIFIER_RESOLVER, currentTenantIdentifierResolver);
		bean.setJpaPropertyMap(settings);

		bean.getJpaPropertyMap().put(ConfigSettings.CACHE_MANAGER, cacheManager);

		return bean;
	}

	@Bean("transactionManager")
	@Primary
	public TransactionManager transactionManager(@Qualifier("dataSource") DataSource dataSource,
			EntityManagerFactory entityManagerFactory) {
		JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
		jpaTransactionManager.setDataSource(dataSource);
		jpaTransactionManager.setEntityManagerFactory(entityManagerFactory);
		return jpaTransactionManager;
	}

	@Bean
	public ConfigurableMultiTenantConnectionProvider configurableMultiTenantConnectionProvider(
			@Qualifier("dataSource") DataSource dataSource) {
		return new ConfigurableMultiTenantConnectionProvider(dataSource);
	}

	@Bean
	public TableSuffixResolver tableSuffixResolver() {
		return () -> "";
	}

}
