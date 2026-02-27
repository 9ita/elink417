package com.eactive.eai.rms.onl.vo;

import java.util.List;

public class SmsVO extends MonitorDataVo {

    /**
     * {@see com.eactive.eai.rms.common.datasource.ServiceType#getKey()}
     */
    private String service;

    // ¸Þ½ÃÁö
    private List<String> message;

    /**
     * @return the service
     */
    public String getService() {
        return service;
    }

    /**
     * @param service
     *            the service to set
     */
    public void setService(String service) {
        this.service = service;
    }

    /**
     * @return the message
     */
    public List<String> getMessage() {
        return message;
    }

    /**
     * @param list
     *            the message to set
     */
    public void setMessage(List<String> list) {
        this.message = list;
    }

	@Override
	public String toString() {
		return "SmsVO [service=" + service + ", message=" + message + "]";
	}

}
