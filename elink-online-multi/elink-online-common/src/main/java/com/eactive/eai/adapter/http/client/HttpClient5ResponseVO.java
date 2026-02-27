package com.eactive.eai.adapter.http.client;

import org.apache.hc.core5.http.Header;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HttpClient5ResponseVO {
	private byte[] messageBytes = null;
	private Header[] headers;
	private int status;
	private String contentType;
	private String contentDisposition;
}
