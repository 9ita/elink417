//package com.eactive.eai.common.util;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Properties;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//import javax.servlet.http.HttpServletResponse;
//
//import org.apache.commons.lang3.StringUtils;
//import org.apache.hc.core5.http.Header;
//
//import com.eactive.eai.adapter.http.client.HttpClientAdapterServiceKey;
//import com.eactive.eai.common.TransactionContextKeys;
//import com.eactive.eai.common.logger.HttpAdapterExtraHeaderVo;
//import com.eactive.eai.common.logger.HttpAdapterExtraLogVo;
//import com.eactive.eai.common.logger.HttpLoggingService;
//import com.eactive.eai.common.logger.async.AsyncHttpLoggingPoolManager;
//import com.eactive.eai.env.ElinkConfig;
//
//public class HttpAdapterExtraLogUtil {
//
//    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//
//    public static void insertHttpAdapterExtraLog(String guid, int serviceProcessNumber, String adapterGroupName, String adapterName, Map<Object, Object> headers, String url, String httpMethod){
//        insertHttpAdapterExtraLog(guid, serviceProcessNumber, adapterGroupName, adapterName, headers, url, httpMethod, 0);
//    }
//
//    public static void insertHttpAdapterExtraLog(String guid, int serviceProcessNumber, String adapterGroupName, String adapterName, Map<Object, Object> headers, String url, String httpMethod, int httpStatus){
//        List<HttpAdapterExtraHeaderVo> headerVoList = convertMapToListOfHttpAdapterExtraHeaderVo(headers);
//        insertHttpAdapterExtraLog(guid, serviceProcessNumber, adapterGroupName, adapterName, headerVoList, url, httpMethod, httpStatus);
//    }
//
//    public static void insertHttpAdapterExtraLog(String guid, int serviceProcessNumber, String adapterGroupName, String adapterName, Header[] headers, String url, String httpMethod){
//        insertHttpAdapterExtraLog(guid, serviceProcessNumber, adapterGroupName, adapterName, headers, url, httpMethod, 0);
//    }
//
//    public static void insertHttpAdapterExtraLog(String guid, int serviceProcessNumber, String adapterGroupName, String adapterName, Header[] headers, String url, String httpMethod, int httpStatus){
//        List<HttpAdapterExtraHeaderVo> headerVoList = convertHeaderToListOfHttpAdapterExtraHeaderVo(headers);
//        insertHttpAdapterExtraLog(guid, serviceProcessNumber, adapterGroupName, adapterName, headerVoList, url, httpMethod, httpStatus);
//    }
//
//    public static void insertHttpAdapterExtraLog(String guid, int serviceProcessNumber, String adapterGroupName, String adapterName, List<HttpAdapterExtraHeaderVo> headerVoList, String url, String httpMethod, int httpStatus){
//        try {
//            HttpAdapterExtraLogVo httpAdapterExtraLogVo = new HttpAdapterExtraLogVo();
//            httpAdapterExtraLogVo.setGuid(guid);
//            httpAdapterExtraLogVo.setServiceProcessNumber(serviceProcessNumber);
//            httpAdapterExtraLogVo.setAdapterGroupName(adapterGroupName);
//            httpAdapterExtraLogVo.setAdapterName(adapterName);
//            httpAdapterExtraLogVo.setUrl(url);
//            httpAdapterExtraLogVo.setHttpMethod(httpMethod);
//            httpAdapterExtraLogVo.setHeaderList(headerVoList);
//            httpAdapterExtraLogVo.setHttpStatus(httpStatus);
//            /**
//             * Header VO에 value가 너무 크면 생략
//             * key가 authorization이면 value hidden 처리
//             */
//            for (HttpAdapterExtraHeaderVo httpAdapterExtraHeaderVo : headerVoList) {
//                String name = httpAdapterExtraHeaderVo.getName();
//                if (StringUtils.isNotBlank(name) && "authorization".equals(name.toLowerCase())) {
//                    httpAdapterExtraHeaderVo.setValue("hidden");
//                }
//                String value = httpAdapterExtraHeaderVo.getValue();
//                if (StringUtils.isNotBlank(value) && value.length() > 400) {
//                    value = value.substring(0, 400) + "...";
//                }
//                httpAdapterExtraHeaderVo.setValue(value);
//            }
//            
//            if(ElinkConfig.isUseAsyncLogging()) {
//                AsyncHttpLoggingPoolManager.getInstance().publish(httpAdapterExtraLogVo);
//            }else {
//                HttpLoggingService service = ApplicationContextProvider.getContext().getBean(HttpLoggingService.class);
//                service.insertHttpAdapterExtraLog(httpAdapterExtraLogVo);
//            }
//        }catch(Throwable th){
//            logger.error("["+guid+"] Insert HTTP Log Error. - " + th.getMessage(), th);
//        }
//    }
//
//
//    public static List<HttpAdapterExtraHeaderVo> convertHeaderToListOfHttpAdapterExtraHeaderVo(Header[] headers) {
//        Set<String> seenNames = new HashSet<>();
//        return Arrays.stream(headers)
//                .filter(header -> seenNames.add(header.getName())) // 중복된 이름을 스킵
//                .map(header -> new HttpAdapterExtraHeaderVo(header.getName(), header.getValue()))
//                .collect(Collectors.toList());
//    }
//
//    public static List<HttpAdapterExtraHeaderVo> convertMapToListOfHttpAdapterExtraHeaderVo(Map<Object, Object> map) {
//        return map.entrySet().stream()
//                .map(entry -> new HttpAdapterExtraHeaderVo(entry.getKey().toString(), entry.getValue().toString()))
//                .collect(Collectors.toList());
//    }
//
//	public static void insertHttpAdapterExtraLog400(HttpServletResponse response, Properties prop) {
//		String uuid = prop.getProperty(TransactionContextKeys.TRANSACTION_UUID);
//		String url = prop.getProperty(HttpClientAdapterServiceKey.INBOUND_EXTURI);
//		String method = prop.getProperty(HttpClientAdapterServiceKey.INBOUND_METHOD);
//		String adapterGroupName = prop.getProperty(HttpClientAdapterServiceKey.ADAPTER_GROUP_NAME);
//		String adapterName = prop.getProperty(HttpClientAdapterServiceKey.ADAPTER_NAME);
//		int httpStatusCode = response.getStatus();
//		Map<Object, Object> headerMap = new HashMap<>();
//        for (String headerName : response.getHeaderNames()) {
//            String headerValue = response.getHeader(headerName);
//            headerMap.put(headerName, headerValue);
//        }
//		insertHttpAdapterExtraLog(uuid, 400, adapterGroupName, adapterName, headerMap, url, method, httpStatusCode);
//	}
//}
