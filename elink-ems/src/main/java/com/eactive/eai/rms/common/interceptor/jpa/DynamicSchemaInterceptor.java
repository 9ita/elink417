package com.eactive.eai.rms.common.interceptor.jpa;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;

// 2026.03.12 Hibernate 호환성: 제거된 Hibernate Interceptor 대신 StatementInspector로 스키마 치환을 유지한다.
public class DynamicSchemaInterceptor implements StatementInspector {

	@Override
	public String inspect(String sql) {
		String schema = DataSourceContextHolder.getDataSourceType().getSchema();
		return sql.replaceAll("#schema#", schema);
	}
}
