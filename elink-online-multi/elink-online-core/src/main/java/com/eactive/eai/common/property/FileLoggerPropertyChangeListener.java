package com.eactive.eai.common.property;

import com.eactive.eai.common.util.LogKeys;
import com.eactive.eai.common.util.Logger;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class FileLoggerPropertyChangeListener implements PropertyChangeListener {

	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Override
	public void propertyChange(PropertyChangeEvent evt) {

		PropManager prptManager = PropManager.getInstance();
		PropGroupVO propGroupVO = (PropGroupVO)evt.getSource();
		String loggerNames = prptManager.getProperty(LogKeys.LOGGER_INFO, LogKeys.LOGGER_LIST);
		
		if ( loggerNames != null && 
				loggerNames.contains( propGroupVO.getName() ) ) {
			
			if ( logger.isDebugEnabled() ) {
				logger.debug("FileLoggerPropertyChangeListener propertyChange() " + propGroupVO.getName() );			
			}
			Logger.setLoggerLevel(propGroupVO.getName());
		}
		if (  propGroupVO.getName().equals(LogKeys.IGNITE) ) {
			if ( logger.isDebugEnabled() ) {
				logger.debug("FileLoggerPropertyChangeListener propertyChange() " + propGroupVO.getName() );
			}
			Logger.setLoggerLevel(propGroupVO.getName());
		}
		if (propGroupVO.getName().equals(LogKeys.APPENDER_SENTRY)){
			if ( logger.isDebugEnabled() ) {
				logger.debug("FileLoggerPropertyChangeListener propertyChange() " + propGroupVO.getName() );
			}
			Logger.setSentryFilterLevel(propGroupVO.getName());
		}
	}

	@Override
    public boolean equals(Object obj) {
        return obj instanceof FileLoggerPropertyChangeListener;
    }
	
}
