package com.eactive.eai.rms.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.ArrayList;
import java.util.List;

// 2026.03.12 Hibernate 호환성: Hibernate 6에서 여러 SQL inspector를 순차 적용하기 위한 구현체다.
public class CompositeHibernateInterceptorImpl implements CompositeHibernateInterceptor {

    private final List<StatementInspector> interceptors = new ArrayList<>();

    public void addInterceptor(StatementInspector interceptor) {
        interceptors.add(interceptor);
    }

    @Override
    public String inspect(String sql) {
        // 2026.03.12 Hibernate 호환성: rolling suffix와 deploy suffix 치환을 기존 순서대로 적용한다.
        return interceptors.stream()
                .reduce(sql,
                        (currentSql, interceptor) -> interceptor.inspect(currentSql),
                        (sql1, sql2) -> sql2);

    }

}
