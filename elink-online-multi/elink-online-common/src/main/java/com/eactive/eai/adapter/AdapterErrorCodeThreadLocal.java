package com.eactive.eai.adapter;

import com.ext.eai.common.stdmessage.STDMessageKeys;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;

import jakarta.servlet.http.HttpServletResponse;

public class AdapterErrorCodeThreadLocal {
    private static final ThreadLocal<String> contextHolder = new ThreadLocal<String>();
    public static final String HTTP_KEY ="ADAPTER_ERROR_CODE";

    public static void setErrorCode(String errorCode){
        contextHolder.set(errorCode);
    }
    public static String getErrorCode(){
        if (true) return null;// 동작안하도록 하기 위해서
        return contextHolder.get();
    }
    public static void clearErrorCode(){
        contextHolder.remove();
    }

    public static void setRequestHeader(String sendRecv, HttpUriRequestBase method){
        if (StringUtils.isNotBlank(sendRecv)){
            if (STDMessageKeys.SEND_RECV_CD_RECV.equals(sendRecv)){
                String errorCode = AdapterErrorCodeThreadLocal.getErrorCode();
                if (StringUtils.isNotEmpty(errorCode)){
                    method.setHeader(AdapterErrorCodeThreadLocal.HTTP_KEY,errorCode);
                }
                clearErrorCode();
            }
        }
    }
    public static void setHeader(HttpServletResponse response){
        String errorCode = AdapterErrorCodeThreadLocal.getErrorCode();
        if (StringUtils.isNotEmpty(errorCode)){
            response.addHeader(AdapterErrorCodeThreadLocal.HTTP_KEY,errorCode);
        }
        clearErrorCode();
    }
    public static void setHeader(org.springframework.http.HttpHeaders responseHeaders){
        String errorCode = AdapterErrorCodeThreadLocal.getErrorCode();
        if (StringUtils.isNotEmpty(errorCode)){
            responseHeaders.add(AdapterErrorCodeThreadLocal.HTTP_KEY,errorCode);
        }
        clearErrorCode();
    }
}
