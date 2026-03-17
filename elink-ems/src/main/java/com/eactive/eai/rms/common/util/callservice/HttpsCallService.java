package com.eactive.eai.rms.common.util.callservice;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.Map.Entry;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.commons.httpclient.DefaultHttpMethodRetryHandler;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.MultiThreadedHttpConnectionManager;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.params.HttpConnectionParams;
import org.apache.commons.httpclient.params.HttpMethodParams;
import org.apache.commons.httpclient.protocol.Protocol;
import org.apache.commons.httpclient.protocol.SecureProtocolSocketFactory;

import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;

public class HttpsCallService implements SyncAgentCallService {

	public String callService(String ip, String port, String targetUrl, Map<String, String> paramMap) throws Exception {
		int timeout = 5 * 1000;
		String encode = "MS949";

		// Always use HTTPS
		String url = "https://" + ip + ":" + port + targetUrl;

		// Register the EasySSLProtocolSocketFactory for HTTPS
		@SuppressWarnings("deprecation")
		Protocol easyHttps = new Protocol("https", new EasySSLProtocolSocketFactory(),
				Integer.parseInt(port));
		Protocol.registerProtocol("https", easyHttps);

		PostMethod method = new PostMethod(url);
		method.getParams().setSoTimeout(timeout);
		method.getParams().setParameter(HttpMethodParams.RETRY_HANDLER, new DefaultHttpMethodRetryHandler(1, false));

		HttpClient mclient = new HttpClient(new MultiThreadedHttpConnectionManager());
		mclient.getParams().setContentCharset(encode);

		for (Entry<String, String> entry : paramMap.entrySet()) {
			String value = entry.getValue();
			method.addParameter(entry.getKey(), new String(value.getBytes(encode)));
		}

		String responseMessage = "";
		try {
			int status = mclient.executeMethod(method);
			if (status != 200)
				throw new EMSRuntimeException("fail");
			responseMessage = getResponse(method);
		} catch (Exception e) {
			responseMessage = "error(" + e.getMessage() + ")";
		} finally {
			method.releaseConnection();
		}
		return responseMessage;
	}

	private String getResponse(PostMethod method) throws IOException {
		try (InputStream instream = method.getResponseBodyAsStream()) {
			if (instream != null) {
				long contentLength = method.getResponseContentLength();
				ByteArrayOutputStream outstream = new ByteArrayOutputStream(
						contentLength <= 0L ? 4096 : (int) contentLength);
				byte[] buffer = new byte[4096];
				int len;
				while ((len = instream.read(buffer)) > 0) {
					outstream.write(buffer, 0, len);
				}
				outstream.close();
				return new String(outstream.toByteArray());
			} else {
				throw new EMSRuntimeException("http receive data null");
			}
		}
	}

	private static class EasySSLProtocolSocketFactory implements SecureProtocolSocketFactory {

		private SSLContext createEasySSLContext() {
			try {
				SSLContext context = SSLContext.getInstance("SSL");
				context.init(null, new TrustManager[] { new EasyX509TrustManager() }, null);
				return context;
			} catch (NoSuchAlgorithmException | KeyManagementException e) {
				throw new EMSRuntimeException(e);
			}
		}

		private SSLSocketFactory getSSLSocketFactory() {
			return createEasySSLContext().getSocketFactory();
		}

		@Override
		public Socket createSocket(String host, int port, InetAddress localAddress, int localPort) throws IOException {
			return getSSLSocketFactory().createSocket(host, port, localAddress, localPort);
		}

		@Override
		public Socket createSocket(String host, int port, InetAddress localAddress, int localPort,
				HttpConnectionParams params) throws IOException {
			if (params == null) {
				throw new IllegalArgumentException("Parameters may not be null");
			}
			int timeout = params.getConnectionTimeout();
			Socket socket = getSSLSocketFactory().createSocket(host, port, localAddress, localPort);
			if (timeout > 0) {
				socket.setSoTimeout(timeout);
			}
			return socket;
		}

		@Override
		public Socket createSocket(String host, int port) throws IOException {
			return getSSLSocketFactory().createSocket(host, port);
		}

		@Override
		public Socket createSocket(Socket socket, String host, int port, boolean autoClose) throws IOException {
			return getSSLSocketFactory().createSocket(socket, host, port, autoClose);
		}
	}

	private static class EasyX509TrustManager implements X509TrustManager {
		@Override
		public void checkClientTrusted(X509Certificate[] chain, String authType) {
			// Trust all clients
		}

		@Override
		public void checkServerTrusted(X509Certificate[] chain, String authType) {
			// Trust all servers
		}

		@Override
		public X509Certificate[] getAcceptedIssuers() {
			return new X509Certificate[0];
		}
	}
}
