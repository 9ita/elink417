/*
 * Copyright 2022 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.eactive.eai.rms.data.config;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;

import lombok.extern.slf4j.Slf4j;
/**
@formatter:off
@startuml
class ConfigurableMultiTenantConnectionProvider [[java:com.eactive.eai.rms.data.config.ConfigurableMultiTenantConnectionProvider]] {
	-dataSource: DataSource
	+ConfigurableMultiTenantConnectionProvider(dataSource: DataSource)
	+getAnyConnection(): Connection
	+releaseAnyConnection(connection: Connection): void
	+getConnection(tenantIdentifier: String): Connection
	+changeSchema(connection: Connection, tenantIdentifier: String): Connection
	+releaseConnection(tenantIdentifier: String, connection: Connection): void
	+supportsAggressiveRelease(): boolean
	+isUnwrappableAs(aClass: Class): boolean
	+unwrap(aClass: Class<T>): T
}
interface MultiTenantConnectionProvider {
}
MultiTenantConnectionProvider <|.. ConfigurableMultiTenantConnectionProvider
@enduml
@formatter:on
 */
@Component
@Slf4j
public class ConfigurableMultiTenantConnectionProvider implements MultiTenantConnectionProvider<String> {

	private static final long serialVersionUID = 1L;

	private transient DataSource dataSource;

	@Autowired
	public ConfigurableMultiTenantConnectionProvider(DataSource dataSource) {
		this.dataSource = dataSource;
	}
	
	@Override
	public Connection getAnyConnection() throws SQLException {
		return dataSource.getConnection();
	}

	@Override
	public void releaseAnyConnection(Connection connection) throws SQLException {
		connection.close();
	}

	@Override
	public Connection getConnection(String tenantIdentifier) throws SQLException {
		// 2026.03.12 Hibernate 호환성: Hibernate 6 generic MultiTenantConnectionProvider 시그니처에 맞춘다.
		return changeSchema(dataSource.getConnection(), tenantIdentifier);
	}

	public Connection changeSchema(Connection connection, String tenantIdentifier) throws SQLException {
		// connection.setSchema() 를 이용하여 schema를 설정 하려 했으나 postgresql 에서는 대문자로 넣으면 에러가
		// 발생 한다. 에러가 발생 하지 않게 하려면 applicationContext-datasource.xml 에서 스키마명을 소문자로 변경
		// 한다.
		// 일단 schema 설정을 하지 않고 사용
		String schema = DataSourceTypeManager.getDataSourceType(tenantIdentifier).getSchema();
		// connection.setSchema(schema);
		log.debug("change schema : {} connection : {}", schema, connection);
		return connection;
	}

	@Override
	public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
		connection.close();
	}

	@Override
	public boolean supportsAggressiveRelease() {
		return false;
	}

	@Override
	public boolean isUnwrappableAs(@SuppressWarnings("rawtypes") Class aClass) {
		return false;
	}

	@Override
	public <T> T unwrap(Class<T> aClass) {
		throw new UnsupportedOperationException("Can't unwrap this.");
	}

}
