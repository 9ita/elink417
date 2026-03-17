package com.eactive.eai.rms.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

// 2026.03.12 Hibernate 호환성: deploy 테이블 suffix 치환도 StatementInspector 계약으로 옮긴다.
public interface DeployTableInterceptor extends StatementInspector {

}
