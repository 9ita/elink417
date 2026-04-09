package com.eactive.eai.rms.common.interceptor.jpa;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;

public class DynamicSchemaInterceptor implements StatementInspector {

    @Override
    public String inspect(String sql) {
        String schema = DataSourceContextHolder.getDataSourceType().getSchema();
        return sql.replaceAll("#schema#", schema);
    }
}
