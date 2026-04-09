package com.eactive.eai.common.stats.mapper;

import com.eactive.eai.common.logger.stats.vo.StatYearlyLogInterface;
import com.eactive.eai.common.logger.stats.vo.YearlyKey;
import com.eactive.eai.data.entity.onl.logger.StatsYearlyLog;
import org.mapstruct.*;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 연간 통계 집계 [ 월별 -> 1년 피벗 ] 매핑 매퍼
 * 2025-11-27 sim
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StatsYearlyLogMapper {

    @Mapping(target = "id.statcy", source = "statcy")
    @Mapping(target = "id.eaibzwkdstcd", source = "eaibzwkdstcd")
    @Mapping(target = "id.eaisvcname", source = "eaisvcname")
    @Mapping(target = "id.psvbzwksysname", source = "psvbzwksysname")
    StatsYearlyLog toEntity(YearlyKey key, @Context List<StatYearlyLogInterface> months);

    /**
     * 월 컬럼 동적 매핑
     */
    @AfterMapping
    default void fillMonths(@MappingTarget StatsYearlyLog target,
                            @Context List<StatYearlyLogInterface> months) {
        if (months == null || months.isEmpty()) return;

        BeanWrapper bw = PropertyAccessorFactory.forBeanPropertyAccess(target);

        for (StatYearlyLogInterface r : months) {
            int month = parseMonth(r.getMm());
            String prefix = "s" + month + "mn";

            BigDecimal cnt = nz(r.getCnt());
            BigDecimal err = nz(r.getErr());
            BigDecimal sum = nz(r.getSumVal());
            BigDecimal avg = cnt.signum() == 0
                    ? BigDecimal.ZERO
                    : sum.divide(cnt, 3, RoundingMode.HALF_UP);

            // 피벗컬럼명 동적 매핑 (tseaist04 구조 기준)
            bw.setPropertyValue(prefix + "trsmtnoitm", cnt);
            bw.setPropertyValue(prefix + "errnoitm", err);
            bw.setPropertyValue(prefix + "rspnsavgval", avg);
        }
    }

    default BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    default int parseMonth(String mm) {
        if (mm == null || mm.isEmpty()) return 1;
        int m = Integer.parseInt(mm);
        if (m < 1 || m > 12) {
            throw new IllegalArgumentException("StatsYearlyLogMapper] invalid mm: " + mm);
        }
        return m;
    }
}
