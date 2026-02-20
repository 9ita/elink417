package com.eactive.eai.authoutbound;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class OutboundOAuthCredentialVo {
	private String adapterGroupName;

	private String tokenIssuanceClass;

	private String grantType;

	private String url;

	private String clientId;

	private String clientSecret;

	private String scope;

	private String redirectUri;

	private int intervalSec;

	private String tokenSyncType;

	private String contentType;

	private String bodyJson;

	private String extraHeaders;

	private String basicAuthUseYn;

	private String reissueTokenErrorCodeKey;

	private String reissueTokenErrorCodeValues;

	private String reissueTokenErrorHttpStatusCode;

	private String useYn;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
}
