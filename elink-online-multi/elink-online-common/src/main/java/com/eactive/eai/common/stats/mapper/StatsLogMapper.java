package com.eactive.eai.common.stats.mapper;

import com.eactive.eai.common.stats.vo.WindowSnapshotRow;
import com.eactive.eai.data.entity.onl.logger.StatsLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 통계 집계 [ 버킷 - 엔티티 ] 매핑 매퍼
 * 2025-10-24 sim
 * 2025-11-04 sim logprcsno 삭제, 컬럼명 변경
 * 2025-11-10 sim 명칭 변경
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StatsLogMapper {

    @Mappings({
            // 복합키 매핑
            @Mapping(target = "id", expression = "java(new StatsLogId())"),
            @Mapping(target = "id.statcymd", source = "statcymd"),
            @Mapping(target = "id.hh", source = "hh"),
            @Mapping(target = "id.mm", source = "mm"),
            @Mapping(target = "id.eaibzwkdstcd", source = "eaibzwkdstcd"),
            @Mapping(target = "id.eaisvcname", source = "eaisvcname"),
            @Mapping(target = "id.psvbzwksysname", source = "psvbzwksysname"),
            @Mapping(target = "id.instid", source = "instid"),

            // 컬럼
            @Mapping(target = "smtrsmtnoitm", source = "smtrsmtnoitm"),
            @Mapping(target = "smerrnoitm", source = "smerrnoitm"),
            @Mapping(target = "smspnssumval", source = "smspnssumval"),
            @Mapping(target = "smspnsmaxval",
                    source = "smspnsmaxval",
                    qualifiedByName = "scale3"),
            @Mapping(target = "smspnsavgval",
                    source = "smspnsavgval",
                    qualifiedByName = "scale3")
    })
    StatsLog toEntity(WindowSnapshotRow r);

    List<StatsLog> toEntityList(List<WindowSnapshotRow> rows);

    // 반올림
    @Named("scale3")
    default BigDecimal scale(double v) {
        return BigDecimal.valueOf(v).setScale(3, RoundingMode.HALF_UP);
    }

}

