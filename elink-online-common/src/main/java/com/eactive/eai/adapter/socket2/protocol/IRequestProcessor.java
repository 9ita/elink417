package com.eactive.eai.adapter.socket2.protocol;


public interface IRequestProcessor {
	public byte[] handle(byte[] request) throws Exception;
}
