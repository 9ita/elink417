package com.eactive.eai.common.session.ipfinder;

import com.eactive.eai.adapter.socket2.common.Env;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.Logger;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ignite.internal.kubernetes.connection.KubernetesServiceAddressResolver;
import org.apache.ignite.kubernetes.configuration.KubernetesConnectionConfiguration;
import org.apache.ignite.spi.IgniteSpiException;
import org.apache.ignite.spi.discovery.tcp.ipfinder.TcpDiscoveryIpFinderAdapter;

import java.net.InetSocketAddress;
import java.util.*;
import java.util.stream.Collectors;

public class CanaryKubernetesIpFinder extends TcpDiscoveryIpFinderAdapter {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    private final KubernetesConnectionConfiguration cfg;


    public CanaryKubernetesIpFinder() throws Exception {
        if (Env.isWindows() || !BooleanUtils.toBoolean(System.getProperty("scalable", "false"))) {
            throw new Exception("check scalable ");
        }
        this.setShared(true);
        EAIServerManager mgr = EAIServerManager.getInstance();
        EAIServerVO vo = mgr.getEAIServer(mgr.getLocalServerName());
        int discoveryPort = vo.getCacheRemotePort();

        PropManager pManager = PropManager.getInstance();
        //			// https://kubernetes.default.svc.cluster.local:443/api/v1/namespaces/card/endpoints/card-channel-runtime
        String nameSpace = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_NAMESPACE, "");
        String serviceName = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_SERVICENAME, "");
        String masterUrl = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_MASTERURL, "");
        String accountToken = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_ACCOUNTTOKEN, "");
        String includeNotReady = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_INCLUDENOTREADY, "true");
        String previewText = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_PREVIEWTEXT, "-canary");


        boolean includeNotReadyAddress = true;
        KubernetesConnectionConfiguration kubernetesCfg = new KubernetesConnectionConfiguration();
        if (StringUtils.isNotBlank(nameSpace)) {
            kubernetesCfg.setNamespace(nameSpace.trim());
        }
        if (mgr.getLocalServerName().indexOf("primary")  < 0){ //primary가 없으면
            if (StringUtils.isNotBlank(serviceName+previewText)) {
                kubernetesCfg.setServiceName(serviceName.trim()+previewText.trim());
            }
        }else{
            if (StringUtils.isNotBlank(serviceName)) {
                kubernetesCfg.setServiceName(serviceName.trim());
            }
        }

        if (StringUtils.isNotBlank(masterUrl)) {
            kubernetesCfg.setMasterUrl(masterUrl.trim());
        }
        if (StringUtils.isNotBlank(accountToken)) {
            kubernetesCfg.setAccountToken(accountToken.trim());
        }
        try {
            includeNotReadyAddress = Boolean.valueOf(includeNotReady);
        } catch (Exception e) {
        }

        kubernetesCfg.setDiscoveryPort(discoveryPort);

        kubernetesCfg.setIncludeNotReadyAddresses(includeNotReadyAddress);

        // Preview 설정 포함 여부에 따른 IP Finder 초기화
        this.cfg = kubernetesCfg;

    }

    // Kubernetes 서비스의 IP 주소를 탐색하여 InetSocketAddress 목록으로 반환
    @Override
    public Collection<InetSocketAddress> getRegisteredAddresses() throws IgniteSpiException {
        try {
            // KubernetesServiceAddressResolver를 사용하여 서비스 IP 주소 탐색
            Collection<InetSocketAddress> serviceAddresses = new KubernetesServiceAddressResolver(cfg)
                    .getServiceAddresses()
                    .stream()
                    .map(addr -> new InetSocketAddress(addr, cfg.getDiscoveryPort()))
                    .collect(Collectors.toCollection(ArrayList::new));

            return serviceAddresses;
        } catch (Exception e) {
            throw new IgniteSpiException("Failed to resolve addresses for Kubernetes configuration: " + cfg, e);
        }
    }

    @Override
    public void registerAddresses(Collection<InetSocketAddress> collection) throws IgniteSpiException {

    }

    @Override
    public void unregisterAddresses(Collection<InetSocketAddress> collection) throws IgniteSpiException {

    }
}
