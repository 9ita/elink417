package com.eactive.eai.rms.onl.dashboard.modern.dto;

import lombok.Data;

/**
 * 어댑터 상태 정보 DTO
 * 시스템 내 어댑터의 상태 정보를 전달하기 위한 데이터 객체입니다.
 */
@Data
public class AdapterStatusDTO {
    private String serverName;      // 서버 이름
    private String instanceId;      // 인스턴스 ID
    private String adapterType;     // 어댑터 유형(Socket, HTTP)
    private String status;          // 상태(normal, warning, error, inactive)
    private int totalCount;         // 전체 수
    private int runningCount;       // 실행 중인 수
    private int stopCount;          // 정지된 수
}