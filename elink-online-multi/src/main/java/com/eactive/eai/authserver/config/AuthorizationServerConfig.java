package com.eactive.eai.authserver.config;

import java.io.InputStream;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import com.eactive.eai.authserver.service.OAuth2Manager;
import com.eactive.eai.authserver.vo.ClientVO;
import com.eactive.eai.common.property.PropGroupVO;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.util.Logger;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

@Configuration
public class AuthorizationServerConfig {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	public static final String PROP_GROUP_AUTH_SERVER = "OAuthServer";
	public static final String PROP_KEYSTORE_PATH = "certification.keystorePath";
	public static final String PROP_KEYSTORE_PW = "certification.keystorePassword";
	public static final String PROP_KEY_ALIAS = "certification.keyAlias";
	public static final String PROP_KEY_PW = "certification.keyPassword";
	public static final String PROP_TOKEN_TYPE = "oauth2.tokenType";
	public static final String TOKEN_ENDPOINT = "/oauth/token";
	public static final String AUTHORIZATION_ENDPOINT = "/oauth/authorize";

	@Bean
	@Order(1)
	public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
		OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
		http.exceptionHandling((exceptions) -> exceptions
				.defaultAuthenticationEntryPointFor(new BearerTokenAuthenticationEntryPoint(),
						new AntPathRequestMatcher(TOKEN_ENDPOINT))
				.defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
						new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
		http.addFilterBefore(new OAuthTokenLoggingFilter(), SecurityContextHolderFilter.class);
		http.csrf().disable();
		return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
		http.csrf().disable().headers().frameOptions().disable();
		http.authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
		http.formLogin(Customizer.withDefaults());
		return http.build();
	}

	@Bean
	public AuthorizationServerSettings authorizationServerSettings() {
		return AuthorizationServerSettings.builder()
				.tokenEndpoint(TOKEN_ENDPOINT)
				.authorizationEndpoint(AUTHORIZATION_ENDPOINT)
				.build();
	}

	@Bean
	public RegisteredClientRepository registeredClientRepository() {
		return new RegisteredClientRepository() {

			@Override
			public RegisteredClient findById(String id) {
				return null;
			}

			@Override
			public RegisteredClient findByClientId(String clientId) {
				try {
					ClientVO vo = OAuth2Manager.getInstance().getClientDeatilsStore().get(clientId);
					if (vo != null) {
						return vo.getRegisteredClient();
					}
				} catch (Exception e) {
				}
				return null;
			}

			@Override
			public void save(RegisteredClient registeredClient) {
			}
		};
	}

	@Bean
	public JWKSource<SecurityContext> jwkSource() {
		PropGroupVO vo = PropManager.getInstance().getPropGroupVO(PROP_GROUP_AUTH_SERVER);
		String keystorePath = "/certificate/elink-oauth-dev.jks";
		String keystorePassword = "elink1234";
		String keyAlias = "elink-oauth";
		String keyPassword = "elink1234";
		if (vo != null) {
			keystorePath = vo.getProperty(PROP_KEYSTORE_PATH);
			keystorePassword = vo.getProperty(PROP_KEYSTORE_PW);
			keyAlias = vo.getProperty(PROP_KEY_ALIAS);
			keyPassword = vo.getProperty(PROP_KEY_PW);
		} else {
			logger.warn("The properties has not been set.[" + PROP_GROUP_AUTH_SERVER + "]");
		}

		KeyPair keyPair;
		try {
			keyPair = getKeyPair(keystorePath, keystorePassword, keyAlias, keyPassword);
		} catch (Exception e) {
			throw new RuntimeException("Error loading signing key pair.", e);
		}

		RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
				.privateKey((RSAPrivateKey) keyPair.getPrivate())
				.keyID(UUID.randomUUID().toString())
				.build();

		JWKSet jwkSet = new JWKSet(rsaKey);
		return new ImmutableJWKSet<>(jwkSet);
	}

	private KeyPair getKeyPair(String keystorePath, String keystorePassword, String keyAlias, String keyPassword)
			throws Exception {
		Resource keystoreResource = new ClassPathResource(keystorePath);

		try (InputStream is = keystoreResource.getInputStream()) {
			KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
			keyStore.load(is, keystorePassword.toCharArray());

			Key key = keyStore.getKey(keyAlias, keyPassword.toCharArray());
			if (key == null) {
				throw new IllegalStateException("Key not found for alias: " + keyAlias);
			}
			if (!(key instanceof RSAPrivateKey)) {
				throw new IllegalStateException("Key is not an RSAPrivateKey.");
			}
			RSAPrivateKey privateKey = (RSAPrivateKey) key;

			Certificate certificate = keyStore.getCertificate(keyAlias);
			if (certificate == null) {
				throw new IllegalStateException("Certificate not found for alias: " + keyAlias);
			}
			if (!(certificate.getPublicKey() instanceof RSAPublicKey)) {
				throw new IllegalStateException("Public key is not an RSAPublicKey.");
			}
			RSAPublicKey publicKey = (RSAPublicKey) certificate.getPublicKey();

			return new KeyPair(publicKey, privateKey);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to load KeyPair from keystore: " + e.getMessage(), e);
		}
	}
}
