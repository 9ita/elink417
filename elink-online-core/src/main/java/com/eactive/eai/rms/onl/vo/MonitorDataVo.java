package com.eactive.eai.rms.onl.vo;

import java.io.Serializable;

/**
 * The Class MonitorDataVo.
 * <ul>
 * <li>1. Function : UDP/IP로 모니터링 서버로 송수신 되는 모든 객체의 super class입니다.</li>
 * <li>2. Summary :UDP/IP로 모니터링 서버로 송수신 되는 모든 객체는 이 클래스를 상속 받아야 합니다. </li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @author  : $Author: 박기섭 $
 * @version : $Revision: 1.2 $
 */
public abstract class MonitorDataVo implements Serializable {

	/** The hostname. */
	private String hostName;

	/** The inst name. */
	private String instanceName;

	/** The category. */
	private String category;

	/**
	 * Gets the host name.
	 * 
	 * @return the host name
	 */
	public String getHostName() {
		return hostName;
	}

	/**
	 * Sets the host name.
	 * 
	 * @param hostName the new host name
	 */
	public void setHostName(String hostName) {
		this.hostName = hostName;
	}

	/**
	 * Gets the inst name.
	 * 
	 * @return the inst name
	 */
	public String getInstanceName() {
		return instanceName;
	}

	/**
	 * Sets the inst name.
	 * 
	 * @param instName the new inst name
	 */
	public void setInstanceName(String instName) {
		this.instanceName = instName;
	}

	/**
	 * Gets the category.
	 * 
	 * @return the category
	 */
	public String getCategory() {
		return category;
	}

	/**
	 * Sets the category.
	 * 
	 * @param category the new category
	 */
	public void setCategory(String category) {
		this.category = category;
	}

	/**
	 * Instantiates a new monitor data vo.
	 */
	public MonitorDataVo() {
	}

}
