package com.eactive.eai.common.session.ipfinder;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.Logger;
import org.apache.ignite.spi.discovery.tcp.ipfinder.vm.TcpDiscoveryVmIpFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DefaultIpFinder extends TcpDiscoveryVmIpFinder {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    public DefaultIpFinder() {
        this.setShared(true);

        EAIServerManager eaiServerManager = EAIServerManager.getInstance();
        String localServerName = eaiServerManager.getLocalServerName();

        PropManager pManager = PropManager.getInstance();
        String instanceLocalGroup = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, localServerName, "DEFAULT");
        // ipFinder
        List<String> lists = new ArrayList<>();
        for (String key : EAIServerManager.getInstance().getAllServer().keySet()) {
            EAIServerVO vo = EAIServerManager.getInstance().getEAIServer(key);
            if ("ALL".equals(key))
                continue;
            int discoverPort = vo.getCacheRemotePort();
            String instanceGroup = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, key, "DEFAULT");

            // 서버그룹별 Cluster 분리
            if (instanceLocalGroup.equals(instanceGroup)) {
                String server = null;
                boolean isGW = Arrays.stream(System.getProperty("spring.profiles.active", "").split(","))
                        .map(String::trim)
                        .anyMatch(profile -> profile.equalsIgnoreCase("GW"));

                // 서버정보의 IP가 시스템과 다른 ip로 설정되면 기동이 안되는 문제
                if (localServerName.equals(key) && !isGW) {
                    server = "127.0.0.1:" + discoverPort;
                } else {
                    server = vo.getAddress() + ":" + discoverPort;
                }
                lists.add(server);
                if (logger.isWarn()) {
                    logger.warn("ipFind key= " + key + ", lists = " + server + ", instanceLocalGroup ="
                            + instanceLocalGroup);
                }
            }
        }
        setAddresses(lists);
    }

}
