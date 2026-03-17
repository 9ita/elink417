package com.eactive.eai.rms.onl.dashboard.modern.dto;

import lombok.Data;

@Data
public class AlertMessageDTO {
    private String type;        // 메시지 유형(개발, 운영 등)
    private String instance;    // 인스턴스 ID
    private String timestamp;   // 발생 시간
    private String message;     // 메시지 내용
    private String severity;    // 심각도(error, warning, info)
}