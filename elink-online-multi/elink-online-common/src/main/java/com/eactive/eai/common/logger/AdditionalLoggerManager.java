package com.eactive.eai.common.logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.util.ApplicationContextProvider;

@Component
@PropertySource("/WEB-INF/env.properties")
public class AdditionalLoggerManager {

	@Value("${logger.additional.logger:}")
	private String loggerAdditionalLogger;


	private final List<AdditionalLogger> addtionLoggerList = new CopyOnWriteArrayList<AdditionalLogger>();
	private volatile boolean initialized = false;

	public List<AdditionalLogger> getAddtionLoggerList() {
		return new ArrayList<AdditionalLogger>(addtionLoggerList);
	}

	@PostConstruct
	public synchronized void init() {
		if (initialized) {
			return;
		}
		if (!StringUtils.isBlank(loggerAdditionalLogger)) {
			String[] split = loggerAdditionalLogger.split(",");
			for (String log : split) {
				try {
					Class<?> cl = Class.forName(log);
					AdditionalLogger additionalLogger = (AdditionalLogger)cl.newInstance();
					addtionLoggerList.add(additionalLogger);
				} catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
					e.printStackTrace();
				}
			}
		}
		initialized = true;
	}

	public static AdditionalLoggerManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(AdditionalLoggerManager.class);
	}
}

