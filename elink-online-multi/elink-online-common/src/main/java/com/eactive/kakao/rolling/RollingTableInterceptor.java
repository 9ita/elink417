package com.eactive.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

public interface RollingTableInterceptor extends StatementInspector {

	@Override
	default String inspect(String sql) {
		return sql;
	}

}
