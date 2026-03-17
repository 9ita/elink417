package com.eactive.eai.common;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JsonView 에서 Null 값을 변경하는 모듈
 *
 */
public class CustomObjectMapper extends ObjectMapper{
	private static final long serialVersionUID = 1L;

	public CustomObjectMapper() {
		getSerializerProvider().setNullValueSerializer(new NullToEmptyStringSerializer());
	}
}
