package com.eactive.eai.authoutbound;

import lombok.Data;
import org.hibernate.annotations.Comment;

import jakarta.persistence.Column;
import java.time.LocalDateTime;

@Data
public class OutboundOAuthCredentialVo {
    private String adapterGroupName;

    private String grantType;

    private String url;

    private String clientId;

    private String clientSecret;

    private String scope;

    private String redirectUri;

    private int intervalSec;

    private String useYn;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
