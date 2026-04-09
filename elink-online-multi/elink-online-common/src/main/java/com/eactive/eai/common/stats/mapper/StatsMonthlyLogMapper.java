package com.eactive.eai.common.stats.mapper;

import com.eactive.eai.common.logger.stats.vo.MonthlyKey;
import com.eactive.eai.common.logger.stats.vo.StatMonthlyLogInterface;
import com.eactive.eai.data.entity.onl.logger.StatsMonthlyLog;
import org.mapstruct.*;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 월간 통계 집계 [ 일별 -> 1개월 피벗 ] 매핑 매퍼
 * 2025-11-20 sim
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StatsMonthlyLogMapper {

    @Mapping(target = "id.statcym", source = "statcym")
    @Mapping(target = "id.eaibzwkdstcd", source = "eaibzwkdstcd")
    @Mapping(target = "id.eaisvcname", source = "eaisvcname")
    @Mapping(target = "id.psvbzwksysname", source = "psvbzwksysname")
    StatsMonthlyLog toEntity(MonthlyKey key, @Context List<StatMonthlyLogInterface> days);

    /**
     * 일자 컬럼 동적 매핑
     */
    @AfterMapping
    default void fillDays(@MappingTarget StatsMonthlyLog target,
                          @Context List<StatMonthlyLogInterface> days) {
        if (days == null || days.isEmpty()) return;

        BeanWrapper bw = PropertyAccessorFactory.forBeanPropertyAccess(target);

        for (StatMonthlyLogInterface r : days) {
            int day = parseDay(r.getDd());
            String prefix = "s" + day + "dd";

            BigDecimal cnt = nz(r.getCnt());
            BigDecimal err = nz(r.getErr());
            BigDecimal sum = nz(r.getSumVal());
            BigDecimal avg = cnt.signum() == 0
                    ? BigDecimal.ZERO
                    : sum.divide(cnt, 3, RoundingMode.HALF_UP);

            // 피벗컬럼명 동적 매핑
            bw.setPropertyValue(prefix + "trsmtnoitm", cnt);
            bw.setPropertyValue(prefix + "errnoitm", err);
            bw.setPropertyValue(prefix + "rspnsavgval", avg);
            bw.setPropertyValue(prefix + "rspnssumval", sum);
        }
    }

    default BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    default int parseDay(String dd) {
        if (dd == null || dd.isEmpty()) return 1;
        int d = Integer.parseInt(dd);
        if (d < 1 || d > 31) {
            throw new IllegalArgumentException("StatsMonthlyLogMapper] invalid dd: " + dd);
        }
        return d;
    }
}
