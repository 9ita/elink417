package com.eactive.eai.rms.client.dao;

import java.util.Properties;

/**
 * The Interface RmsPropertiesDAO.
 * <ul>
 * <li>1. Function :모니터링 관리 화면의 프로퍼티 관리 화면에서 입력한 내용들을 로딩 합니다. </li>
 * <li>2. Summary :Monitoring 프로퍼티 그룹과 Monitoring{IP} 형태의 프로퍼티 그룹의 모든 프로퍼티를 로딩 합니다. </li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @author  : $Author: 박기섭 $
 * @version : $Revision: 1.4 $
 */
public interface RmsPropertiesDAO {

    public Properties getProperties();

    public String getLocalMBeanServerPort();

}
