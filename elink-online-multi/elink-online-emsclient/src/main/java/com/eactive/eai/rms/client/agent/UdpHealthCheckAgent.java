package com.eactive.eai.rms.client.agent;

import com.eactive.eai.rms.client.SocketClient;
import com.eactive.eai.rms.onl.vo.UdpHealthcheckVO;

public class UdpHealthCheckAgent extends AbstractScheduledAgent {

    private SocketClient socketClient;

    @Override
    public void run() {
        try {
            socketClient.send(new UdpHealthcheckVO());
            logger.debug("SEND UdpHealthcheckVO");
        } catch (Exception e) {
            logger.error("ERROR UdpHealthcheckVO", e);
        }
    }

    public void setSocketClient(SocketClient socketClient) {
        this.socketClient = socketClient;
    }
}
