package com.eactive.eai.adapter.http.dynamic;

import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.adapter.RequestDispatcher;
import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
import com.eactive.eai.adapter.http.dynamic.filter.HttpAdapterFilter;
import com.eactive.eai.adapter.http.dynamic.filter.HttpAdapterFilterFactory;
import com.eactive.eai.adapter.http.dynamic.filter.HttpAdapterFilterType;
import com.eactive.eai.common.property.PropManager;

public abstract class HttpAdapterServiceSupport implements HttpAdapterService, HttpAdapterServiceKey {
	protected long slowTranTime = 2000L;
	public static final String PROP_GROUP_API_GATEWAY = "ApiGateway";
	public static final String PROP_HEADER_NAME_CLIENT_ID = "http.headerName.clientId";
	//public static final String HEADER_NAME_CLIENT_ID = "x-elink-client-id";
	public static String HEADER_NAME_CLIENT_ID = null;
	public static final String PROPERTIES_NAME_CLIENT_ID = "clientId";

	public Object service(String adptGrpName, String adptName, Object message, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		try {
			if (HEADER_NAME_CLIENT_ID == null) {
				HEADER_NAME_CLIENT_ID = PropManager.getInstance().getProperty(PROP_GROUP_API_GATEWAY,
						PROP_HEADER_NAME_CLIENT_ID, "x-elink-client-id");
			}
			
			String clientId = request.getHeader(HEADER_NAME_CLIENT_ID);
			if (StringUtils.isNotBlank(clientId)) {
				prop.put(PROPERTIES_NAME_CLIENT_ID, clientId);
			}
			
			String transactionId = request.getHeader(HttpClientAdapterServiceKey.TRANSACTION_ID);
			if (StringUtils.isNotBlank(transactionId)) {
				prop.put(HttpClientAdapterServiceKey.TRANSACTION_ID, transactionId);
			}
			
			String instanceId = request.getHeader(HttpClientAdapterServiceKey.INSTANCE_ID);
			if (StringUtils.isNotBlank(instanceId)) {
				prop.put(HttpClientAdapterServiceKey.INSTANCE_ID, instanceId);
			}
		} catch (Exception e) {
		}

		message = doPreFilters(adptGrpName, adptName, message, prop, request, response);
		Object obj = RequestDispatcher.getRequestDispatcher(adptGrpName).handle(adptName, message, prop);
		obj = doPostFilters(adptGrpName, adptName, obj, prop, request, response);
		if (obj == null) {
			return null;
		} else if (obj instanceof byte[]) {
			return (byte[]) obj;
		} else if (obj instanceof String) {
			return (String) obj;
		} else {
			throw new Exception("RECEAIAHA001");
		}
	}

	private Object doPreFilters(String adptGrpName, String adptName, Object message, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		AdapterManager manager = AdapterManager.getInstance();
		AdapterGroupVO group =  manager.getAdapterGroup(adptGrpName);
		
		if (!"HTC".equals(group.getType())) {
			String allowIp = prop.getProperty(ALLOW_IP,"");
			if (StringUtils.isNotBlank(allowIp)) {
				HttpAdapterFilter adapterFilter = HttpAdapterFilterFactory.createFilter(HttpAdapterFilterType.ADAPTERALLOWIPLISTFILTER.toString());
				if (adapterFilter != null) {
					message = adapterFilter.doPreFilter(adptGrpName, adptName, message, prop, request, response);
				}
			}
		}
		
		String preFiltersStr = prop.getProperty(PRE_FILTERS);
		if (StringUtils.isBlank(preFiltersStr)) {
			return message;
		}

		String[] preFilters = StringUtils.split(preFiltersStr, ",");
		for (String filterName : preFilters) {
			if (StringUtils.isBlank(filterName)) {
				continue;
			}

			HttpAdapterFilter adapterFilter = HttpAdapterFilterFactory.createFilter(filterName.trim());
			if (adapterFilter != null) {
				message = adapterFilter.doPreFilter(adptGrpName, adptName, message, prop, request, response);
			} else {
				throw new Exception("Failed get Filter Class: " + filterName);
			}
		}
		return message;
	}

	private Object doPostFilters(String adptGrpName, String adptName, Object resultMessage, Properties prop,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		String postFiltersStr = prop.getProperty(POST_FILTERS);
		if (StringUtils.isBlank(postFiltersStr)) {
			return resultMessage;
		}

		String[] postFilters = StringUtils.split(postFiltersStr, ",");
		for (String filterName : postFilters) {
			if (StringUtils.isBlank(filterName)) {
				continue;
			}

			HttpAdapterFilter adapterFilter = HttpAdapterFilterFactory.createFilter(filterName.trim());
			if (adapterFilter != null) {
				resultMessage = adapterFilter.doPostFilter(adptGrpName, adptName, resultMessage, prop, request,
						response);
			} else {
				throw new Exception("Failed get Filter Class: " + filterName);
			}
		}
		return resultMessage;
	}

	public abstract void service(String adptGrpName, String adptName, HttpServletRequest request,
			HttpServletResponse response);
	
	@Override
	public void customizeBeforeService(String adptGrpName, String adptName, Object message, Properties prop,
			HttpServletRequest request) throws Exception {
		// 필요시 구현클래스에서 작성
		// 사이트 요구에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
	}

	@Override
	public Object customizeAfterService(String adptGrpName, String adptName, Object responseMsg, Properties prop,
			HttpServletResponse response) throws Exception {
		// 필요시 구현클래스에서 작성
		// 사이트 요구에 맞게 http header 로부터 특정작업을 수행하거나, properties로 전달한다.
		return responseMsg;
	}
}
