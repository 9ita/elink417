
package com.eactive.eai.authoutbound.client.impl;

import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import javax.net.ssl.SSLContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.HttpVersion;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.util.Timeout;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.springframework.security.web.util.UrlUtils;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
import com.eactive.eai.authoutbound.OutboundOAuthCredentialVo;
import com.eactive.eai.authoutbound.OutboundTokenIssuanceHistoryDao;
import com.eactive.eai.authoutbound.OutboundTokenIssuanceHistoryVo;
import com.eactive.eai.authoutbound.client.HttpClientAccessTokenServiceByDB;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openbanking.eai.common.token.AccessTokenVO;
import com.openbanking.eai.common.token.OAuth2AccessTokenVO;

/**
 * @formatter:off
 * contentType: application/x-www-form-urlencoded, application/json 지원
 * BasicAuth 지원: Base64(client_id|client_secret)
 * @formatter:on
 */
public class HttpClientAccessTokenServiceDefault implements HttpClientAccessTokenServiceByDB {
	public static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	public static final int MAX_TOTAL_CONNECTIONS = 5;
	public static final String BASIC_AUTH_SEPARATOR = ":";

	@SuppressWarnings({ "deprecation", "unchecked" })
	public AccessTokenVO execute(String name, Properties adapterProp, OutboundOAuthCredentialVo oAuthCredentialVo)
			throws Exception {
		AdapterGroupVO gvo = AdapterManager.getInstance().getAdapterGroupVO(name);
		String adapterUrl = adapterProp.getProperty(HttpClientAdapterContext.URL);
		String encode = gvo.getMessageEncode();
		String timeoutTemp = adapterProp.getProperty(HttpClientAdapterContext.HTTP_TIME_OUT);
		if (StringUtils.isBlank(timeoutTemp)) {
			timeoutTemp = "30000";
		}
		String connectionTimeoutTemp = adapterProp.getProperty(HttpClientAdapterContext.CONNECTION_TIMEOUT);
		if (StringUtils.isBlank(connectionTimeoutTemp)) {
			connectionTimeoutTemp = "30000";
		}

		int timeout = Integer.parseInt(timeoutTemp);
		int connectionTimeout = Integer.parseInt(connectionTimeoutTemp);
		long currentTime = System.currentTimeMillis();

		String uri = oAuthCredentialVo.getUrl();
		if (!UrlUtils.isAbsoluteUrl(uri)) {
			uri = appendPath(adapterUrl, uri);
		}

		Charset charset;
		if (StringUtils.isNotBlank(encode)) {
			charset = Charset.forName(encode);
		} else {
			charset = Charset.defaultCharset();
			encode = charset.toString();
		}

		boolean useForwardProxy = StringUtils
				.equalsIgnoreCase(adapterProp.getProperty(HttpClientAdapterContext.FORWARD_PROXY_USE_YN), "Y");
		String forwardProxyUrl = adapterProp.getProperty(HttpClientAdapterContext.FORWARD_PROXY_URL);

		if (logger.isDebugEnabled()) {
			logger.debug(
					"uri:{}, charset:{}, transactionTimeout:{}, connectionTimeout:{}, useForwardProxy:{}, forwardProxyUrl:{}",
					uri, encode, timeout, connectionTimeout, useForwardProxy, forwardProxyUrl);
		}

		// body부 세팅(application/x-www-form-urlencoded, application/json 타입만 지원)
		List<NameValuePair> formParams = null;
		JSONObject bodyJson = null;
		if (StringUtils.startsWithIgnoreCase(oAuthCredentialVo.getContentType(), "application/json")) {
			if (StringUtils.isNotBlank(oAuthCredentialVo.getBodyJson())) {
				bodyJson = (JSONObject) JSONValue.parse(assignJsonBodyParams(oAuthCredentialVo));
			} else {
				bodyJson = new JSONObject();
				bodyJson.put("grant_type", oAuthCredentialVo.getGrantType());
				if (!StringUtils.equalsIgnoreCase(oAuthCredentialVo.getBasicAuthUseYn(), "Y")) {
					bodyJson.put("client_id", oAuthCredentialVo.getClientId());
					bodyJson.put("client_secret", oAuthCredentialVo.getClientSecret());
				}
				if (StringUtils.isNotBlank(oAuthCredentialVo.getScope())) {
					bodyJson.put("scope", oAuthCredentialVo.getScope());
				}
			}
		} else {
			formParams = new ArrayList<>();
			if (StringUtils.isNotBlank(oAuthCredentialVo.getBodyJson())) {
				bodyJson = (JSONObject) JSONValue.parse(assignJsonBodyParams(oAuthCredentialVo));
				for (Object key : bodyJson.keySet()) {
					formParams.add(new BasicNameValuePair((String) key, getStringValue(bodyJson.get(key))));
				}
			} else {
				formParams.add(new BasicNameValuePair("grant_type", oAuthCredentialVo.getGrantType()));
				if (!StringUtils.equalsIgnoreCase(oAuthCredentialVo.getBasicAuthUseYn(), "Y")) {
					formParams.add(new BasicNameValuePair("client_id", oAuthCredentialVo.getClientId()));
					formParams.add(new BasicNameValuePair("client_secret", oAuthCredentialVo.getClientSecret()));
				}
				if (StringUtils.isNotBlank(oAuthCredentialVo.getScope())) {
					formParams.add(new BasicNameValuePair("scope", oAuthCredentialVo.getScope()));
				}
			}
		}

		PoolingHttpClientConnectionManagerBuilder cmBuilder = PoolingHttpClientConnectionManagerBuilder.create();
		if (StringUtils.startsWith(uri, "https")) {
			try {
				String trustAllYn = PropManager.getInstance().getProperty(
						HttpAdapterServiceSupport.PROP_GROUP_API_GATEWAY,
						HttpClient5AdapterServiceSupport.PROP_HEADER_NAME_TRUST_ALL_YN, "Y");
				String hostVerifyYn = PropManager.getInstance().getProperty(
						HttpAdapterServiceSupport.PROP_GROUP_API_GATEWAY,
						HttpClient5AdapterServiceSupport.PROP_HEADER_NAME_HOSTNAME_VERIFY_YN, "N");

				SSLContext sslContext = null;
				if (StringUtils.equalsIgnoreCase(trustAllYn, "N")) {
					// 기본 시스템 인증서 신뢰
					sslContext = SSLContexts.createSystemDefault();
				} else {
					sslContext = SSLContextBuilder.create().loadTrustMaterial(new TrustAllStrategy()).build();
				}

				SSLConnectionSocketFactory csf = new SSLConnectionSocketFactory(sslContext,
//		                new String[]{TLS.V_1_3.id, TLS.V_1_2.id}, // 지원할 TLS 버전
						null, null,
						StringUtils.equalsIgnoreCase(hostVerifyYn, "Y") ? null : NoopHostnameVerifier.INSTANCE);

				cmBuilder.setSSLSocketFactory(csf);
			} catch (Exception e) {
				logger.error(e.getMessage());
				throw new RuntimeException(e);
			}
		}

		PoolingHttpClientConnectionManager connectionManager = cmBuilder.build();
		connectionManager.setMaxTotal(MAX_TOTAL_CONNECTIONS);
		connectionManager.setDefaultMaxPerRoute(MAX_TOTAL_CONNECTIONS);

		try (CloseableHttpClient httpClient = HttpClients.custom().setConnectionManager(connectionManager).build();) {
			HttpPost httpPost = new HttpPost(uri);
			if (StringUtils.startsWithIgnoreCase(oAuthCredentialVo.getContentType(), "application/json")) {
				ContentType contentType = ContentType.create("application/json", encode);
				httpPost.setEntity(new StringEntity(bodyJson.toJSONString(), contentType));
			} else {
				httpPost.setEntity(new UrlEncodedFormEntity(formParams, charset));
				httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded; charset=" + encode);
			}

			assignExtraHeaders(httpPost, oAuthCredentialVo, adapterProp, encode);

			RequestConfig.Builder requestConfigBuilder = RequestConfig.custom();

			if (useForwardProxy) {
				java.net.URL url = new java.net.URL(forwardProxyUrl);

				// 프로토콜, 호스트, 포트 추출
				String protocol = url.getProtocol();
				String host = url.getHost();
				int port = url.getPort();
				HttpHost proxy = new HttpHost(protocol, host, port);
				requestConfigBuilder.setProxy(proxy);
			}

			RequestConfig requestConfig = requestConfigBuilder
					.setConnectTimeout(Timeout.ofMilliseconds(connectionTimeout))
					.setResponseTimeout(Timeout.ofMilliseconds(timeout)).build();
			httpPost.setConfig(requestConfig);

			if (logger.isDebugEnabled()) {
				logger.debug("uri               = [" + uri + "]");
				logger.debug("clientId     = [" + oAuthCredentialVo.getClientId() + "]");
				logger.debug("clientSecret = [" + StringUtils.left(oAuthCredentialVo.getClientSecret(), 10) + "~~]");
				logger.debug("scope        = [" + oAuthCredentialVo.getScope() + "]");
				logger.debug("grantType    = [" + oAuthCredentialVo.getGrantType() + "]");
				logger.debug("contentType       = [" + oAuthCredentialVo.getContentType() + "]");
				logger.debug("encode            = [" + encode + "]");
			}

			try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
				HttpEntity entity = response.getEntity();
				if (response.getCode() < 200 || response.getCode() >= 300) {
					String errorMsg = "OAuth token receive status fail value= " + response.getCode();
					if (entity != null) {
						String resMsg = EntityUtils.toString(entity, encode);
						if (StringUtils.isNotBlank(resMsg)) {
							errorMsg = resMsg;
						}
					}
					saveOutboundTokenIssuanceHistory(oAuthCredentialVo, null, null, response.getCode(), errorMsg);
					throw new Exception("OAuth token receive status fail value= " + response.getCode());
				}

				String responseString = EntityUtils.toString(entity, encode);
				if (logger.isTrace()) {
					logger.debug("oauthToken RECV = [" + responseString + "]");
				}

				if (StringUtils.isNotBlank(responseString)) {
					OAuth2AccessTokenVO accessToken = new OAuth2AccessTokenVO();

					ObjectMapper objectMapper = new ObjectMapper();
					JsonNode responseJSON = objectMapper.readTree(responseString);

					String expiresInStr = null;
					if (responseJSON.has("access_token") && responseJSON.has("token_type")
							&& responseJSON.has("expires_in")) {
						accessToken.setAccessToken(responseJSON.get("access_token").asText());
						accessToken.setTokenType(responseJSON.get("token_type").asText());

						long expiresIn = responseJSON.get("expires_in").asLong();
						accessToken.setExpiration(new Date(currentTime + expiresIn * 1000L));
						expiresInStr = String.valueOf(expiresIn);

						if (responseJSON.has("scope")) {
							accessToken.setScope(responseJSON.get("scope").asText());
						} else if (responseJSON.has("message")) { // KRX
							accessToken.setScope(responseJSON.get("message").asText());
						}
					} else if (responseJSON.has("accessToken") && responseJSON.has("tokenType")
							&& responseJSON.has("expiresIn")) {
						accessToken.setAccessToken(responseJSON.get("accessToken").asText());
						accessToken.setTokenType(responseJSON.get("tokenType").asText());

						long expiresIn = responseJSON.get("expiresIn").asLong();
						accessToken.setExpiration(new Date(currentTime + expiresIn * 1000L));
						expiresInStr = String.valueOf(expiresIn);

						if (responseJSON.has("scope")) {
							accessToken.setScope(responseJSON.get("scope").asText());
						}
					} else if (responseJSON.has("AccessToken") && responseJSON.has("TokenType")
							&& responseJSON.has("ExpiresIn")) {
						accessToken.setAccessToken(responseJSON.get("AccessToken").asText());
						accessToken.setTokenType(responseJSON.get("TokenType").asText());

						long expiresIn = responseJSON.get("ExpiresIn").asLong();
						accessToken.setExpiration(new Date(currentTime + expiresIn * 1000L));
						expiresInStr = String.valueOf(expiresIn);

						if (responseJSON.has("Scope")) {
							accessToken.setScope(responseJSON.get("Scope").asText());
						}
					}

					if (responseJSON.has("client_use_code")) {
						accessToken.setClientUseCode(responseJSON.get("client_use_code").asText());
					}

					saveOutboundTokenIssuanceHistory(oAuthCredentialVo, accessToken, expiresInStr, response.getCode(),
							null);
					return accessToken;
				} else {
					saveOutboundTokenIssuanceHistory(oAuthCredentialVo, null, null, response.getCode(),
							"oauth token return null");
					throw new Exception("oauth token return null");
				}
			} catch (Exception e) {
				throw new Exception("oAuth Token isueing error: " + e.getMessage(), e);
			}
		}
	}

	private static String assignJsonBodyParams(OutboundOAuthCredentialVo vo) {
		String[] searchList = { "${grant_type}", "${client_id}", "${client_secret}", "${scope}" };
		String[] replacementList = { vo.getGrantType(), vo.getClientId(), vo.getClientSecret(), vo.getScope() };
		String replacedStr = StringUtils.replaceEach(vo.getBodyJson(), searchList, replacementList);

		replacedStr = StringUtils.replaceIgnoreCase(replacedStr, "${granttype}", vo.getGrantType());
		replacedStr = StringUtils.replaceIgnoreCase(replacedStr, "${clientid}", vo.getClientId());
		replacedStr = StringUtils.replaceIgnoreCase(replacedStr, "${clientsecret}", vo.getClientSecret());
		replacedStr = StringUtils.replaceIgnoreCase(replacedStr, "${scope}", vo.getScope());

		if (StringUtils.containsIgnoreCase(replacedStr, "${hostname}")) {
			try {
				replacedStr = StringUtils.replaceIgnoreCase(replacedStr, "${hostname}",
						InetAddress.getLocalHost().getHostName());
			} catch (UnknownHostException e) {
				logger.error(e.getMessage());
				replacedStr = StringUtils.replaceIgnoreCase(replacedStr, "${hostname}", "UnknownHostException");
			}
		}

		return replacedStr;
	}

	public static void assignExtraHeaders(HttpPost httpPost, OutboundOAuthCredentialVo vo, Properties adapterProp,
			String encode) {
		if (StringUtils.equalsIgnoreCase(vo.getBasicAuthUseYn(), "Y")) {
			String idPw = vo.getClientId() + BASIC_AUTH_SEPARATOR + vo.getClientSecret();
			httpPost.setHeader("Authorization",
					"Basic " + Base64.getEncoder().encodeToString(idPw.getBytes(Charset.forName(encode))));
		}

		if (StringUtils.isNotBlank(vo.getExtraHeaders())) {
			// service_code=1234,user_id=james
			String[] headerPairs = org.springframework.util.StringUtils.tokenizeToStringArray(vo.getExtraHeaders(),
					",");
			for (String headerPair : headerPairs) {
				String[] keyValue = org.springframework.util.StringUtils.tokenizeToStringArray(headerPair, "=");
				if (keyValue.length == 2 && StringUtils.isNotBlank(keyValue[0])
						&& StringUtils.isNotBlank(keyValue[1])) {
					httpPost.setHeader(keyValue[0], keyValue[1]);
				}
			}
		}

		String httpVerStr = adapterProp.getProperty(HttpClientAdapterContext.HTTP_VERSION);
		HttpVersion httpVersion;
		if (HttpClientAdapterContext.HTTP_VERSION_1_0.equals(httpVerStr)) {
			httpVersion = HttpVersion.HTTP_1_0;
		} else if (HttpClientAdapterContext.HTTP_VERSION_2_0.equals(httpVerStr)) {
			httpVersion = HttpVersion.HTTP_2_0;
		} else {
			httpVersion = HttpVersion.HTTP_1_1;
		}
		httpPost.setVersion(httpVersion);

		String connHeaderStr = adapterProp.getProperty(HttpClientAdapterContext.CONNECTION_HEADER);
		if (StringUtils.isNotBlank(connHeaderStr)) {
			httpPost.addHeader("Connection", connHeaderStr);
		} else {
			if (HttpVersion.HTTP_1_1.equals(httpVersion)) {
				// 1.1일 경우 디폴트가 keep-alive 이나 elink에서는 close로 동작하게 함
				httpPost.addHeader("Connection", "close");
			}
		}
	}

	public static void saveOutboundTokenIssuanceHistory(OutboundOAuthCredentialVo oAuthCredentialVo,
			OAuth2AccessTokenVO accessToken, String expiresInStr, int statusCode, String errorMsg) {
		try {
			OutboundTokenIssuanceHistoryVo vo = new OutboundTokenIssuanceHistoryVo();
			vo.setAdapterGroupName(oAuthCredentialVo.getAdapterGroupName());
			vo.setClientId(oAuthCredentialVo.getClientId());
			vo.setErrorMessage(errorMsg);
			vo.setGrantType(oAuthCredentialVo.getGrantType());
			vo.setHttpStatus(String.valueOf(statusCode));
			vo.setInstName(EAIServerManager.getInstance().getLocalServerName());
			vo.setIssuedAt(LocalDateTime.now());
			// vo.setRequestedBy(null);
			vo.setRequestScope(oAuthCredentialVo.getScope());
			vo.setTokenSyncType(oAuthCredentialVo.getTokenSyncType());

			if (accessToken != null) {
				vo.setAccessToken(accessToken.getAccessToken());
				vo.setExpiration(expiresInStr);
				vo.setScope(accessToken.getScope());
				vo.setTokenType(accessToken.getTokenType());
			}

			OutboundTokenIssuanceHistoryDao dao = ApplicationContextProvider.getContext()
					.getBean(OutboundTokenIssuanceHistoryDao.class);
			dao.saveOutboundTokenIssuanceHistory(vo);
		} catch (DAOException e) {
			logger.error("OutboundTokenIssuanceHistory] save OutboundTokenIssuanceHistory Error", e);
		}
	}

	/**
	 * URL에 경로를 추가합니다. 중복되는 슬래시를 방지합니다.
	 *
	 * @param baseUrl   기본 URL
	 * @param pathToAdd 추가할 경로
	 * @return 완성된 URL 문자열
	 */
	public static String appendPath(String baseUrl, String pathToAdd) {
		if (!baseUrl.endsWith("/") && !pathToAdd.startsWith("/")) {
			return baseUrl + "/" + pathToAdd;
		} else if (baseUrl.endsWith("/") && pathToAdd.startsWith("/")) {
			return baseUrl + pathToAdd.substring(1);
		} else {
			return baseUrl + pathToAdd;
		}
	}

	public static String getStringValue(Object obj) {
		if (obj == null) {
			return null;
		}

		if (obj instanceof String) {
			return (String) obj;
		} else if (obj instanceof Long) {
			return Long.toString((Long) obj);
		} else if (obj instanceof BigDecimal) {
			return ((BigDecimal) obj).toPlainString();
		} else {
			return (String) obj;
		}
	}
}
