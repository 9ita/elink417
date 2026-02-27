package com.eactive.eai.adapter.http.client;

import java.io.Serializable;

public class HttpClientAdapterContext implements Serializable {
    public static final String CONNECTION_TIMEOUT = "CONNECTION_TIMEOUT";
    public static final String HTTP_TIME_OUT = "HTTP_TIME_OUT";
    public static final String CONTENT_TYPE = "CONTENT_TYPE";
    public static final String HTTP_TYPE = "HTTP_TYPE";
    public static final String HTTP_VERSION = "HTTP_VERSION";
    public static final String MAX_CONNECTION_PER_HOST = "MAX_CONNECTION_PER_HOST";
    public static final String MAX_TOTAL_CONNECTIONS = "MAX_TOTAL_CONNECTIONS";
    public static final String PARAMETER_NAME = "PARAMETER_NAME";
    public static final String RESPONSE_TYPE = "RESPONSE_TYPE";
    public static final String TEST_CALL_URL = "TEST_CALL_URL";
    public static final String TRACE_LEVEL = "TRACE_LEVEL";
    public static final String URL = "URL";
    public static final String METHOD ="METHOD";

    public static final String ADAPTER_TOKEN_ISSUING_CLIENT_TYPE = "ADAPTER_TOKEN_ISSUING_CLIENT_TYPE";
    public static final String ADAPTER_TOKEN_USE_YN = "ADAPTER_TOKEN_USE_YN";
    public static final String HEADER_GROUP = "HEADER_GROUP";
    public static final String HEADER_KEYS = "HEADER_KEYS";
    public static final String URL_ENCODE_YN = "URL_ENCODE_YN";
    public static final String SLOW_TRAN_TIME = "SLOW_TRAN_TIME";
    public static final String FORWARD_PROXY_USE_YN = "FORWARD_PROXY_USE_YN";
    public static final String FORWARD_PROXY_URL = "FORWARD_PROXY_URL";

    public static final String STATUS_VALIDATION_SKIP = "STATUS_VALIDATION_SKIP";
    
    public static final String CONNECTION_HEADER = "CONNECTION_HEADER";
    public static final String WIRE_LOG_YN = "WIRE_LOG_YN";
    
    public static final String ADAPTER_REQUEST_FILTERS = "ADAPTER_REQUEST_FILTERS";
    public static final String ADAPTER_RESPONSE_FILTERS = "ADAPTER_RESPONSE_FILTERS";
    public static final String ADAPTER_FILTER_PARAMETERS = "ADAPTER_FILTER_PARAMETERS";
    public static final String RELAY_REQUEST_HEADER_KEYS = "RELAY_REQUEST_HEADER_KEYS";

    /**
     * trace level
     */
    public static final int TRACE_LEVEL_DEFAULT = 0; // WARNING, ERROR, FATAL인 경우 에러로깅
    public static final int TRACE_LEVEL_INFO = 1; // INFO 수준의 LOGGING을 수행한다.
    public static final int TRACE_LEVEL_DEBUG = 2; // DEBUG 수준의 송수신전문 및 에러 메인처리내용의 모든수준의 로깅을 수행한다.
    public static final int TRACE_LEVEL_TRACE = 3; // TRACE 수준의 송수신전문 및 에러 메인처리내용의 모든수준의 로깅을 수행한다.

	/**
	 * http version
	 */
    public static final String HTTP_VERSION_1_0 = "1.0";
    public static final String HTTP_VERSION_1_1 = "1.1";
    public static final String HTTP_VERSION_2_0 = "2.0";

    public static final String HTTP_VERSION_FULL_1_1 = "HTTP_1_1";
    public static final String HTTP_VERSION_FULL_1_0 = "HTTP_1_0";

    //어댑터 그룹정보
    private String adapterGroupName;
    private String adapterName;
    private String messageEncode;
    private String messageType;

    //http pool정보
    private int maxTotalConnections;//MAX_TOTAL_CONNECTIONS
    private int maxConnectinoPerHost;//MAX_CONNECTION_PER_HOST


    //어댑터 프라퍼티 정보
    private int connectionTimeout;//CONNECTION_TIMEOUT
    private int timeout;//HTTP_TIME_OUT
    private String contentType;//CONTENT_TYPE
    private String httpType;//HTTP_TYPE
    private String version;//HTTP_VERSION

    private String parameterName = "_message_";//PARAMETER_NAME
    private String responseType;//RESPONSE_TYPE
    private String testCallUrl;//TEST_CALL_URL
    private int traceLevel;//TRACE_LEVEL
    private String url;//URL
    private String urlEncodeUse = "N";//URL_ENCODE_YN
    private long slowTranTime = 2000L;//SLOW_TRAN_TIME

    //여기서 부터 RST 전용
    private String adapterTokenIssuingClientType;//ADAPTER_TOKEN_ISSUING_CLIENT_TYPE
    private String adapterTokenUse ="N";//ADAPTER_TOKEN_USE_YN
    private String headerGroup;//HEADER_GROUP
    private String headerKeys;//HEADER_KEYS

    private String method;//METHOD  //SOAP 에서만 쓰임

    private String forwardProxyUrl;//FORWARD_PROXY_URL
    private String forwardProxyUse="N";//FORWARD_PROXY_USE_YN

    private String statusValidationSkip="N";//STATUS_VALIDATION_SKIP
    
    private String connectionHeader;//CONNECTION_HEADER(keep-alive, close)
    private String wireLog = "N";//WIRE_LOG_YN
    
