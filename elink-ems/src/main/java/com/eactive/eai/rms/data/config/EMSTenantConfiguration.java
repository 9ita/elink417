package com.eactive.eai.rms.data.config;

import java.util.Properties;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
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
@EnableJpaRepositories(
		entityManagerFactoryRef = "entityManagerFactoryForEMS",
		transactionManagerRef = "transactionManagerForEMS",
		basePackages = "com.eactive.eai",
		repositoryBaseClass = BaseRepositoryImpl.class,
		includeFilters = @Filter(classes = EMSDataSource.class))
public class EMSTenantConfiguration {

	@Bean("entityManagerFactoryForEMS")
	public LocalContainerEntityManagerFactoryBean entityManagerFactoryForEMS(
			@Qualifier(DataSourceTypeManager.MONITORING) DataSource dataSource,
			@Qualifier("hibernateProperties") Properties hibernateProperties) {

		// 2026.03.12 Hibernate 호환성: EMS 전용 EntityManagerFactory도 Hibernate 6 설정 집합을 그대로 공유한다.
		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource);
		bean.setPackagesToScan("com.eactive.eai.data", "com.eactive.eai.rms.data");
		bean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		// 2026.03.13 Hibernate 호환성: 서버 기동 우선을 위해 Hibernate 2차 캐시를 끈 기본 속성만 그대로 사용한다.
		bean.setJpaProperties(hibernateProperties);
		return bean;
	}

	@Bean("transactionManagerForEMS")
	public TransactionManager transactionManager(
			@Qualifier(DataSourceTypeManager.MONITORING) DataSource dataSource,
			@Qualifier("entityManagerFactoryForEMS") EntityManagerFactory entityManagerFactory) {
		// 2026.03.12 Jakarta 마이그레이션: EMS 트랜잭션 매니저도 jakarta.persistence 타입에 맞춘다.
		JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
		jpaTransactionManager.setDataSource(dataSource);
		jpaTransactionManager.setEntityManagerFactory(entityManagerFactory);
		return jpaTransactionManager;
	}
}
