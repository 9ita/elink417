package com.eactive.eai.rms.common.util.callservice;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import org.apache.commons.httpclient.DefaultHttpMethodRetryHandler;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.MultiThreadedHttpConnectionManager;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.springframework.stereotype.Component;

@Component
public class HttpCallService implements SyncAgentCallService {

	public String callService(String ip, String port, String targetUrl, Map<String, String> paramMap) throws Exception {
		int timeout = 5 * 1000;
		String encode = "MS949";

		String url = "http://" + ip + ":" + port + targetUrl;

		PostMethod method = new PostMethod(url);
		method.getParams().setSoTimeout(timeout);
		method
				.getParams()
				.setParameter(HttpMethodParams.RETRY_HANDLER,
						new DefaultHttpMethodRetryHandler(1, false));
		HttpClient mclient = new HttpClient(new MultiThreadedHttpConnectionManager());
		mclient.getParams().setContentCharset(encode);

		for (String key : paramMap.keySet()) {
			String value = paramMap.get(key);
			method.addParameter(key, new String(value.getBytes(encode)));
		}
		String responseMessage = "";
		try {
			int status = mclient.executeMethod(method);
			if (status != 200)
				throw new Exception("fail");
			responseMessage = getResponse(method);
		} catch (Exception e) {
			responseMessage = "error(" + e.getMessage() + ")";
		} finally {
			method.releaseConnection();
		}
		return responseMessage;
	}

	private String getResponse(PostMethod method) throws Exception {
		InputStream instream = null;
		try {
			instream = method.getResponseBodyAsStream();
			if (instream != null) {
				long contentLength = method.getResponseContentLength();
				ByteArrayOutputStream outstream = new ByteArrayOutputStream(
						contentLength <= 0L ? 4096 : (int) contentLength);
				byte buffer[] = new byte[4096];
				int len;
				while ((len = instream.read(buffer)) > 0) {
					outstream.write(buffer, 0, len);
				}
				outstream.close();
				return new String(outstream.toByteArray());
			} else {
				throw new Exception("http receive data null");
			}
		} finally {
			if (instream != null)
				try {
					instream.close();
				} catch (IOException e) {
				}
		}
	}
}
