package com.eactive.eai.data.entity.onl.authoutbound;

import com.eactive.eai.data.entity.AbstractEntity;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@SuppressWarnings("serial")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@Entity
@Table(name = "outbound_oauth_credential")
public class OutboundOAuthCredential extends AbstractEntity<String> {
    @Id
    @Column(name = "adapter_group_name", unique = true, nullable = false)
    @Comment("대상 어댑터 그룹 명")
    private String adapterGroupName;

    @Column(name = "token_issuance_class", nullable = false)
    @Comment("토큰 발급 요청 구현 Class")
    private String tokenIssuanceClass;
    
    @Column(name = "grant_type", nullable = false)
    @Comment("인증 방식. 현재 \"client_credentials\"만 사용")
    private String grantType;

    @Column(name = "url", nullable = false)
    @Comment("토큰 발급 거래 URL")
    private String url;

    @Column(name = "client_id", nullable = false)
    @Comment("클라이언트 ID. OAuth 인증 시 사용")
    private String clientId;

    @Column(name = "client_secret", length = 1000, nullable = false)
    @Comment("클라이언트 시크릿. OAuth 인증 시 사용")
    private String clientSecret;

    @Column(name = "scope", length = 1000)
    @Comment("요청 범위. 특정 API 접근 권한을 제어")
    private String scope;

    @Column(name = "redirect_uri")
    @Comment("리다이렉션 URI. OAuth 인증 후 리디렉션되는 URI. 사용하지 않을 경우 NULL 처리")
    private String redirectUri;

    @Column(name = "interval_sec")
    @Comment("갱신주기 (단위:초, 기본값:86400)")
    private int intervalSec;

    @Column(name = "token_sync_type", length = 20)
    @Comment("토큰 공유 타입. (local:Local Cache, cluster:Cluster Cache, db:DB)")
    private String tokenSyncType;
    
    @Column(name = "content_type", length = 100)
    @Comment("Http Header Content-Type.")
    private String contentType;
    
    @Column(name = "body_json", length = 2000)
    @Comment("Body 직접 입력 데이터.")
    private String bodyJson;
    
    @Column(name = "extra_headers", length = 1000)
    @Comment("Http 추가 Header 정보.")
    private String extraHeaders;
    
    @Column(name = "basic_auth_use_yn", length = 1)
    @Comment("BasicAuth 사용여부. (Y:사용, N:미사용)")
    private String basicAuthUseYn;
    
    @Column(name = "reissue_token_error_code_key", length = 100)
    @Comment("토큰 재발급 조건 확인용 Key")
    private String reissueTokenErrorCodeKey;
    
    @Column(name = "reissue_token_error_code_values", length = 100)
    @Comment("토큰 재발급 조건 확인용 Value")
    private String reissueTokenErrorCodeValues;
    
    @Column(name = "reissue_token_error_http_status_code", length = 10)
    @Comment("토큰 재발급 조건 Http Status Code")
    private String reissueTokenErrorHttpStatusCode;
    
    @Column(name = "use_yn", length = 1, nullable = false)
    @Comment("사용 여부. (Y:사용, N:미사용)")
    private String useYn;

    @Column(name = "created_at")
    @Comment("생성 날짜와 시간. 레코드가 생성된 시간")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Comment("최종 업데이트 날짜와 시간. 레코드가 마지막으로 업데이트된 시간")
    private LocalDateTime updatedAt;

    @Override
    public @NonNull String getId() {
        return adapterGroupName;
    }
}
