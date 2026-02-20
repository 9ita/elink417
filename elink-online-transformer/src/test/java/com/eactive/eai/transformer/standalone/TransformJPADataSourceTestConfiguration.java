package com.eactive.eai.transformer.standalone;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.TestPropertySource;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.data.jpa.BaseRepositoryImpl;
import com.eactive.eai.data.mapper.QualifiedMappers;
import com.eactive.eai.data.mapper.QualifiedMappersImpl;

@Configuration
@ComponentScan(basePackages = { "com.eactive.eai.transformer", "com.eactive.eai.common.property" })
@EntityScan({ "com.eactive.eai.data.entity.onl.property", "com.eactive.eai.data.entity.onl.transformer" })
@EnableJpaRepositories(basePackages = { "com.eactive.eai.transformer",
		"com.eactive.eai.common.property" }, repositoryBaseClass = BaseRepositoryImpl.class)
public class TransformJPADataSourceTestConfiguration {


    @Bean
    public DataSource dataSource() {
        com.zaxxer.hikari.HikariConfig config =  new com.zaxxer.hikari.HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://teddy-pc:5432/postgres");
        config.setUsername("fep");
        config.setPassword("elink");
        config.setDriverClassName("org.postgresql.Driver");
        config.setMaximumPoolSize(1);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(60_000);
        config.setMaxLifetime(1_800_000);
        return new com.zaxxer.hikari.HikariDataSource(config);
    }

}
