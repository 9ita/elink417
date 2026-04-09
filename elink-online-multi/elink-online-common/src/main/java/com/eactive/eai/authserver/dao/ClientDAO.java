package com.eactive.eai.authserver.dao;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.ConfigurationSettingNames;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.eactive.eai.authserver.vo.ClientVO;
import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.entity.onl.authserver.ClientEntity;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@Transactional
public class ClientDAO extends BaseDAO {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	private ClientLoader clientService;

	public Map<String, ClientVO> loadClientDetails() throws DAOException {
		try {
			Stream<ClientEntity> clientEntities = clientService.loadAll();
			Map<String, ClientVO> clientDetailsMap = new HashMap<>();

			clientEntities.forEach(clientEntity -> {
				ClientVO clientVO = createClientVO(clientEntity);
				clientDetailsMap.put(clientEntity.getClientid(), clientVO);
			});
			return clientDetailsMap;

		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAIAUC001"));
		}
	}

	public ClientVO getClientById(String clientId) throws DAOException {
		try {
			Optional<ClientEntity> clientEntityOptional = clientService.findById(clientId);
			ClientEntity clientEntity = clientEntityOptional
					.orElseThrow(() -> new DAOException("ClientEntity not found for clientId: " + clientId));

			return createClientVO(clientEntity);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAIAUC001"));
		}
	}

	private ClientVO createClientVO(ClientEntity clientEntity) {
		ClientVO clientVO = new ClientVO();
		clientVO.setClientId(clientEntity.getClientid());
		clientVO.setAllowedIps(clientEntity.getAllowedips());
		clientVO.setCryptoKey(clientEntity.getCryptokey());
		clientVO.setOsidInstiNo(clientEntity.getOsidinstino());
		clientVO.setEaiBizCode(clientEntity.getEaibzwkdstcd());
		clientVO.setRegisteredClient(toObject(clientEntity, this.objectMapper));
		return clientVO;
	}

	public static RegisteredClient toObject(ClientEntity client, ObjectMapper objectMapper) {
		Set<String> clientAuthenticationMethods = StringUtils
				.commaDelimitedListToSet(client.getClientauthenticationmethods());
		Set<String> authorizationGrantTypes = StringUtils.commaDelimitedListToSet(client.getAuthorizationgranttypes());
		Set<String> redirectUris = StringUtils.commaDelimitedListToSet(client.getRedirecturis());
		Set<String> clientScopes = StringUtils.commaDelimitedListToSet(client.getScopes());

		RegisteredClient.Builder builder = RegisteredClient.withId(client.getId())
				.clientId(client.getClientid())
				.clientIdIssuedAt(client.getClientidissuedat())
				.clientSecret(normalizeClientSecret(client.getClientsecret()))
				.clientSecretExpiresAt(client.getClientsecretexpiresat())
				.clientName(client.getClientname())
				.clientAuthenticationMethods(authenticationMethods -> clientAuthenticationMethods
						.forEach(authenticationMethod -> authenticationMethods
								.add(resolveClientAuthenticationMethod(authenticationMethod))))
				.authorizationGrantTypes((grantTypes) -> authorizationGrantTypes
						.forEach(grantType -> grantTypes.add(resolveAuthorizationGrantType(grantType))))
				.redirectUris((uris) -> uris.addAll(redirectUris))
				.scopes((scopes) -> scopes.addAll(clientScopes));

		Map<String, Object> clientSettingsMap = parseMap(client.getClientsettings(), objectMapper);
		ClientSettings.Builder cBuilder = ClientSettings.builder();
		Boolean requireAuthorizationConsent = (Boolean) clientSettingsMap
				.get(ConfigurationSettingNames.Client.REQUIRE_AUTHORIZATION_CONSENT);
		if (requireAuthorizationConsent != null) {
			cBuilder.requireAuthorizationConsent(requireAuthorizationConsent.booleanValue());
		}

		Boolean requireProofKey = (Boolean) clientSettingsMap.get(ConfigurationSettingNames.Client.REQUIRE_PROOF_KEY);
		if (requireProofKey != null) {
			cBuilder.requireProofKey(requireProofKey.booleanValue());
		}

		cBuilder.requireProofKey(false).requireAuthorizationConsent(false);
		builder.clientSettings(cBuilder.build());

		Map<String, Object> tokenSettingsMap = parseMap(client.getTokensettings(), objectMapper);
		TokenSettings.Builder tBuilder = TokenSettings.builder();
		tBuilder.accessTokenFormat(new OAuth2TokenFormat("self-contained"));
		tBuilder.idTokenSignatureAlgorithm(SignatureAlgorithm.RS256);

		Integer authCodeTineToLive = (Integer) tokenSettingsMap
				.get(ConfigurationSettingNames.Token.AUTHORIZATION_CODE_TIME_TO_LIVE);
		if (authCodeTineToLive != null && authCodeTineToLive.intValue() > 0) {
			tBuilder.authorizationCodeTimeToLive(Duration.ofSeconds(authCodeTineToLive.intValue()));
		}

		Integer accessTokenTineToLive = (Integer) tokenSettingsMap
				.get(ConfigurationSettingNames.Token.ACCESS_TOKEN_TIME_TO_LIVE);
		if (accessTokenTineToLive != null && accessTokenTineToLive.intValue() > 0) {
			tBuilder.accessTokenTimeToLive(Duration.ofSeconds(accessTokenTineToLive.intValue()));
		}

		Integer refreshTokenTineToLive = (Integer) tokenSettingsMap
				.get(ConfigurationSettingNames.Token.REFRESH_TOKEN_TIME_TO_LIVE);
		if (refreshTokenTineToLive != null && refreshTokenTineToLive.intValue() > 0) {
			tBuilder.refreshTokenTimeToLive(Duration.ofSeconds(refreshTokenTineToLive.intValue()));
		}

		Boolean reuseRefreshToken = (Boolean) tokenSettingsMap
				.get(ConfigurationSettingNames.Token.REUSE_REFRESH_TOKENS);
		if (reuseRefreshToken != null) {
			tBuilder.reuseRefreshTokens(reuseRefreshToken.booleanValue());
		}

		builder.tokenSettings(tBuilder.build());
		return builder.build();
	}

