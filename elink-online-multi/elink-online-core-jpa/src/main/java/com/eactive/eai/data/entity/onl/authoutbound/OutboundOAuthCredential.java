package com.eactive.eai.data.entity.onl.authoutbound;

import com.eactive.eai.data.entity.AbstractEntity;
import lombok.Data;
import lombok.NonNull;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Data
@Entity
@Table(name = "outbound_oauth_credential")
public class OutboundOAuthCredential extends AbstractEntity<String> {
    @Id
    @Column(name = "adapter_group_name", unique = true, nullable = false)
    @Comment("대상 어댑터 그룹 명")
    private String adapterGroupName;

    @Column(name = "grant_type", nullable = false)
    @Comment("인증 방식. 현재 \"client_credentials\"만 사용")
    private String grantType;

    @Column(name = "url", nullable = false)
    @Comment("토큰 발급 거래 URL")
    private String url;

    @Column(name = "client_id", nullable = false)
    @Comment("클라이언트 ID. OAuth 인증 시 사용")
    private String clientId;

    @Column(name = "client_secret", nullable = false)
    @Comment("클라이언트 시크릿. OAuth 인증 시 사용")
    private String clientSecret;

    @Column(name = "scope")
    @Comment("요청 범위. 특정 API 접근 권한을 제어")
    private String scope;

    @Column(name = "redirect_uri")
    @Comment("리다이렉션 URI. OAuth 인증 후 리디렉션되는 URI. 사용하지 않을 경우 NULL 처리")
    private String redirectUri;

    @Column(name = "interval_sec")
    @Comment("갱신주기 (단위:초, 기본값:86400)")
    private int intervalSec;

    @Column(name = "use_yn", nullable = false)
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
