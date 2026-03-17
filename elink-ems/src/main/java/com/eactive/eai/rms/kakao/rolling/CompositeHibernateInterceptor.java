package com.eactive.eai.rms.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

// 2026.03.12 Hibernate 호환성: 기존 rolling/deploy SQL 가로채기를 StatementInspector 체인으로 통합한다.
public interface CompositeHibernateInterceptor extends StatementInspector {

	void addInterceptor(StatementInspector interceptor);

}