	private static String normalizeClientSecret(String clientSecret) {
		if (!StringUtils.hasText(clientSecret)) {
			return clientSecret;
		}
		if (clientSecret.startsWith("{") && clientSecret.indexOf('}') > 0) {
			return clientSecret;
		}
		return "{noop}" + clientSecret;
	}

	public static AuthorizationGrantType resolveAuthorizationGrantType(String authorizationGrantType) {
		if (AuthorizationGrantType.AUTHORIZATION_CODE.getValue().equals(authorizationGrantType)) {
			return AuthorizationGrantType.AUTHORIZATION_CODE;
		} else if (AuthorizationGrantType.CLIENT_CREDENTIALS.getValue().equals(authorizationGrantType)) {
			return AuthorizationGrantType.CLIENT_CREDENTIALS;
		} else if (AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(authorizationGrantType)) {
			return AuthorizationGrantType.REFRESH_TOKEN;
		}
		return new AuthorizationGrantType(authorizationGrantType.trim());
	}

	public static ClientAuthenticationMethod resolveClientAuthenticationMethod(String clientAuthenticationMethod) {
		if (ClientAuthenticationMethod.CLIENT_SECRET_BASIC.getValue().equals(clientAuthenticationMethod)) {
			return ClientAuthenticationMethod.CLIENT_SECRET_BASIC;
		} else if (ClientAuthenticationMethod.CLIENT_SECRET_POST.getValue().equals(clientAuthenticationMethod)) {
			return ClientAuthenticationMethod.CLIENT_SECRET_POST;
		} else if (ClientAuthenticationMethod.NONE.getValue().equals(clientAuthenticationMethod)) {
			return ClientAuthenticationMethod.NONE;
		}
		return new ClientAuthenticationMethod(clientAuthenticationMethod.trim());
	}

	public static Map<String, Object> parseMap(String data, ObjectMapper objectMapper) {
		if (data == null || data.isEmpty()) {
			return new HashMap<String, Object>();
		}

		try {
			return objectMapper.readValue(data, new TypeReference<Map<String, Object>>() {
			});
		} catch (Exception ex) {
			throw new IllegalArgumentException(ex.getMessage(), ex);
		}
	}
}
