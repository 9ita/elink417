package com.eactive.eai.message.parser;

import com.eactive.eai.message.StandardMessage;

public interface StandardReader {
	/*
		default로 validation 로직 수행
	 */
	public StandardMessage parse(StandardMessage message, Object data) throws Exception;
	
	/*
		isValidationCheck : true 이면 validation 로직수행 (예 : 외부와 통신할경우)
		isValidationCheck : false 이면 validation 로직수행안함 (예 : 복원할경우)
	 */
	public StandardMessage parse(StandardMessage message, Object data, boolean isValidationCheck) throws Exception;
}
