package com.eactive.eai.rms.onl.dashboard.controller;

public class MobileMonitorShareMemory {

	private static MobileMonitorShareMemory SINGLETON_INSTANCE = new MobileMonitorShareMemory();
	private String TranCount="내부,ieaapon,0,0,0,0,;대외,ieaapod,0,0,0,0,;공동,ieaapog,0,0,0,0,;DMZ,ieaapoz,0,0,0,0";
	private MobileMonitorShareMemory(){
		
	}
	public static MobileMonitorShareMemory getInstance(){
		if(SINGLETON_INSTANCE == null){
			SINGLETON_INSTANCE = new MobileMonitorShareMemory();
		}
		return SINGLETON_INSTANCE;
	}
	
	public String getTranCount() {
		return this.TranCount;
	}
	
	public void setTranCount(String tranCount) {
		this.TranCount = tranCount;
	}
}