package com.eactive.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

// Interceptor  --> StatementInspector, 2026.02.19
public interface RollingTableInterceptor extends StatementInspector {

	// onPrepareStatement --> inspect hibernate5 이후 변경, 2026.02.19
	@Override
	default String inspect(String sql) {
		return sql;
	}

}