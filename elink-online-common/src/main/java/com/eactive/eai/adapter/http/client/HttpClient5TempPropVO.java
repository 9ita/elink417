
package com.eactive.eai.adapter.http.client;

import java.util.HashMap;

public class HttpClient5TempPropVO {

	protected String changeUrl = null;
	protected boolean testCallYn;

	// client header 값 추가
	protected HashMap<String, String> adapterHeaders = null;

	protected int changeTimeout;


	public String getChangeUrl() {
		return changeUrl;
	}

	public void setChangeUrl(String changeUrl) {
		this.changeUrl = changeUrl;
	}

	public boolean isTestCallYn() {
		return testCallYn;
	}

	public void setTestCallYn(boolean testCallYn) {
		this.testCallYn = testCallYn;
	}

	public HashMap<String, String> getAdapterHeaders() {
		return adapterHeaders;
	}

	public void setAdapterHeaders(HashMap<String, String> adapterHeaders) {
		this.adapterHeaders = adapterHeaders;
	}

	public int getChangeTimeout() {
		return changeTimeout;
	}

	public void setChangeTimeout(int changeTimeout) {
		this.changeTimeout = changeTimeout;
	}
}
