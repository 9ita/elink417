package com.eactive.eai.inbound.processor; 

import java.util.Properties;

public interface Processor 
{ 
    public static final String ADAPTER_GROUP_NAME   = "ADAPTER_GROUP_NAME";
    public static final String ADAPTER_NAME         = "ADAPTER_NAME";
    
    public static final String STD_MESSAGE          = "STD_MESSAGE";
    public static final String REQUEST_ACTION       = "REQUEST_ACTION";
    
    public static final String MESSAGE_TYPE       = "MESSAGE_TYPE";
    
    public static final String TAS_ADAPTER_GROUP_NAME   = "TAS_ADAPTER_GROUP_NAME";
    
    public Object execute(Object message, Properties prop) throws Exception;
    
} 
