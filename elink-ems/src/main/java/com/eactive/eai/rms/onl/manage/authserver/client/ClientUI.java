package com.eactive.eai.rms.onl.manage.authserver.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ClientUI {

	@JsonProperty("CLIENTID")
	private String clientId;

	@JsonProperty("ACCESSTOKENVALIDITYSECONDS")
	private String accessTokenValiditySeconds;

	@JsonProperty("ALLOWEDIPS")
	private String allowedIps;

	@JsonProperty("AUTHORITIES")
	private String authorities;

	@JsonProperty("AUTOAPPROVE")
	private String autoApprove;

	@JsonProperty("CLIENTNAME")
	private String clientName;

	@JsonProperty("CLIENTSECRET")
	private String clientSecret;

	@JsonProperty("GRANTTYPES")
	private String grantTypes;

	@JsonProperty("MODIFIEDBY")
	private String modifiedBy;

	@JsonProperty("MODIFIEDON")
	private String modifiedOn;

	@JsonProperty("REDIRECTURI")
	private String redirectUri;

	@JsonProperty("REFRESHTOKENVALIDITYSECONDS")
	private String refreshTokenValiditySeconds;

	@JsonProperty("RESOURCEIDS")
	private String resourceIds;

	@JsonProperty("SCOPE")
	private String scope;

	@JsonProperty("SECURITYKEY")
	private String securityKey;

	@JsonProperty("EAIBZWKDSTCD")
	private String eaibzwkdstcd;

	@JsonProperty("OSIDINSTINO")
	private String osidinstino;
}
