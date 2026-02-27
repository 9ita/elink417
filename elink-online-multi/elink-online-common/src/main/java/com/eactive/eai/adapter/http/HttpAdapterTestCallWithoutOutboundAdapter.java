package com.eactive.eai.adapter.http;

import com.eactive.eai.adapter.*;
import com.eactive.eai.adapter.http.client.HttpClientAdapterContext;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.testcall.TestCallException;
import com.eactive.eai.common.testcall.TestCallManager;
import com.eactive.eai.common.testcall.TestCallSupport;
import com.eactive.eai.common.util.Logger;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.Timeout;

import java.util.Properties;

public class HttpAdapterTestCallWithoutOutboundAdapter extends TestCallSupport
{
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    
    public boolean isAlive() throws TestCallException
    {
		String testCallUrl ="";
        try {
	        AdapterVO vo = this.getAdapterInfo();
	        AdapterPropManager manager = AdapterPropManager.getInstance();
	        Properties prop = manager.getProperties(vo.getPropGroupName());

	        testCallUrl = (String)prop.get(HttpClientAdapterContext.TEST_CALL_URL);

			//testcall 설정
	        Properties testCallProp  = PropManager.getInstance().getProperties(TestCallManager.PROP_GROUP);
	        String responseType      = testCallProp.getProperty(TestCallManager.RESPONSE_TYPE, "SYNC");
			String connectionTimeout = testCallProp.getProperty(TestCallManager.CONNECTION_TIMEOUT, "3000");
			String httpTimeout       = testCallProp.getProperty(TestCallManager.HTTP_TIME_OUT, "5000");
			int iConnectionTimeout = 3;
			try{
				iConnectionTimeout = Integer.parseInt(connectionTimeout);
			}catch(NumberFormatException n){

			}

			int iHttpTimeout = 5;
			try{
				iHttpTimeout = Integer.parseInt(httpTimeout);
			}catch(NumberFormatException n){

			}

			//logger.debug("HttpAdapterTestCallWithoutOutboundAdapter URL]["+testCallUrl+"]");
			// RequestConfig 설정: Connection Timeout 및 Read Timeout 추가
			RequestConfig requestConfig = RequestConfig.custom()
					.setConnectTimeout(Timeout.ofSeconds(iConnectionTimeout)) // Connection Timeout 설정
					.setResponseTimeout(Timeout.ofSeconds(iHttpTimeout)) // Read Timeout 설정
					.build();

			// HttpClient를 단건 거래용으로 생성
			try (CloseableHttpClient httpClient = HttpClients.custom().setDefaultRequestConfig(requestConfig).build()) {
				// GET 요청 생성
				HttpGet request = new HttpGet(testCallUrl);
				// 요청 실행 및 응답 받기
				try (CloseableHttpResponse response = httpClient.execute(request)) {
					// 응답 코드 확인
					if (response.getCode() != 200){
						logger.warn("HttpAdapterTestCallWithoutOutboundAdapter] URL :" + testCallUrl +", Response Code: " + response.getCode() );
						throw new Exception("URL :" + testCallUrl +", status "+response.getCode()+" error " );
					}
					// 응답 내용 읽기
					String responseBody = EntityUtils.toString(response.getEntity());
					logger.debug("HttpAdapterTestCallWithoutOutboundAdapter] URL :" + testCallUrl +", Response Body: " + responseBody);
				}
			}
			return true;
		} catch(Exception e) {
			logger.error("HttpAdapterTestCallWithoutOutboundAdapter] URL : " + testCallUrl +" Error - "+e.getClass().getName()+" : "+e.getMessage());
			return false;
		}
    }

	@Override
	public boolean isAlwaysCheck() {
		return true;
	}
} 
