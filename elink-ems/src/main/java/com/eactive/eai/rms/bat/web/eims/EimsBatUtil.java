package com.eactive.eai.rms.bat.web.eims;

public class EimsBatUtil {

//	private static Logger logger = Logger.getLogger(EimsBatUtil.class);
	
    public EimsBatUtil() { }

    public static boolean isStrEmpty(String chkStr) {
    	if( chkStr == null || chkStr.trim().isEmpty() ) {
    		return true;
    	}
    	return false; 
    }
	
}
