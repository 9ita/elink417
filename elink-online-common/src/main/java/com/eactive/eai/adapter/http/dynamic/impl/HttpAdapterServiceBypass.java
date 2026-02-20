package com.eactive.eai.adapter.http.dynamic.impl;

import java.net.HttpCookie;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.util.AntPathMatcher;

import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.AdapterPropManager;
import com.eactive.eai.adapter.AdapterVO;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.inbound.action.ActionFactory;
import com.eactive.eai.inbound.action.RequestAction;
import com.eactive.eai.inbound.processor.Processor;
import com.eactive.eai.message.StandardMessageUtil;

public class HttpAdapterServiceBypass extends HttpAdapterServiceSupport {
	static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);

	public static final String HTTP_STATUS = "HTTP_STATUS";
	public static final String PROPERTIES_NAME_HTTP_REQUEST_METHOD = "httpRequestMethod";
	public static final String[] HOP_BY_HOP_HEADERS = new String[] { "Connection", "Keep-Alive", "Proxy-Authenticate",
			"Proxy-Authorization", "TE", "Trailers", "Transfer-Encoding", "Upgrade" };

	protected boolean doPreserveCookies = true;
	protected boolean doPreserveCookiePath = true;

	public HttpAdapterServiceBypass() {
		super.logNewBody = false; // body 데이터가 조작되는지 여부
	}

	/**
	 * 1. 기능 : Header 값과 Body 값을 Bypass 한다.
	 *
	 * @param request Http Servlet Request
	 * @return response Http Servlet Response
	 * @exception Exception
	 **/
	@Override
	public Object serviceMain(String adptGrpName, String adptName, HttpServletRequest request,
			HttpServletResponse response, byte[] dataBytes, Properties prop) throws Exception {
		AdapterManager adapterManager = AdapterManager.getInstance();
		AdapterVO adptVO = adapterManager.getAdapterVO(adptGrpName, adptName);
		if (adptVO == null) {
			throw new Exception("Adapter not found error");
		}
		AdapterPropManager manager = AdapterPropManager.getInstance();

		Properties httpProp = manager.getProperties(adptVO.getPropGroupName());
		String responseType = httpProp.getProperty(RESPONSE_TYPE, "SYNC");

		prop.put(INBOUND_REWRITE_PATH, getRewritePath(prop.getProperty(INBOUND_EXTURI), prop.getProperty(API_PATH)));
		prop.put(INBOUND_REMOTE_ADDR, request.getRemoteAddr());
		prop.put(INBOUND_SCHEME, request.getScheme());

		Map<String, String> pathVariables = assignPathVariables(request, adptGrpName, adptName, null, prop);
		if (pathVariables != null) {
			prop.put(INBOUND_PATH_VARIABLES, pathVariables);
		}

		if (logger.isDebug()) {
			logger.debug("HttpAdapterServiceBypass] INBOUND_METHOD= " + prop.getProperty(INBOUND_METHOD));
			logger.debug("HttpAdapterServiceBypass] INBOUND_URI= " + prop.getProperty(INBOUND_URI));
			logger.debug("HttpAdapterServiceBypass] INBOUND_EXTURI= " + prop.getProperty(INBOUND_EXTURI));
			logger.debug("HttpAdapterServiceBypass] INBOUND_QUERY_STRING= " + prop.getProperty(INBOUND_QUERY_STRING));
		}

		// [해당 class 확장 시 해당메서드 구현]
		// dataBytes = (byte[]) customizeBeforeService(adptGrpName, adptName, dataBytes,
		// prop, request);

		// 로컬 서비스 호출
		byte[] result = (byte[]) service(adptGrpName, adptName, dataBytes, prop, request, response);

		if (RESPONSE_TYPE_ASYNC.equals(responseType)) {
			return result;
		} else {
			assignResponseHeaders(request, response, prop);

			// [해당 class 확장 시 해당메서드 구현]
			// return customizeAfterService(adptGrpName, adptName, result, prop, response);
			return result;
		}
	}

