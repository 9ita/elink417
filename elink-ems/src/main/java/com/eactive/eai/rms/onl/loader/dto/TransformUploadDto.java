package com.eactive.eai.rms.onl.loader.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Transform XML 데이터를 담는 DTO
 */
@Data
public class TransformUploadDto {

    private String cnvsnname;
    private String cnvsndesc;
    private LocalDateTime lastamndhms;
    private String author;
    private String eaisevrdstcd;
    private String modfimgtstusdstcd;
    private String useyn;
    private String verinfo;

    private List<TransformItemDto> items;

    @Data
    public static class TransformItemDto {
        private String cnvsnrsultitempathname;
        private String cnvsncmdname;
        private String cnvsnitembascval;
        private Integer cnvsnitemserno;
    }
}
