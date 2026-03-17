package com.eactive.eai.rms.kakao.datasource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 일반적으로 어플리케이션 용으로 발급되는 Database 계정(EAIAPP계정 등...)의 경우에
 * Truncate 를 사용할 수 있는 권한이 없어서 Truncate를 사용할 수 있는 계정을 추가로 발급받고
 * 필요한 로직에서만 DataSource Switch 할 수 있도록 함.
 * 2024. 12. 18. kakaobank-card / sunwook
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface UseTruncateDataSource {

}
