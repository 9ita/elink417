package com.eactive.eai.rms.common.converter;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.eactive.eai.rms.common.scheduler.ui.JobDataUI;
import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class StringToListJobDataUIConverter implements Converter<String, List<JobDataUI>> {

	@Autowired
	private ObjectMapper objectMapper;

	@Override
	public List<JobDataUI> convert(String source) {
		try {
			return objectMapper.readValue(source, new TypeReference<List<JobDataUI>>() {
			});
		} catch (JsonProcessingException e) {
			throw new EMSRuntimeException(e);
		}
	}
}
