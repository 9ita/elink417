package com.eactive.eai.common.session.ipfinder;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.Logger;
import org.apache.ignite.spi.discovery.tcp.ipfinder.multicast.TcpDiscoveryMulticastIpFinder;

import java.util.Properties;

public class MulticastIpFinder extends TcpDiscoveryMulticastIpFinder {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    public MulticastIpFinder() {
        this.setShared(true);
        PropManager pManager = PropManager.getInstance();
        Properties prpty = pManager.getProperties(SessionManager.SESSION_MANAGER_GROUPNAME);
        String mltIp = "230.0.0.1";
        int iPort = 4443;
        if (prpty != null){
            mltIp = prpty.getProperty(SessionManager.SESSION_MANAGER_MULTI_GROUP_IP);
            String sPort = prpty.getProperty(SessionManager.SESSION_MANAGER_MULTI_GROUP_PORT);
            if (sPort != null) {
                try {
                    iPort = Integer.parseInt(sPort);
                } catch (NumberFormatException ex) {
                    iPort = 4443;
                }
            }
        }

        setMulticastGroup(mltIp);
        setMulticastPort(iPort);
    }

}
