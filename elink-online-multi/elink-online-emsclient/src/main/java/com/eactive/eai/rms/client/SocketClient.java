package com.eactive.eai.rms.client;

import com.eactive.eai.rms.onl.vo.MonitorDataVo;

import java.io.IOException;

/**
 * The Interface SocketClient.
 * <ul>
 * <li>1. Function :SocketClient 인터페이스</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @author  : $Author: 박기섭 $
 * @version : $Revision: 1.3 $
 */
public interface SocketClient {

    /**
     * Send.
     * 
     * @param serializable the serializable
     */
    public void send(MonitorDataVo serializable);

    /**
     * Destroy.
     */
    public void destroy();

    public boolean reload();
    public boolean reconnect(String ip) throws IOException;

}
