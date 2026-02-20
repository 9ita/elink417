//package com.eactive.eai.adapter.http.dynamic.filter;
//
//import java.text.ParseException;
//import java.util.HashSet;
//import java.util.Properties;
//import java.util.Set;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.security.oauth2.provider.ClientDetails;
//
//import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
//import com.eactive.eai.authserver.service.OAuth2Manager;
//import com.eactive.eai.common.property.PropManager;
//import com.eactive.eai.common.util.Logger;
//import com.eactive.eai.inbound.action.ActionFactory;
//import com.eactive.eai.inbound.action.RequestAction;
//import com.eactive.eai.inbound.processor.Processor;
//import com.eactive.eai.message.StandardMessageUtil;
//
//public class ApiKeyAuthFilter implements HttpAdapterFilter {
//	static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
//
//	public static final String PROP_HEADER_NAME_APIKEY = "http.headerName.apiKey";
//	public static String HEADER_NAME_APIKEY = null;
//
//	@Override
//	public Object doPreFilter(String adptGrpName, String adptName, Object message, Properties prop,
//			HttpServletRequest request, HttpServletResponse response) throws Exception {
//		String apiId = assignApiId(adptGrpName, adptName, message, prop, request);
//		if (StringUtils.isBlank(apiId)) {
//			throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHENTICATION_FAIL, "Can not find apiId(apiCode) info");
//		}
//
//		if (HEADER_NAME_APIKEY == null) {
//			HEADER_NAME_APIKEY = PropManager.getInstance().getProperty(HttpAdapterServiceSupport.PROP_GROUP_API_GATEWAY,
//					PROP_HEADER_NAME_APIKEY, "x-elink-api-key");
//		}
//
//		try {
//			String apiKey = request.getHeader(HEADER_NAME_APIKEY);
//			if (StringUtils.isBlank(apiKey)) {
//				throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHENTICATION_FAIL,
//						"No have header info: " + HEADER_NAME_APIKEY);
//			}
//
//			OAuth2Manager manager = OAuth2Manager.getInstance();
//			String clientIdOfApiKey = manager.getApikeyClientIdMap().get(apiKey);
//			if (clientIdOfApiKey == null) {
//				throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHENTICATION_FAIL, "Invalid ApiKey(Not Found)");
//			}
//
//			ClientDetails client = manager.getClientDeatilsStore().get(clientIdOfApiKey);
//			HashSet<String> scopeSet = manager.getApiScopeMap().get(apiId);
//			if (!verifyScope(scopeSet, client.getScope())) {
//				throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHORIZATION_FAIL,
//						String.format("Insufficient [Scope](Allowed Scope=%s)", scopeSet.toString()));
//			}
//
//			// header 값으로 전송된 clientId와 토큰 소유 clientId check
//			if (!verifyClientId(prop, clientIdOfApiKey)) {
//				throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHENTICATION_FAIL,
//						"client_id not matched(header/apiKey)");
//			}
//		} catch (JwtAuthException e) {
//			if (logger.isDebugEnabled()) {
//				logger.debug(e.getMessage());
//			}
//			throw e;
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//			throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHENTICATION_FAIL, "Invalid ApiKey(Unkown)");
//		}
//
//		return message;
//	}
//
//	private boolean verifyClientId(Properties prop, String clientIdOfApiKey) {
//		try {
//			// 이전 filter에서 셋팅한 clientId 확보
//			String headerClientId = prop.getProperty(HttpAdapterServiceSupport.PROPERTIES_NAME_CLIENT_ID);
//
//			// 이전 filter에서 셋팅한 값이 없다면 token 정보에서 확보
//			if (StringUtils.isBlank(headerClientId)) {
//				if (StringUtils.isNotBlank(clientIdOfApiKey)) {
//					prop.put(HttpAdapterServiceSupport.PROPERTIES_NAME_CLIENT_ID, clientIdOfApiKey);
//				}
//			} else { // header로 전달된 clientId가 있을때만 비교
//				if (!headerClientId.equals(clientIdOfApiKey)) {
//					return false;
//				}
//			}
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//		}
//
//		return true;
//	}
//
//	private String assignApiId(String adptGrpName, String adptName, Object message, Properties prop,
//			HttpServletRequest request) {
//		String apiId = null;
//		try {
//			String actionName = prop.getProperty(Processor.REQUEST_ACTION);
//			RequestAction action = ActionFactory.createAction(actionName);
//			action.setAdapterInfo(adptGrpName, adptName, prop);
//			String[] keys = action.perform(message);
//			apiId = keys[0];
//
//			// PathVariable 지원 추가
//			apiId = StandardMessageUtil.getMatchedKey(apiId, actionName);
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//		}
//
//		return apiId;
//	}
//
//	@Override
//	public Object doPostFilter(String adptGrpName, String adptName, Object resultMessage, Properties prop,
//			HttpServletRequest request, HttpServletResponse response) throws Exception {
//		return resultMessage;
//	}
//
//	private boolean verifyScope(HashSet<String> apiScopeSet, Set<String> keyScopeSet) throws ParseException {
//		if (apiScopeSet == null || apiScopeSet.isEmpty()) {
//			return true; // If no scope is specified in the api, all are allowed
//		}
//
//		if (keyScopeSet == null || keyScopeSet.size() == 0) {
//			return false;
//		}
//
//		for (String scope : keyScopeSet) {
//			if (apiScopeSet.contains(scope)) {
//				return true;
//			}
//		}
//
//		return false;
//	}
//}
