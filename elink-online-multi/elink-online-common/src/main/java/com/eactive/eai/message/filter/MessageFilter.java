package com.eactive.eai.message.filter;

import java.io.Serializable;

import com.eactive.eai.message.StandardMessage;

public interface MessageFilter extends Serializable {
	public StandardMessage doFilter(StandardMessage message); 
}
