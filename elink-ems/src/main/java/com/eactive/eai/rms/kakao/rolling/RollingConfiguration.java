package com.eactive.eai.rms.kakao.rolling;

import java.util.Properties;

import javax.sql.DataSource;

import org.hibernate.cfg.JdbcSettings;
import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import com.eactive.eai.data.jpa.BaseRepositoryImpl;
import com.eactive.eai.rms.data.config.ConfigurableMultiTenantConnectionProvider;
import com.eactive.kakao.rolling.RollingTableInterceptor;
import com.eactive.kakao.rolling.TableSuffixResolver;
import com.eactive.kakao.rolling.impl.RollingTableInterceptorImpl;

@Profile("rolling")
@Configuration
@ComponentScan("com.eactive.kakao.rolling")
@EnableJpaRepositories(basePackages = { "com.eactive.kakao.rolling" }, repositoryBaseClass = BaseRepositoryImpl.class)
public class RollingConfiguration {

	@Bean
	public RollingTableInterceptor rollingTableInterceptor() {
		return new RollingTableInterceptorImpl();
	}

	@Bean
	public DeployTableInterceptor deployTableInterceptor() {
		return new DeployTableInterceptorImpl();
	}

	@Bean
	public CompositeHibernateInterceptor compositeHibernateInterceptor(
			RollingTableInterceptor rollingTableInterceptor,
			DeployTableInterceptor deployTableInterceptor) {
		// 2026.03.12 Hibernate 호환성: 예전 Interceptor 체인을 StatementInspector 체인으로 교체한다.
		CompositeHibernateInterceptor compositeHibernateInterceptor = new CompositeHibernateInterceptorImpl();
		compositeHibernateInterceptor.addInterceptor(rollingTableInterceptor);
		compositeHibernateInterceptor.addInterceptor(deployTableInterceptor);
		return compositeHibernateInterceptor;
	}

	@Bean
	public TableSuffixResolver tableSuffixResolver() {
		return new EMSTableSuffixResolverImpl();
	}

	@Bean("entityManagerFactory")
	@Primary
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(
			// 2026.03.13 Spring 호환성: rolling profile도 라우팅용 dataSource 빈을 명시적으로 사용한다.
			@Qualifier("dataSource") DataSource dataSource,
			@Qualifier("hibernateProperties") Properties hibernateProperties,
			ConfigurableMultiTenantConnectionProvider configurableMultiTenantConnectionProvider,
			CurrentTenantIdentifierResolver tenantIdentifierResolver,
			CompositeHibernateInterceptor compositeHibernateInterceptor) {
		// 2026.03.12 Hibernate 호환성: Rolling 프로필에서도 Hibernate 6 멀티테넌시와 SQL inspector를 함께 등록한다.
		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource);
		bean.setPackagesToScan("com.eactive.eai.data", "com.eactive.eai.rms.data", "com.eactive.kakao.rolling");
		bean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
		// 2026.03.13 Hibernate 호환성: rolling profile도 Hibernate 2차 캐시 없이 동작하도록 기본 속성만 사용한다.
		bean.setJpaProperties(hibernateProperties);
		bean.getJpaPropertyMap().put(
				MultiTenancySettings.MULTI_TENANT_CONNECTION_PROVIDER,
				configurableMultiTenantConnectionProvider);
		bean.getJpaPropertyMap().put(
				MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER,
				tenantIdentifierResolver);
		bean.getJpaPropertyMap().put(JdbcSettings.STATEMENT_INSPECTOR, compositeHibernateInterceptor);
		return bean;
	}
}
