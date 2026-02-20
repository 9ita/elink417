package com.eactive.eai.adapter;

import com.eactive.eai.inbound.processor.GWErrorVO;

public class GWException extends Exception {
	private GWErrorVO vo;

	public GWException(GWErrorVO vo, String msg) {
		super(msg);
		this.vo = vo;
	}

	public GWException(String msg) {
		this(null, msg);
	}

	public GWException(Throwable cause) {
		super(cause);
	}

	public GWException(String msg, Throwable cause) {
		super(msg, cause);
	}
	
	public GWErrorVO getExceptionVo() {
		return this.vo;
	}
}