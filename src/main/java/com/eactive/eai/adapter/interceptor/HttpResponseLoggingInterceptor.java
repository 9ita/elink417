//package com.eactive.eai.adapter.interceptor;
//
//import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
//import com.eactive.eai.common.TransactionContextKeys;
//import com.eactive.eai.common.util.HttpAdapterExtraLogUtil;
//import org.apache.commons.lang.StringUtils;
//import org.springframework.web.servlet.HandlerInterceptor;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Properties;
//
//public class HttpResponseLoggingInterceptor implements HandlerInterceptor {
//
//    @Override
//    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
//        Properties transactionProp = (Properties) request.getAttribute(TransactionContextKeys.TRANSACTION_PROP);
//        if(transactionProp == null){
//            return;
//        }
//
//        String uuid = transactionProp.getProperty(TransactionContextKeys.TRANSACTION_UUID);
//        String adapterGroupName = transactionProp.getProperty(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
//        String adapterName = transactionProp.getProperty(HttpClientAdapterServiceKey.ADAPTER_NAME);
//        String url = transactionProp.getProperty(HttpClientAdapterServiceKey.INBOUND_EXTURI);
//        String method = transactionProp.getProperty(HttpClientAdapterServiceKey.INBOUND_METHOD);
//
//        if(StringUtils.isBlank(uuid) || StringUtils.isBlank(adapterGroupName)){
//            return;
//        }
//
//        Map<Object, Object> headerMap = new HashMap<>();
//        // 응답 헤더 로깅
//        for (String headerName : response.getHeaderNames()) {
//            String headerValue = response.getHeader(headerName);
//            headerMap.put(headerName, headerValue);
//        }
//
//        int httpStatusCode = response.getStatus();
//        HttpAdapterExtraLogUtil.insertHttpAdapterExtraLog(uuid, 400, adapterGroupName, adapterName, headerMap, url, method, httpStatusCode);
//    }
//
//}