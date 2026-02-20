package com.eactive.eai.rms.onl.vo;

import java.util.HashMap;

public class AdaptersStatusVO extends MonitorDataVo {

    private static final long serialVersionUID = 7923019414430933138L;

    // initialize in RMS
    private String service = "";

    private HashMap<String,Boolean> adapters = null;
    
    public AdaptersStatusVO(){
    	adapters = new HashMap<String,Boolean>();
    }
    
    public void setAdapter(String adapterName, Boolean status){
    	adapters.put(adapterName, status);
    }
    public boolean getAdapter(String adapterName){
    	if (!adapters.containsKey(adapterName)){
    		return false;
    	}
    	return (Boolean)adapters.get(adapterName);
    }

    /**
     * @return the service
     */
    public String getService() {
        return service;
    }

    /**
     * @param service the service to set
     */
    public void setService(String service) {
        this.service = service;
    }
    
    public HashMap getAdaptersStatus(){
    	return this.adapters;
    }
    public String toString(){
    	StringBuffer sb = new StringBuffer();
    	sb.append("[AdaptersStatusVO:");
    	for(String key : adapters.keySet()){
    		sb.append(key+"="+adapters.get(key)+",");
    	}
    	sb.append("]");
    	return sb.toString();
    }

}
