package com.eactive.eai.authoutbound;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class OutboundTokenIssuanceHistoryVo {
	private Integer id;

	private String adapterGroupName;

	private String clientId;

	private String grantType;

	private String requestScope;

	private String tokenSyncType;

	private String instName;

	private String requestedBy;

	private String accessToken;

	private String tokenType;

	private String expiration;

	private String scope;

	private String httpStatus;

	private String errorMessage;

	private LocalDateTime issuedAt;
}
