package com.eactive.eai.common.stats.vo;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;


/**
 * 10분 통계 집계용 GroupKey
 * - StatsRollup 리팩토링하면서 분리함.
 * 2025-12-01 sim
 */
@Getter
@EqualsAndHashCode
@ToString
public class GroupKey {
    public final String eaibzwkdstcd;
    public final String eaisvcname;
    public final String psvbzwksysname;
    public final String instid;

    public GroupKey(String eaibzwkdstcd, String eaisvcname, String psvbzwksysname, String instid) {
        this.eaibzwkdstcd = nn(eaibzwkdstcd);
        this.eaisvcname = nn(eaisvcname);
        this.psvbzwksysname = nn(psvbzwksysname);
        this.instid = nn(instid);
    }

    private static String nn(String s) {
        return (s == null) ? "" : s;
    }
}