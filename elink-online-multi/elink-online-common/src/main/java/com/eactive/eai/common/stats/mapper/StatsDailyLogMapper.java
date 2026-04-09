package com.eactive.eai.common.stats.mapper;

import com.eactive.eai.data.entity.onl.logger.StatsDailyLog;
import com.eactive.eai.common.logger.stats.vo.DailyKey;
import com.eactive.eai.common.logger.stats.vo.StatDailyLogInterface;
import org.mapstruct.*;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 1일 통계 집계 [ 5분 -> 1일 피벗 ] 매핑 매퍼
 * 2025-11-04 sim
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StatsDailyLogMapper {

    /**
     * 기본 필드 매핑은 MapStruct가 생성 (@Mapper)
     */
    @Mapping(target = "id.statcymd", source = "statcymd")
    @Mapping(target = "id.eaibzwkdstcd", source = "eaibzwkdstcd")
    @Mapping(target = "id.eaisvcname", source = "eaisvcname")
    @Mapping(target = "id.psvbzwksysname", source = "psvbzwksysname")
    StatsDailyLog toEntity(DailyKey key, @Context List<StatDailyLogInterface> hours);

    /**
     * 시간 슬롯(0~23) 필드 채우기: BeanWrapper로 동적 set
     */
    @AfterMapping
    default void fillHours(@MappingTarget StatsDailyLog target,
                           @Context List<StatDailyLogInterface> hours) {
        if (hours == null || hours.isEmpty()) return;

        BeanWrapper bw = PropertyAccessorFactory.forBeanPropertyAccess(target);

        for (StatDailyLogInterface r : hours) {
            int h = parseHour(r.getHh());
            String prefix = "s" + h + "hh"; // s0hh, s1hh, ... s23hh

            BigDecimal cnt = nz(r.getCnt());
            BigDecimal err = nz(r.getErr());
            BigDecimal sum = nz(r.getSumVal());
            BigDecimal max = nz(r.getMaxVal());
            BigDecimal avg = cnt.signum() == 0
                    ? BigDecimal.ZERO
                    : sum.divide(cnt, 3, RoundingMode.HALF_UP);

            bw.setPropertyValue(prefix + "trsmtnoitm", cnt);
            bw.setPropertyValue(prefix + "errnoitm", err);
            bw.setPropertyValue(prefix + "rspnsavgval", avg);
            bw.setPropertyValue(prefix + "rspnsmaxval", max);
            bw.setPropertyValue(prefix + "rspnssumval", sum);
        }
    }

    default BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    default int parseHour(String hh) {
        if (hh == null || hh.isEmpty()) return 0;
        int h = Integer.parseInt(hh);
        if (h < 0 || h > 23) throw new IllegalArgumentException("StatsDailyLogMapper] invalid hh: " + hh);
        return h;
    }
}

