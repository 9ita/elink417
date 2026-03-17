package com.eactive.eai.rms.onl.dashboard.modern.dto;

import lombok.Data;

/**
 * 기관 연결 상태 모니터링을 위한 DTO
 */
@Data
public class InstitutionStatusDTO {

    /**
     * 기관 코드
     */
    private String institutionCode;

    /**
     * 기관명
     */
    private String institutionName;

    /**
     * 담당자명
     */
    private String contactPerson;

    /**
     * 담당자 연락처
     */
    private String contactNumber;

    /**
     * 정상 어댑터 수
     */
    private int normalAdapterCount;

    /**
     * 오류 어댑터 수
     */
    private int errorAdapterCount;

    /**
     * 회선 상태 (NORMAL, WARN, ERROR)
     */
    private String lineStatus;
}