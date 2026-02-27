package com.eactive.eai.common.stdmessage;

import com.eactive.eai.common.util.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
@PropertySource("/WEB-INF/env.properties")
public class STDMessageMapperFactory {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Value("${stdmessage.mapper.class:com.eactive.eai.common.stdmessage.DefaultSTDMessageMapper}")
	private String tempClassName;

	static private String className;

	static private STDMessageMapper instance = null;

	static private Object lock = new Object();
	@PostConstruct
	public void init(){
		STDMessageMapperFactory.className = tempClassName;
	}

	public static STDMessageMapper getMapper(){
		if (instance == null){
			synchronized(lock) {
				try {
					Class cl = Class.forName(className);
					instance = (STDMessageMapper) cl.newInstance();
				} catch (Exception e) {
					logger.error("STDMessageMapperFactory class init error, use default - "+ className, e);
					instance = new DefaultSTDMessageMapper();
				}
			}
		}
		return instance;
	}
}