    private String adapterRequestFilters; // ADAPTER_REQUEST_FILTERS
    private String adapterResponseFilters; // ADAPTER_RESPONSE_FILTERS
    private String adapterFilterParameters; // ADAPTER_FILTER_PARAMETERS
    private String relayRequestHeaderKeys; // RELAY_REQUEST_HEADER_KEYS


    public HttpClientAdapterContext() {
    }
    public String getAdapterGroupName() {
        return adapterGroupName;
    }

    public void setAdapterGroupName(String adapterGroupName) {
        this.adapterGroupName = adapterGroupName;
    }

    public String getAdapterName() {
        return adapterName;
    }

    public void setAdapterName(String adapterName) {
        this.adapterName = adapterName;
    }

    public String getMessageEncode() {
        return messageEncode;
    }

    public void setMessageEncode(String messageEncode) {
        this.messageEncode = messageEncode;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public int getMaxConnectinoPerHost() {
        return maxConnectinoPerHost;
    }

    public void setMaxConnectinoPerHost(int maxConnectinoPerHost) {
        this.maxConnectinoPerHost = maxConnectinoPerHost;
    }

    public int getMaxTotalConnections() {
        return maxTotalConnections;
    }

    public void setMaxTotalConnections(int maxTotalConnections) {
        this.maxTotalConnections = maxTotalConnections;
    }

    public int getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(int connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getParameterName() {
        return parameterName;
    }

    public void setParameterName(String parameterName) {
        this.parameterName = parameterName;
    }

    public String getResponseType() {
        return responseType;
    }

    public void setResponseType(String responseType) {
        this.responseType = responseType;
    }

    public String getTestCallUrl() {
        return testCallUrl;
    }

    public void setTestCallUrl(String testCallUrl) {
        this.testCallUrl = testCallUrl;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getTraceLevel() {
        return traceLevel;
    }

    public void setTraceLevel(int traceLevel) {
        this.traceLevel = traceLevel;
    }

    public String getHttpType() {
        return httpType;
    }

    public void setHttpType(String httpType) {
        this.httpType = httpType;
    }

    public String getAdapterTokenIssuingClientType() {
        return adapterTokenIssuingClientType;
    }

    public void setAdapterTokenIssuingClientType(String adapterTokenIssuingClientType) {
        this.adapterTokenIssuingClientType = adapterTokenIssuingClientType;
    }

    public String getAdapterTokenUse() {
        return adapterTokenUse;
    }

    public void setAdapterTokenUse(String adapterTokenUse) {
        this.adapterTokenUse = adapterTokenUse;
    }
    public boolean isAdapterTokenUse() {
        if ("Y".equals(adapterTokenUse)) return true;
        return false;
    }

    public String getHeaderGroup() {
        return headerGroup;
    }

    public void setHeaderGroup(String headerGroup) {
        this.headerGroup = headerGroup;
    }

    public String getHeaderKeys() {
        return headerKeys;
    }

    public void setHeaderKeys(String headerKeys) {
        this.headerKeys = headerKeys;
    }

    public String getUrlEncodeUse() {
        return urlEncodeUse;
    }
    public boolean isUrlEncodeUse() {
        if ("Y".equals(urlEncodeUse)) return true;
        return false;
    }

    public void setUrlEncodeUse(String urlEncodeUse) {
        this.urlEncodeUse = urlEncodeUse;
    }

    public long getSlowTranTime() {
        return slowTranTime;
    }

    public void setSlowTranTime(long slowTranTime) {
        this.slowTranTime = slowTranTime;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getForwardProxyUrl() {
        return forwardProxyUrl;
    }

    public void setForwardProxyUrl(String forwardProxyUrl) {
        this.forwardProxyUrl = forwardProxyUrl;
    }

    public String getForwardProxyUse() {
        return forwardProxyUse;
    }
    public boolean isForwardProxyUse() {
        if ("Y".equals(forwardProxyUse)) return true;
        return false;
    }
    public void setForwardProxyUse(String forwardProxyUse) {
        this.forwardProxyUse = forwardProxyUse;
    }

    public String getStatusValidationSkip() {
        return statusValidationSkip;
    }
    public boolean isStatusValidationSkip() {
        if ("Y".equals(statusValidationSkip)) return true;
        return false;
    }

    public void setStatusValidationSkip(String statusValidationSkip) {
        this.statusValidationSkip = statusValidationSkip;
    }
    
	public String getConnectionHeader() {
		return connectionHeader;
	}

	public void setConnectionHeader(String connectionHeader) {
		this.connectionHeader = connectionHeader;
	}

	public String getWireLog() {
		return wireLog;
	}

	public void setWireLog(String wireLog) {
		this.wireLog = wireLog;
	}
	
	public boolean isWireLog() {
		return "Y".equals(wireLog);
	}

	public String getAdapterRequestFilters() {
		return adapterRequestFilters;
	}

	public void setAdapterRequestFilters(String adapterRequestFilters) {
		this.adapterRequestFilters = adapterRequestFilters;
	}

	public String getAdapterResponseFilters() {
		return adapterResponseFilters;
	}

	public void setAdapterResponseFilters(String adapterResponseFilters) {
		this.adapterResponseFilters = adapterResponseFilters;
	}
	
	public String getAdapterFilterParameters() {
		return adapterFilterParameters;
	}
	
	public void setAdapterFilterParameters(String adapterFilterParameters) {
		this.adapterFilterParameters = adapterFilterParameters;
	}

	public String getRelayRequestHeaderKeys() {
		return relayRequestHeaderKeys;
	}

	public void setRelayRequestHeaderKeys(String relayRequestHeaderKeys) {
		this.relayRequestHeaderKeys = relayRequestHeaderKeys;
	}
}
