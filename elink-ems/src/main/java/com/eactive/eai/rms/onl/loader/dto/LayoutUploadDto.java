package com.eactive.eai.rms.onl.loader.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Layout XML 데이터를 담는 DTO
 */
@Data
public class LayoutUploadDto {

    private String loutname;
    private String loutptrnname;
    private String loutdesc;
    private String eaibzwkdstcd;
    private String uapplname;
    private String sysintfacname;
    private String author;
    private String eaisevrdstcd;
    private String modfimgtstusdstcd;
    private String useyn;
    private String verinfo;
    private LocalDateTime lastamndhms;

    private List<LayoutItemDto> items;

    @Data
    public static class LayoutItemDto {
        private String loutitemname;
        private Integer loutitemserno;
        private Integer loutitemidname;
        private Integer parntloutitemidname;
        private String loutitemdesc;
        private Integer loutitemnodeptrnidname;
        private Integer loutitemptrnidname;
        private String loutitempathname;
        private Integer loutitemlencnt;
        private String loutitemrefinfo;
        private String loutitemrefinfo2;
        private String loutitemoccurptrndstcd;
        private Integer loutitemmaxoccurnoitm;
        private Integer loutitemminoccurnoitm;
        private String loutitembascval;
        private String loutitemmskyn;
        private Integer loutdptcnt;
    }
}
