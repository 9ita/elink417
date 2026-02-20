package com.eactive.eai.authserver.vo;

import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import lombok.Data;

@Data
public class ClientVO {
	private String clientId;
	private String allowedIps;
	private String cryptoKey;
	private RegisteredClient registeredClient;
	private String osidInstiNo; // for woori-ofep
	private String eaiBizCode; // for woori-ofep
}
