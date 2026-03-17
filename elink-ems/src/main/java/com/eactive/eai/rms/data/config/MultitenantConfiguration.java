package com.eactive.eai.rms.data.config;

import java.util.Properties;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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

@Configuration
@EnableScheduling
@EnableTransactionManagement
@EnableJpaAuditing(auditorAwareRef = "EMSAuditorAware")
@EnableJpaRepositories(
		entityManagerFactoryRef = "entityManagerFactory",
		transactionManagerRef = "transactionManager",
		basePackages = { "com.eactive.eai" },
		repositoryBaseClass = BaseRepositoryImpl.class,
		excludeFilters = { @Filter(classes = EMSDataSource.class) })
public class MultitenantConfiguration {

	@Bean("entityManagerFactory")
	@Primary
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(
			// 2026.03.13 Spring 호환성: 다수 DataSource 후보 중 멀티테넌시 JPA는 라우팅용 dataSource 빈을 명시적으로 사용한다.
			@Qualifier("dataSource") DataSource dataSource,
			@Qualifier("hibernateProperties") Properties hibernateProperties,
			CurrentTenantIdentifierResolver currentTenantIdentifierResolver,
			ConfigurableMultiTenantConnectionProvider configurableMultiTenantConnectionProvider) {

		// 2026.03.12 Hibernate 호환성: EntityManagerFactory 구성은 유지하되 Hibernate 6 멀티테넌시 키로 바꾼다.
		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource);
		bean.setPackagesToScan("com.eactive.eai.data", "com.eactive.eai.rms.data");
		bean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		// 2026.03.13 Hibernate 호환성: 기동 안정성을 위해 Hibernate 2차 캐시 없이 멀티테넌시 설정만 유지한다.
		bean.setJpaProperties(hibernateProperties);
		bean.getJpaPropertyMap().put(
				MultiTenancySettings.MULTI_TENANT_CONNECTION_PROVIDER,
				configurableMultiTenantConnectionProvider);
		bean.getJpaPropertyMap().put(
				MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER,
				currentTenantIdentifierResolver);
		return bean;
	}

	@Bean("transactionManager")
	@Primary
	public TransactionManager transactionManager(
			// 2026.03.13 Spring 호환성: transactionManager도 동일한 라우팅 dataSource를 사용하도록 qualifier를 고정한다.
			@Qualifier("dataSource") DataSource dataSource,
			EntityManagerFactory entityManagerFactory) {
		// 2026.03.12 Jakarta 마이그레이션: javax.persistence 대신 jakarta.persistence EntityManagerFactory를 사용한다.
		JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
		jpaTransactionManager.setDataSource(dataSource);
		jpaTransactionManager.setEntityManagerFactory(entityManagerFactory);
		return jpaTransactionManager;
	}

	@Bean
	public ConfigurableMultiTenantConnectionProvider configurableMultiTenantConnectionProvider(
			// 2026.03.13 Spring 호환성: 멀티테넌트 커넥션 프로바이더도 라우팅 dataSource만 주입받도록 명시한다.
			@Qualifier("dataSource") DataSource dataSource) {
		return new ConfigurableMultiTenantConnectionProvider(dataSource);
	}

	@Bean
	public TableSuffixResolver tableSuffixResolver() {
		return () -> "";
	}
}
