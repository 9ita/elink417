//package com.eactive.eai.custom.lms;
//
//import java.beans.PropertyChangeEvent;
//import java.beans.PropertyChangeListener;
//
//import com.eactive.eai.common.property.PropGroupVO;
//import com.eactive.eai.common.util.Logger;
//
//public class LmsPropertyChangeListener implements PropertyChangeListener {
//
//	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//
//	@Override
//	public void propertyChange(PropertyChangeEvent evt) {
//		PropGroupVO propGroupVO = (PropGroupVO)evt.getSource();
//		if ( propGroupVO.getName().equals( LmsManager.LMS_PROP_GROUP ) ) {
//			if ( logger.isDebugEnabled() ) {
//				logger.debug("LmsPropertyChangeListener propertyChange() " + propGroupVO.getName() );			
//			}
//			LmsLogBuilder.shutdown();
//			LmsLogBuilder.init();
//		}
//	}
//
//	@Override
//    public boolean equals(Object obj) {
//        return obj instanceof LmsPropertyChangeListener;
//    }
//	
//}
