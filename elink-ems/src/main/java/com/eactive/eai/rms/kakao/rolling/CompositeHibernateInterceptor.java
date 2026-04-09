package com.eactive.eai.rms.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

public interface CompositeHibernateInterceptor extends StatementInspector {

	void addInspector(StatementInspector inspector);

	String inspect(String s);

}
