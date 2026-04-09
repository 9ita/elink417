package com.eactive.eai.rms.data.config;

import java.util.Arrays;
import java.util.Properties;
import java.util.function.Predicate;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import com.eactive.eai.common.util.ApplicationContextProvider;
import org.hibernate.cache.jcache.ConfigSettings;
import javax.cache.CacheManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.eactive.eai.data.jpa.BaseRepositoryImpl;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.data.EMSDataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaAuditing(auditorAwareRef = "EMSAuditorAware")
@EnableJpaRepositories(entityManagerFactoryRef = "entityManagerFactoryForEMS", transactionManagerRef = "transactionManagerForEMS", basePackages = "com.eactive.eai", repositoryBaseClass = BaseRepositoryImpl.class, includeFilters = @Filter(classes = EMSDataSource.class))
public class EMSTenantConfiguration {

	@Value("inst.Name")
	private String instanceName;

	@Bean("entityManagerFactoryForEMS")
	public LocalContainerEntityManagerFactoryBean entityManagerFactoryForEMS(
			@Qualifier(DataSourceTypeManager.MONITORING) DataSource dataSource,
			@Qualifier("hibernateProperties") Properties hibernateProperties,
			@Qualifier("jCacheManager") CacheManager cacheManager) {

		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource);
		bean.setPackagesToScan("com.eactive.eai.data", "com.eactive.eai.rms.data");
		bean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		bean.setJpaProperties(hibernateProperties);
		bean.getJpaPropertyMap().put(ConfigSettings.CACHE_MANAGER, cacheManager);
		return bean;
	}

	@Bean("transactionManagerForEMS")
	public TransactionManager transactionManager(@Qualifier(DataSourceTypeManager.MONITORING) DataSource dataSource,
			@Qualifier("entityManagerFactoryForEMS") EntityManagerFactory entityManagerFactory) {
		JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
		jpaTransactionManager.setDataSource(dataSource);
		jpaTransactionManager.setEntityManagerFactory(entityManagerFactory);
		return jpaTransactionManager;
	}

}
