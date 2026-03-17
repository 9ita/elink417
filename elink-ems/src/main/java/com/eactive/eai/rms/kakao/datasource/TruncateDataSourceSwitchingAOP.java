package com.eactive.eai.rms.kakao.datasource;

import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 일반적으로 어플리케이션 용으로 발급되는 Database 계정(EAIAPP계정 등...)의 경우에
 * Truncate 를 사용할 수 있는 권한이 없어서 Truncate를 사용할 수 있는 계정을 추가로 발급받고
 * 필요한 로직에서만 DataSource Switch 할 수 있도록 함.
 * 2024. 12. 18. kakaobank-card / sunwook
 */
@Slf4j
@Aspect
@Component
@Order(1) // 선언적 tx(@Transactional)보다 우선되도록 처리
public class TruncateDataSourceSwitchingAOP {

    @Around("@annotation(UseTruncateDataSource)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        DataSourceType currentDataSourceType = DataSourceContextHolder.getDataSourceType();
        if (currentDataSourceType.getName().endsWith("DEP")) {
            log.debug("DataSource already switched");
            return joinPoint.proceed();
        }
        DataSourceType canTruncateDataSource = DataSourceTypeManager.getDataSourceType(currentDataSourceType.getName() + "DEP");
        if (canTruncateDataSource == null) {
            log.warn("WARNING! TruncateDataSource 를 적용하지 못했습니다. {} 이름의 DataSourceBean 이 없습니다.", currentDataSourceType.getName() + "DEP");
        } else {
            log.info("Switch DataSourceType to TruncateDataSource: {}", currentDataSourceType.getName() + "DEP");
            DataSourceContextHolder.setDataSourceType(canTruncateDataSource);
        }
        return joinPoint.proceed();
    }

}
