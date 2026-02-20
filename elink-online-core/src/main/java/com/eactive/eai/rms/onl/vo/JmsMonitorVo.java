package com.eactive.eai.rms.onl.vo;

import java.util.Arrays;
import java.util.HashMap;

public class JmsMonitorVo extends MonitorDataVo{

    private HashMap data = new HashMap();
    
    private String queueName ;
    private String info[] = new String[9];
    
    /**
     * UDP 통신할때 에만 사용한다.
     * @return the queueName
     */
    public String getUdpQueueName() {
        return queueName;
    }

    /**
     * UDP 통신 할때 에만 사용한다.
     * @param queueName the queueName to set
     */
    public void setUdpQueueName(String queueName) {
        this.queueName = queueName;
    }

    /**
     * UDP 통신할때 에만 사용한다.
     * @return the info
     */
    public String[] getUdpInfo() {
        return info;
    }

    /**
     * UDP 통신할때 에만 사용한다.
     * @param info the info to set
     */
    public void setUdpInfo(String[] info) {
        this.info = info;
    }

    /**
     * 전체 HashMap 데이터를 리턴한다.
     * @return the data
     */
    public HashMap getData() {
        return data;
    }

    /**
     * 전체 데이터를 업데이트한다.
     * @param data the data to set
     */
    public void setData(HashMap data) {
        this.data = data;
    }
    
    /**
     * Queue name 에 해당하는 정보 리스트를 리턴한다.
     * @param name
     * @return
     */
    public String[] getJmsVo( String name ) {
        return (String[])data.get(name);
    }
    
    /**
     * Queue name 에 해당하는 정보 리스트를 업데이트 한다.
     * @param name
     * @param info
     */
    public void setArrayData( String name, String[] info ) {
        data.put(name, info);        
    }

	@Override
	public String toString() {
		return "JmsMonitorVo [data=" + data + ", queueName=" + queueName + ", info=" + Arrays.toString(info) + "]";
	}
    
    
    
    
}
