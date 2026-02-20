package com.eactive.eai.common.logger;

import com.eactive.eai.common.util.ApplicationContextProvider;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@PropertySource("/WEB-INF/env.properties")
public class GwAdditionalLoggerManager {
	
	@Value("${logger.gwadditional.logger:}")
	private String loggerGwAdditionalLogger;
	
	
	private final List<GwAdditionalLogger> gwAddtionLoggerList = new CopyOnWriteArrayList<GwAdditionalLogger>();;
	private volatile boolean initialized = false;

	public List<GwAdditionalLogger> getGwAddtionLoggerList() {
		return gwAddtionLoggerList;
	}

	@PostConstruct
	public synchronized void init() {
		if (initialized) {
			return;
		}
		if (!StringUtils.isBlank(loggerGwAdditionalLogger) ) {
			String[] split = loggerGwAdditionalLogger.split(",");
			for (String log : split) {
				try {
					Class cl = Class.forName(log);
					GwAdditionalLogger gwAdditionalLogger = (GwAdditionalLogger)cl.newInstance();
					gwAddtionLoggerList.add(gwAdditionalLogger);
				} catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
					e.printStackTrace();
				}
			}
		}
		initialized = true;
	}

	public static GwAdditionalLoggerManager getInstance() {
		return ApplicationContextProvider.getContext().getBean(GwAdditionalLoggerManager.class);
	}
}
