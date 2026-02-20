package com.eactive.eai.common.session.ipfinder;

import org.apache.ignite.spi.discovery.tcp.ipfinder.TcpDiscoveryIpFinderAdapter;

public class IpFinderFactory {
    public static TcpDiscoveryIpFinderAdapter createIpFinder(String type) throws Exception {
        TcpDiscoveryIpFinderAdapter ipFinder = null;
        try {
            Class cl = Class.forName(type);
            ipFinder = (TcpDiscoveryIpFinderAdapter)cl.newInstance();
        } catch(Exception e) {
            throw new Exception("Cannot create a Ip Finder Adapter. - "+ type);
        }
        return ipFinder;
    }
}
