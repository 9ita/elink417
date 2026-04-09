package com.eactive.eai.rms.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

public interface DeployTableInterceptor extends StatementInspector {

	String inspect(String s);

}