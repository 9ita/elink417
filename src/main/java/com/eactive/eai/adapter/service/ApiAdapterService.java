//package com.eactive.eai.adapter.service;
//
//import com.eactive.eai.adapter.AdapterGroupVO;
//import com.eactive.eai.adapter.AdapterPropManager;
//import com.eactive.eai.adapter.AdapterVO;
//import com.eactive.eai.adapter.Keys;
//import com.eactive.eai.adapter.http.HttpMemoryLogger;
//import com.eactive.eai.adapter.http.HttpMethodType;
//import com.eactive.eai.adapter.http.dynamic.HttpAdapterServiceSupport;
//import com.eactive.eai.common.exception.ExceptionUtil;
//import com.eactive.eai.common.message.MessageType;
//import com.eactive.eai.common.util.CommonLib;
//import com.eactive.eai.common.util.Logger;
//import com.eactive.eai.inbound.action.ActionFactory;
//import com.eactive.eai.inbound.action.RequestAction;
//import com.eactive.eai.inbound.processor.Processor;
//import com.eactive.eai.message.StandardMessageUtil;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.node.ObjectNode;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.time.StopWatch;
//import org.apache.mina.common.ByteBuffer;
//import org.json.simple.JSONObject;
//import org.json.simple.JSONValue;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Service;
//import org.springframework.util.AntPathMatcher;
//
//import javax.servlet.ServletInputStream;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import java.net.URLDecoder;
//import java.util.*;
//
//@Service
//public class ApiAdapterService extends HttpAdapterServiceSupport {
//    static Logger logger = Logger.getLogger(Logger.LOGGER_ADAPTER);
//
//    public static final String HEADER_GROUP = "HEADER_GROUP";
//    // HEADER_GROUP JSON에 추가할 항목 정의, 없으면 전체 header 추가
//    public static final String HEADER_KEYS = "HEADER_KEYS";
//    public static final String PROPERTIES_NAME_HTTP_REQUEST_METHOD = "httpRequestMethod";
//
//    private static final String JSON_CONTENT_TYPE = "application/json";
//    private static final String JSON_FIELD_NAME = "json-body";
//    private static final String FILE_GROUP_NAME = "image-file";
//    private static final String UPLOAD_ROOT_PATH = "UPLOAD_ROOT_PATH";
//
//    public String callApi(HttpServletRequest request, HttpServletResponse response, Properties httpProp, AdapterGroupVO adapterGroupVO, AdapterVO adapterVO, Properties transactionProp) throws Exception {
//        int traceLevel = 0;
//
//        AdapterPropManager manager = null;
//        String adptGrpName = adapterGroupVO.getName();
//        String adptName = adapterVO.getName();
//
//
//        String urlDecodeYn = httpProp.getProperty(URL_DECODE_YN, "N");
//        String encode = StringUtils.defaultIfBlank(adapterGroupVO.getMessageEncode(), "UTF-8");
//
//        String traceLevelTemp = httpProp.getProperty(TRACE_LEVEL, "0");
//        String relayRequestHeaderKeys = httpProp.getProperty(HEADER_KEYS);
//        String headerGroupName = httpProp.getProperty(HEADER_GROUP);
//
//        boolean isParameterType = false;
//        String message = null;
//
//        String paramValue = null;
//        String adptMsgType = null;
//
//        transactionProp.put(INBOUND_METHOD, request.getMethod());
//        transactionProp.put(INBOUND_URI, request.getRequestURI());
//        transactionProp.put(INBOUND_HEADER, getHeaders(request));
//        if (StringUtils.equals(adapterVO.getAdapterGroupVO().getType(), Keys.TYPE_REST)
//                || StringUtils.equals(adapterVO.getAdapterGroupVO().getType(), Keys.TYPE_HTTP_CUSTOM)) {
//            // /api/v1/public/getUserInfo.svc
//            String extUrl = StringUtils.removeStart(request.getRequestURI(), request.getContextPath());
//            transactionProp.put(INBOUND_EXTURI, extUrl);
//        } else {
//            transactionProp.put(INBOUND_EXTURI, getExtUri(request));
//        }
//        transactionProp.put(Processor.REQUEST_ACTION, adapterVO.getAdapterGroupVO().getRefClass());
//        transactionProp.put(API_PATH, httpProp.getProperty(API_PATH, ""));
//        transactionProp.put(PRE_FILTERS, httpProp.getProperty(PRE_FILTERS, ""));
//        transactionProp.put(POST_FILTERS, httpProp.getProperty(POST_FILTERS, ""));
//        transactionProp.put(PROPERTIES_NAME_HTTP_REQUEST_METHOD, request.getMethod());
//        transactionProp.put(ALLOW_IP, httpProp.getProperty(ALLOW_IP, ""));
//
//        try {
//            traceLevel = Integer.parseInt(traceLevelTemp);
//        } catch (Exception e) {
//            traceLevel = 0;
//        }
//
//        StopWatch stopWatch = new StopWatch();
//        stopWatch.start();
//
//        logger.debug("시작 >> encode = [" + encode + "]");
//
//        switch (HttpMethodType.getValue(request.getMethod())) {
//            case GET:
//            case DELETE:
//                isParameterType = true;
//                break;
//            case POST:
//            case PUT:
//                if (StringUtils.contains(request.getContentType(), "application/x-www-form-urlencoded")) {
//                    isParameterType = true;
//                } else {
//                    isParameterType = false;
//                }
//                break;
//            default:
//                break;
//        }
//
//        if (isParameterType) {
//            paramValue = request.getQueryString();
//            if (paramValue == null)
//                paramValue = "";
//            if (traceLevel >= 3) {
//                HttpMemoryLogger.txlog(adptGrpName + adptName,
//                        "RECV " + "[" + paramValue + "]" + CommonLib.getDumpMessage(paramValue));
//            }
//
//            // json으로 변환
//            StringBuilder sb = new StringBuilder();
//            sb.append("{");
//            Map<String, String[]> paramMap = assignParameterMap(request, adptGrpName, adptName, null, transactionProp);
//            int i = 0;
//            for (Map.Entry<String, String[]> entry : paramMap.entrySet()) {
//                if (i > 0) {
//                    sb.append(",");
//                }
//                sb.append("\"").append(entry.getKey()).append("\":");
//                String[] values = entry.getValue();
//                if (values.length > 1) {
//                    // ["111", "222"]
//                    sb.append("[");
//                    for (int j = 0; j < values.length; j++) {
//                        if (j > 0) {
//                            sb.append(",");
//                        }
//                        sb.append("\"").append(JSONValue.escape(values[j])).append("\"");
//                    }
//                    sb.append("]");
//                } else {
//                    sb.append("\"").append(JSONValue.escape(values[0])).append("\"");
//                }
//
//                i++;
//            }
//
//            sb.append("}");
//
//            paramValue = sb.toString();
//        } else {
//            ServletInputStream sis = request.getInputStream();
//            ByteBuffer bb = ByteBuffer.allocate(1024).setAutoExpand(true);
//            int i = 0;
//            byte[] cbuf = new byte[1024];
//            while ((i = sis.read(cbuf, 0, 1024)) != -1) {
//                if (i == 1024) {
//                    bb.put(cbuf);
//                } else {
//                    byte[] tail = new byte[i];
//                    System.arraycopy(cbuf, 0, tail, 0, i);
//                    bb.put(tail);
//                }
//            }
//            byte[] data = new byte[bb.position()];
//            bb.position(0);
//            bb.get(data);
//            paramValue = new String(data, encode);
//
//            if (traceLevel >= 3) {
//                HttpMemoryLogger.txlog(adptGrpName + adptName,
//                        "RECV " + "[" + paramValue + "]" + CommonLib.getDumpMessage(paramValue));
//            }
//        }
//
//        if (paramValue == null) { // parameter가 없는 경우때문에 처리
//            paramValue = "";
//        }
//
//        if (logger.isDebug()) {
//            logger.debug("HttpAdapterServiceRest] RECV (" + adptGrpName + ") = [" + paramValue + "]\n"
//                    + CommonLib.getDumpMessage(paramValue));
//        }
//
//        if ("Y".equals(urlDecodeYn) && isParameterType) {
//            message = URLDecoder.decode(paramValue);
//        } else {
//            message = paramValue;
//        }
//
//        if (logger.isDebug()) {
//            String[] msgArgs = new String[2];
//            msgArgs[0] = adptGrpName;
//            msgArgs[1] = message;
//            String resMsg = ExceptionUtil.make("RICEAIAHA005", msgArgs);
//            logger.debug(resMsg);
//        }
//
//
//        adptMsgType = adapterVO.getAdapterGroupVO().getMessageType();
//        HttpHeaders responseHeaders = new HttpHeaders();
//        responseHeaders.setContentType(MediaType.valueOf("application/json;charset=" + encode));
//
//
//        // HEADER_GROUP 셋팅
//        if (MessageType.JSON.equals(adptMsgType) && StringUtils.isNotBlank(headerGroupName)
//                && StringUtils.isNotBlank(relayRequestHeaderKeys)) {
//            JSONObject jsonMessage = (JSONObject) JSONValue.parse(message);
//            JSONObject headerJson = new JSONObject();
//            if (StringUtils.equalsIgnoreCase(relayRequestHeaderKeys, "ALL")) {
//                for (Enumeration<String> e = request.getHeaderNames(); e.hasMoreElements(); ) {
//                    String key = e.nextElement();
//                    headerJson.put(key, request.getHeader(key));
//                }
//            } else {
//                String[] relayKeyArr = org.springframework.util.StringUtils
//                        .tokenizeToStringArray(relayRequestHeaderKeys, ",");
//
//                for (String key : relayKeyArr) {
//                    String headerValue = request.getHeader(key);
//                    if (StringUtils.isNotBlank(headerValue)) {
//                        headerJson.put(key, headerValue);
//                    }
//                }
//            }
//
//            if (headerJson.size() > 0) {
//                jsonMessage.put(headerGroupName, headerJson);
//                message = jsonMessage.toJSONString();
//            }
//        }
//
//        if (message == null) {
//            message = "";
//        }
//
//        // 로컬 서비스 호출 ,encoding 처리 추가
//        String result = (String) service(adptGrpName, adptName, message, transactionProp, request, response);
//
//        if (logger.isDebug()) {
//            logger.debug("HttpAdapterServiceRest] result " + encode + " (" + adptGrpName + ") = [" + result + "]");
//        }
//
//        stopWatch.stop();
//
//        /**
//         * 헤더 그룹 명이 셋팅되어 있고 응답 전문에 해당 그룹명으로 존재하면 Http Header 에 셋팅
//         */
//        if (MessageType.JSON.equals(adptMsgType) && StringUtils.isNotBlank(headerGroupName)) {
//            ObjectMapper mapper = new ObjectMapper();
//            ObjectNode rootNode = (ObjectNode) mapper.readTree(result);
//            JsonNode headerGroup = rootNode.get(headerGroupName);
//            if (headerGroup != null) {
//                for (Iterator<String> it = headerGroup.fieldNames(); it.hasNext();) {
//                    String name = it.next();
//                    String value = headerGroup.get(name).asText();
//                    response.addHeader(name, value);
//                }
//                rootNode.remove(headerGroupName);
//                result = mapper.writeValueAsString(rootNode);
//            }
//        }
//
//        return result;
//    }
//
//
//    private Map<String, String[]> assignParameterMap(HttpServletRequest request, String adptGrpName, String adptName,
//                                                     Object requestBytes, Properties prop) {
//        // PathVariable 체크
//        if (StringUtils.equalsAnyIgnoreCase(request.getMethod(), HttpMethod.GET.name(), HttpMethod.DELETE.name())
//                && StringUtils.isBlank(request.getQueryString())) {
//            try {
//                String actionName = prop.getProperty(Processor.REQUEST_ACTION);
//                RequestAction action = ActionFactory.createAction(actionName);
//                action.setAdapterInfo(adptGrpName, adptName, prop);
//                String[] keys = action.perform(requestBytes);
//                String requestPath = keys[0];
//
//                // PathVariable 지원 추가
//                String ruledPath = StandardMessageUtil.getMatchedKey(requestPath, actionName);
//                if (!StringUtils.equals(requestPath, ruledPath) && StringUtils.contains(ruledPath, "{")) {
//                    Map<String, String> paramMap = new AntPathMatcher().extractUriTemplateVariables(ruledPath,
//                            requestPath);
//                    if (paramMap != null && paramMap.size() > 0) {
//                        Map<String, String[]> returnMap = new HashMap<>();
//                        for (String key : paramMap.keySet()) {
//                            if (StringUtils.equalsIgnoreCase(key, "method")) {
//                                continue;
//                            }
//                            returnMap.put(key, new String[] { paramMap.get(key) });
//                        }
//
//                        return returnMap;
//                    }
//                }
//            } catch (Exception e) {
//                logger.error(e.getMessage());
//            }
//        }
//
//        return request.getParameterMap();
//    }
//
//    private Properties getHeaders(HttpServletRequest request) {
//        Properties prop = new Properties();
//
//        Enumeration<String> headerNames = request.getHeaderNames();
//        while (headerNames.hasMoreElements()) {
//            String key = headerNames.nextElement();
//            String value = request.getHeader(key);
//            prop.setProperty(key, value);
//        }
//
//        return prop;
//    }
//
//    private String getExtUri(HttpServletRequest request) {
//        String orgUri = request.getRequestURI().replaceAll(request.getContextPath(), "");
//        String uri = getExtUri(orgUri, 3);
//        if (uri != null && uri.trim().length() > 0) {
//            return "/" + uri;
//        } else {
//            return "";
//        }
//    }
//
//    private static String getExtUri(String url, int length) {
//        String[] urls = url.split("/");
//        List<String> newUrls = new ArrayList<>();
//        Collections.addAll(newUrls, urls);
//        return StringUtils.join(newUrls.subList(length, urls.length).toArray(), "/");
//    }
//
//    @Override
//    @Deprecated
//    public void service(String adptGrpName, String adptName, HttpServletRequest request, HttpServletResponse response) {
//
//    }
//}
