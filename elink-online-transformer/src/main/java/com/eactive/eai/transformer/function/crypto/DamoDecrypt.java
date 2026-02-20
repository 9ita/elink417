package com.eactive.eai.transformer.function.crypto;

import java.util.Stack;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nfunk.jep.ParseException;
import org.nfunk.jep.function.PostfixMathCommand;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.transformer.function.DamoManager;
import com.penta.scpdb.ScpDbAgent;
import com.penta.scpdb.ScpDbAgentException;

public class DamoDecrypt extends PostfixMathCommand {
	
	private static final Log logger = LogFactory.getLog(DamoDecrypt.class);
	
	public static final String PROP_GROUP    = "Damo";
    public static final String PROP_KEY1     = "config.path";
    
    public DamoDecrypt() {
        numberOfParameters = 1;
    }

    public void run(Stack inStack) throws ParseException, ScpDbAgentException {
    	checkStack(inStack);

        Object p1 = inStack.pop();
        String value = null;
        
        if (p1 instanceof byte[]) {
        	value = new String((byte[]) p1).trim();
        } else if (p1 instanceof String) {
        	value = ((String) p1).trim();
        } else {
            throw new ParseException("Invalid parameter type");
        }
        
        PropManager manager = PropManager.getInstance();
        String iniFilePath = null;
        // ��ȣȭ
        try {
        	iniFilePath = manager.getProperty(PROP_GROUP,PROP_KEY1);
        	if(iniFilePath == null) {
        		throw new Exception("Property not set (PROP_GROUP=" +PROP_GROUP+", PROP_KEY=" + PROP_KEY1 +")");
        	}
	        DamoManager damoManager = DamoManager.getInstance();
	        ScpDbAgent agt = damoManager.getScpDbAgent();
	        
//	        ScpDbAgent agt = new ScpDbAgent();
//	        int ret = agt.AgentInit(iniFilePath);
	        
	        if(agt == null) {
	        	damoManager.initScpDbAgent();
	        	logger.error("ScpDbAgent init error");
//	        	throw new Exception("ScpDbAgent init failed."); 
	        }
	        
	        byte[] ctx = agt.AgentCipherCreateContextServiceID("CBS", "Account");
	        String strDec = agt.AgentCipherDecryptString(ctx, value);
	        
	        logger.debug("descrypt str : " + strDec);
	        
	        inStack.push(strDec);  
    	} catch (ScpDbAgentException e1) {
    		logger.error("DamoDecrypt error", e1);
    		throw e1;
    	} catch (Exception e) {
    		logger.error("DamoDecrypt error", e);
    		throw new ParseException(e.getMessage());
		}  
    }
}