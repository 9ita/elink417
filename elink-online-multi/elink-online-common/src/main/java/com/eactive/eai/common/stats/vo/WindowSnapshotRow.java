package com.eactive.eai.common.stats.vo;

import lombok.Builder;
import lombok.ToString;


/**
 * 10분 통계 집계용 WindowSnapshot
 * - Entity 변환을 위한 스냅샷 VO
 * 2025-12-01 sim
 */
@ToString
@Builder
public class WindowSnapshotRow {

    public String statcymd;
    public String hh;
    public String mm;
    public String eaibzwkdstcd;
    public String eaisvcname;
    public String psvbzwksysname;
    public String instid;

    public long smtrsmtnoitm;
    public long smerrnoitm;
    public long smspnssumval;
    public double smspnsmaxval;
    public double smspnsavgval;

}