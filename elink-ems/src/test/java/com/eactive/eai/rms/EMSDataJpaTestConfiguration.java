package com.eactive.eai.rms;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@Configuration
public class EMSDataJpaTestConfiguration {

	@Bean({ "entityManagerFactoryForEMS" })
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder builder,
			DataSource dataSource) {

		Map<String, Object> properties = new HashMap<>();
		properties.put("hibernate.hbm2ddl.auto", "create-drop");
		properties.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
		return builder
				.dataSource(dataSource)
				.packages("com.eactive.eai.rms.data.entity.man.audit")
				.persistenceUnit("entityManagerFactoryForEMS")
				.properties(properties)
				.build();
	}

	@Bean
	public DataSource dataSource() {
		return DataSourceBuilder
				.create()
				.url("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
				.driverClassName("org.h2.Driver")
				.username("sa")
				.password("")
				.build();
	}
}
