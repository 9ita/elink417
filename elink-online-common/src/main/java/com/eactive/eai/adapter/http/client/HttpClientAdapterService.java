
package com.eactive.eai.adapter.http.client;

import java.util.Properties;

public interface HttpClientAdapterService {
	public Object execute(Properties prop, Object message, Properties tempProp) throws Exception;
	public void close();
	public void init(String adapterName, int maxTotalConnections, int maxHostConnections);
	public void init(HttpClientAdapterContext context);
	
	public void customizeBeforeCall(Object method, HttpClientAdapterVO vo, Properties adapterProp, Properties relayProp)
			throws Exception;

	public Object customizeAfterCall(Object responseMsg, Object method, HttpClientAdapterVO vo, Properties adapterProp,
			Properties relayProp) throws Exception;
}
