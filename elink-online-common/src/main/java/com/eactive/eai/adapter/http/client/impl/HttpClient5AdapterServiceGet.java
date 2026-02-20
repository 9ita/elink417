package com.eactive.eai.adapter.http.client.impl;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.Properties;

import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.net.URIBuilder;

import com.eactive.eai.adapter.AdapterErrorCodeThreadLocal;
import com.eactive.eai.adapter.http.HttpMemoryLogger;
import com.eactive.eai.adapter.http.client.HttpClient5AdapterServiceSupport;
import com.eactive.eai.adapter.http.client.HttpClient5ResponseVO;
import com.eactive.eai.adapter.http.client.HttpClient5TempPropVO;
import com.eactive.eai.common.util.CommonLib;
import com.eactive.eai.common.util.MessageUtil;
import com.eactive.eai.message.service.InterfaceMapper;

public class HttpClient5AdapterServiceGet extends HttpClient5AdapterServiceSupport {
	private static final boolean LOG_NEW_BODY = true; // body 데이터가 조작되는지 여부
	
	public Object execute(Properties prop, Object data, Properties tempProp) throws Exception {
		HttpClient5TempPropVO tempPropVo = super.setting(prop, tempProp);
		boolean isAsync = false;
		if (RESPONSE_TYPE_ASYNC.equals(context.getResponseType())) {
			isAsync = true;
		}

		String sendData = "";
		if (data instanceof String) {
			sendData = java.net.URLEncoder.encode((String) data,context.getMessageEncode());
		} else if (data instanceof byte[]) {
			sendData = java.net.URLEncoder.encode(new String((byte[]) data, context.getMessageEncode()),context.getMessageEncode());
		}

		ContentType contentTypeObj ;
		if (StringUtils.isNotEmpty(context.getContentType())) {
			//주석이유 : ContentType.create에서 "application/json;charset=UTF-8" 이런 형태면 오류발생
			contentTypeObj = ContentType.create(context.getContentType(), context.getMessageEncode());
		}else{
			contentTypeObj = ContentType.APPLICATION_JSON;
		}

		HttpGet method = new HttpGet(tempPropVo.getChangeUrl());
		// POST 요청 본문 설정
		if (sendData != null) {
			URIBuilder uriBuilder = new URIBuilder(tempPropVo.getChangeUrl());
			if (isAsync) {
				uriBuilder.addParameter("type", "async");
			}
			uriBuilder.addParameter(context.getParameterName(), sendData);
			URI fullUri = uriBuilder.build();
			method.setUri(fullUri);
		}

		if (tempPropVo.getAdapterHeaders() != null) {
			for (String key : tempPropVo.getAdapterHeaders().keySet()) {
				method.setHeader(key, tempPropVo.getAdapterHeaders().get(key));
			}
		}
		AdapterErrorCodeThreadLocal.setRequestHeader(tempProp.getProperty(InterfaceMapper.SEND_RECV_DIVISION),method);
		if (logger.isInfoEnabled()) {
			logger.info("" + CONTENT_TYPE_KEY + "(" + contentTypeObj + ")");
		}

		configureHttpClient(RequestConfig.custom(), tempPropVo, method);

		int status = -1;

		try {
			if (logger.isDebug() && tempPropVo.isTestCallYn()) {
				logger.debug(
						"SEND (" + context.getAdapterGroupName() + ") = [" + sendData + "]");
				logger.debug("SEND (" + context.getAdapterGroupName() + ") = "
						+ CommonLib.getDumpMessage(sendData));
			}
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"SEND [" + sendData + "]" + CommonLib.getDumpMessage(sendData));
			}

			String responseCharSet = null;
			byte[] responseMessage = null;
			try {
				HttpClient5ResponseVO response = executeHttpClient5(this.client, method, null, null, tempProp,
						LOG_NEW_BODY);
				status = response.getStatus();
				responseMessage = response.getMessageBytes();
				if (responseMessage != null) {
					ContentType contentType = ContentType.parse(response.getContentType());
					String charset = (contentType != null && contentType.getCharset() != null)
							? contentType.getCharset().toString()
							: null;
					responseCharSet = getResponseCharSet(charset, context.getAdapterGroupName());
				}
			} catch (ConnectException e) {
				if (logger.isDebug() && tempPropVo.isTestCallYn()) {
					logger.debug("HttpClient5AdapterServicePost] responseType =" + context.getResponseType());
				}
				throw e;
			}

			stopWatch.stop();

			if (!context.isStatusValidationSkip()) {
				if (status >= 400 && status < 500) {
					String errMsg = String.format(
							"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
							status, context.getAdapterGroupName(), context.getAdapterName(), tempPropVo.getChangeUrl(), "post", responseMessage);
					throw new Exception(errMsg);
				} else if (status != HttpStatus.SC_OK) {
					String errMsg = String.format(
							"http receive status fail value=%d adapterName=%s.%s uri=%s method=%s  response Data=%s",
							status, context.getAdapterGroupName(), context.getAdapterName(), tempPropVo.getChangeUrl(), "post", responseMessage);
					throw new Exception(errMsg);
				}
			}

			if (isAsync && stopWatch.getTime() > context.getSlowTranTime() && (logger.isWarn())) {
				logger.warn("URL[" + tempPropVo.getChangeUrl() + "] lazy async response time = "
						+ stopWatch.toString() + " responseMessage=" + new String(responseMessage, context.getMessageEncode()));
			}

			responseMessage = getEncodingConvert(responseCharSet, context.getAdapterGroupName(), responseMessage);

			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.txlog(context.getAdapterGroupName() + context.getAdapterName(),
						"RECV [" + new String(responseMessage, context.getMessageEncode()) + "]"
								+ CommonLib.getDumpMessage(responseMessage));
			}
			if (MessageUtil.isBytesMessage(context.getMessageType())) {
				return responseMessage;
			} else {
				return new String(responseMessage, context.getMessageEncode());
			}

		} catch (SocketTimeoutException ste) { // Read Timeout :: HttpClient 3.1일 경우
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"SocketTimeoutException : " + ste.toString(), ste);
			}
			if (logger.isError()) {
				logger.error("SocketTimeoutException : " + ste.toString(), ste);
			}
			throw ste;
		} catch (ConnectException ce) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"Connection Exception : " + ce.toString(), ce);
			}
			if (logger.isError()) {
				logger.error("Connection Exception : " + ce.toString(), ce);
			}
			throw ce;
		} catch (Exception e) {
			if (context.getTraceLevel() >= 3) {
				HttpMemoryLogger.error(context.getAdapterGroupName() + context.getAdapterName(),
						"Exception : " + e.toString(), e);
			}
			if (logger.isError()) {
				logger.error("Exception : " + e.toString(), e);
			}
			throw e;
		}
	}
}