//	private void validateServiceAndAdapter(String adptGrpName, String adptName, byte[] requestBytes, Properties prop)
//			throws JwtAuthException {
//		try {
//			String actionName = prop.getProperty(Processor.REQUEST_ACTION);
//			RequestAction action = ActionFactory.createAction(actionName);
//			action.setAdapterInfo(adptGrpName, adptName, prop);
//			String[] keys = action.perform(requestBytes);
//			String apiId = keys[0];
//			
//			// PathVariable 지원 추가
//			apiId = StandardMessageUtil.getMatchedKey(apiId, actionName);
//			if (apiId == null) {
//				throw new Exception("apiId");
//			}
//
////			STDMessageManager stdheaderManager = STDMessageManager.getInstance();
////			STDMessage stdmessage = stdheaderManager.getSTDMessage(apiId);
////			if (stdmessage == null) {
////				throw new Exception("stdMsg");
////			}
//
//			long msgRcvTm = System.currentTimeMillis();
//			AdapterManager adapterManager = AdapterManager.getInstance();
//			AdapterGroupVO adptGrpVO = adapterManager.getAdapterGroupVO(adptGrpName);
//			ProcessVO processVO = setProcessVO(apiId, adptGrpVO.getOsidInstiNo(), msgRcvTm, adptGrpName, adptName);
//			ExtMessage extMessage = ExtMessageConverter.getExtMessageForNonStandard(requestBytes, requestBytes, processVO);
//
//			EAIMessageManager eaiMsgManager = EAIMessageManager.getInstance();
////			String eaiSvcCd = stdmessage.getEAITranName() + stdmessage.getSTDHeader().getMesgDvcd();
//			String eaiSvcCd = extMessage.getEAIServiceCode();
//			if (eaiSvcCd == null) {
//				eaiSvcCd = extMessage.getInterfaceId() + extMessage.getSendRecv() + extMessage.getDirection();
//			}
//			EAIMessage eaiMsg = eaiMsgManager.getEAIMessage(eaiSvcCd);
//			logger.warn("adptGrpName=[" + adptGrpName + "],eaiSvcCd=[" + eaiSvcCd + "],eaiMsg=[" + eaiMsg
//					+ "],getSngSysItfTp=[" + "]");
//			if (eaiMsg == null) {
//				throw new Exception("eaiMsg");
//			}
//
//			if (!StringUtils.equals(eaiMsg.getSngSysItfTp(), adptGrpName)) {
//				throw new Exception("adapter");
//			}
//		} catch (Exception e) {
//			String msg = String.format("The resource does not exist or does not have permissions(%s): %s",
//					e.getMessage(), prop.get(INBOUND_EXTURI));
//			throw new JwtAuthException(JwtAuthFilter.ERROR_AUTHORIZATION_FAIL, msg);
//		}
//	}
//
//	private ProcessVO setProcessVO(String apiId, String osidInstiNo, long msgRcvTm, String adptGrpName,
//			String adptName) {
//		ProcessVO vo = new ProcessVO();
//		vo.setSelectedKey(apiId);
//		vo.setAdapterGroupName(adptGrpName);
//		vo.setAdapterName(adptName);
//		vo.setInAdapterOsidInstiNo(osidInstiNo);
//		vo.setErrTm(msgRcvTm);
//		return vo;
//	}

	private String getRewritePath(String extUri, String basePath) {
		return StringUtils.removeStart(extUri, StringUtils.removeEnd(basePath, "/"));
	}

	private Map<String, String> assignPathVariables(HttpServletRequest request, String adptGrpName, String adptName,
			Object requestBytes, Properties prop) {
		Map<String, String> variablesMap = null;
		// QueryString 있을때는 체크(X)
		if (StringUtils.isBlank(request.getQueryString())) {
			try {
				String actionName = prop.getProperty(Processor.REQUEST_ACTION);
				RequestAction action = ActionFactory.createAction(actionName);
				action.setAdapterInfo(adptGrpName, adptName, prop);
				String[] keys = action.perform(requestBytes);
				String requestPath = keys[0];

				// PathVariable 지원 추가
				String ruledPath = StandardMessageUtil.getMatchedKey(requestPath, actionName);
				if (StringUtils.isNotBlank(ruledPath)) {
					prop.put(HttpAdapterServiceSupport.PROPERTIES_NAME_SERVICE_KEY, ruledPath);
				}

				if (!StringUtils.equals(requestPath, ruledPath) && StringUtils.contains(ruledPath, "{")) {
					variablesMap = new AntPathMatcher().extractUriTemplateVariables(ruledPath, requestPath);
				}
			} catch (Exception e) {
				logger.error(e.getMessage());
			}
		}

		return variablesMap;
	}

	@SuppressWarnings("unchecked")
	private void assignResponseHeaders(HttpServletRequest request, HttpServletResponse response, Properties prop) {
		Map<String, Object> outboundPropertyMap = (Map<String, Object>) prop.get(OUTBOUND_PROPERTY_MAP);
		if (outboundPropertyMap == null) {
			return;
		}

		Properties headerProp = (Properties) outboundPropertyMap.get(OUTBOUND_RESPONSE_HEADERS);
		if (headerProp == null) {
			return;
		}

		String httpStatus = (String) outboundPropertyMap.get(HttpClient5AdapterServiceSupport.HTTP_STATUS);
		if (StringUtils.isBlank(httpStatus)) {
			httpStatus = "200";
		}
		for (Entry<Object, Object> e : headerProp.entrySet()) {
			String key = (String) e.getKey();

			// multiple Set-Cookie 지원(이외 중복헤더는 덮어써짐)
			if (StringUtils.equalsIgnoreCase(key, HttpHeaders.SET_COOKIE)) {
				String[] setCookieValues = (String[]) e.getValue();
				if (setCookieValues != null && setCookieValues.length > 0) {
					for (String setCookieValue : setCookieValues) {
						for (HttpCookie cookie : HttpCookie.parse(setCookieValue)) {
							Cookie servletCookie = createProxyCookie(request, cookie);
							response.addCookie(servletCookie);
						}
					}
				}
				continue;
			}

			String value = (String) e.getValue();

			if (StringUtils.equalsAnyIgnoreCase(key, HOP_BY_HOP_HEADERS)) {
				continue;
			}

			if (StringUtils.equalsIgnoreCase(key, HttpHeaders.CONTENT_LENGTH)) {
				if (logger.isDebug()) {
					logger.debug("Response Content Lenght(Header)=" + value);
				}
				continue;
			}

			if (StringUtils.equalsIgnoreCase(key, HttpHeaders.SET_COOKIE2)) {
				for (HttpCookie cookie : HttpCookie.parse(value)) {
					Cookie servletCookie = createProxyCookie(request, cookie);
					response.addCookie(servletCookie);
				}
				continue;
			}

			if (StringUtils.equalsIgnoreCase(key, HttpHeaders.LOCATION)) {
				if (!StringUtils.startsWith(httpStatus, "3")) {
					httpStatus = "302";
				}
			}

			response.addHeader(key, value);
		}
		response.setStatus(Integer.parseInt(httpStatus));
	}

	/**
	 * Creates a proxy cookie from the original cookie.
	 *
	 * @param servletRequest original request
	 * @param cookie         original cookie
	 * @return proxy cookie
	 */
	protected Cookie createProxyCookie(HttpServletRequest servletRequest, HttpCookie cookie) {
		String proxyCookieName = getProxyCookieName(cookie);
		Cookie servletCookie = new Cookie(proxyCookieName, cookie.getValue());
		servletCookie.setPath(this.doPreserveCookiePath ? cookie.getPath() : // preserve original cookie path
				buildProxyCookiePath(servletRequest) // set to the path of the proxy servlet
		);
		servletCookie.setComment(cookie.getComment());
		servletCookie.setMaxAge((int) cookie.getMaxAge());
		// don't set cookie domain
		servletCookie.setSecure(servletRequest.isSecure() && cookie.getSecure());
		servletCookie.setVersion(cookie.getVersion());
		servletCookie.setHttpOnly(cookie.isHttpOnly());
		return servletCookie;
	}

	/**
	 * Set cookie name prefixed with a proxy value so it won't collide with other
	 * cookies.
	 *
	 * @param cookie cookie to get proxy cookie name for
	 * @return non-conflicting proxy cookie name
	 */
	protected String getProxyCookieName(HttpCookie cookie) {
		return doPreserveCookies ? cookie.getName() : getCookieNamePrefix(cookie.getName()) + cookie.getName();
	}

	/**
	 * Create path for proxy cookie.
	 *
	 * @param servletRequest original request
	 * @return proxy cookie path
	 */
	protected String buildProxyCookiePath(HttpServletRequest servletRequest) {
		String path = servletRequest.getContextPath(); // path starts with / or is empty string
		path += servletRequest.getServletPath(); // servlet path starts with / or is empty string
		if (path.isEmpty()) {
			path = "/";
		}
		return path;
	}

	/** The string prefixing rewritten cookies. */
	protected String getCookieNamePrefix(String name) {
		return "!Proxy!eLink";
	}
}
