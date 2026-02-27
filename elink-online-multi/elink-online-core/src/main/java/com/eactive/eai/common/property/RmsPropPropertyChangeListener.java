package com.eactive.eai.common.property;

import com.eactive.eai.common.util.Logger;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.lang.reflect.Method;

public class RmsPropPropertyChangeListener implements PropertyChangeListener {

	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Override
	public void propertyChange(PropertyChangeEvent evt) {

		PropManager prptManager = PropManager.getInstance();
		PropGroupVO propGroupVO = (PropGroupVO)evt.getSource();

		if ( propGroupVO != null && "RMS_PROPS".equals(propGroupVO.getName()) ) {
			
			if ( logger.isDebugEnabled() ) {
				logger.debug("RmsPropPropertyChangeListener propertyChange() " + propGroupVO.getName() );			
			}
			try{
	        	Class clazz = Class.forName("com.eactive.eai.rms.client.context.RmsContext");
	        	//Object factory = clazz.newInstance();
				Method method = clazz.getMethod("getInstance");
				//ClassPathXmlApplicationContext context = (ClassPathXmlApplicationContext)method.invoke(null,null);
				ClassPathXmlApplicationContext context = (ClassPathXmlApplicationContext)method.invoke(null);
				context.refresh();
			}catch(Exception e){
				logger.error("RmsPropPropertyChangeListener propertyChange() error " + propGroupVO.getName() , e );	
			}
		}
	}

	@Override
    public boolean equals(Object obj) {
        return obj instanceof RmsPropPropertyChangeListener;
    }
	
}
