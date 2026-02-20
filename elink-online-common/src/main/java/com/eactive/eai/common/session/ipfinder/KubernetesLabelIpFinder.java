package com.eactive.eai.common.session.ipfinder;

import com.eactive.eai.adapter.socket2.common.Env;
import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.Logger;
import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.Configuration;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.openapi.models.V1Pod;
import io.kubernetes.client.openapi.models.V1PodList;
import io.kubernetes.client.util.ClientBuilder;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ignite.spi.IgniteSpiException;
import org.apache.ignite.spi.discovery.tcp.ipfinder.TcpDiscoveryIpFinderAdapter;

import java.net.InetSocketAddress;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class KubernetesLabelIpFinder extends TcpDiscoveryIpFinderAdapter {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    private String namespace;
    private int port;
    private Map<String, String> labels;

    public KubernetesLabelIpFinder() throws Exception {
        if (Env.isWindows() || !BooleanUtils.toBoolean(System.getProperty("scalable", "false"))) {
            throw new Exception("check scalable ");
        }
        this.setShared(true);
        this.labels = new HashMap<String,String>() ;
        EAIServerManager mgr = EAIServerManager.getInstance();
        EAIServerVO vo = mgr.getEAIServer(mgr.getLocalServerName());
        this.port = vo.getCacheRemotePort();

        PropManager pManager = PropManager.getInstance();
        // https://kubernetes.default.svc.cluster.local:443/api/v1/namespaces/card/endpoints/card-channel-runtime
        String nameSpace       = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_NAMESPACE, "");
//        String serviceName     = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_SERVICENAME, "");
//        String masterUrl       = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_MASTERURL, "");
//        String accountToken    = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_ACCOUNTTOKEN, "");
//        String includeNotReady = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_INCLUDENOTREADY, "true");
//        String includePreview  = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_INCLUDEPREVIEW, "false");
//        String previewText     = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_PREVIEWTEXT, "-preview");
        String label           = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.SESSION_MANAGER_KUBERNETES_LABEL, "");


        this.labels = new HashMap<String, String>();
        if (StringUtils.isNotBlank(nameSpace)) {
            this.namespace = nameSpace.trim();
        }
        if (StringUtils.isNotBlank(label)) {
            final Map<String, String> queryLabels = new HashMap<>();
            Arrays.stream(label.split(";")).forEach(str -> {
                String[] split = str.split("=");
                String key = StringUtils.trim(split[0]);
                String value = StringUtils.trim(split[1]);
                if (value.startsWith("$")) {
                    boolean isMaching = false;
                    //ex) rollouts-pod-template-hash=$KUBPODNAME[12,10]  : [] 안에 offset,length
                    Matcher matcher = Pattern.compile("\\$(.*)\\[[ ]*([0-9]+)[ ]*,[ ]*([0-9]+)[ ]*\\][ ]*").matcher(value);
                    if (matcher.find()) {
                        isMaching = true;
                        try {
                            value = System.getProperty(StringUtils.trim(matcher.group(1)));
                            int offset = Integer.parseInt(StringUtils.trim(matcher.group(2)));
                            int length = offset + Integer.parseInt(StringUtils.trim(matcher.group(3)));
                            value = value.substring(offset, length);
                        } catch (Exception e) {
                            value = System.getProperty(value.substring(1));
                        }
                    }
                    if (!isMaching) {
                        //ex) rollouts-pod-template-hash=$KUBPODNAME#-([0-9a-zA-Z]{9,10})-#  : ##안에 regexp
                        matcher = Pattern.compile("\\$(.*)#(.*)#[ ]*").matcher(value);
                        if (matcher.find()) {
                            isMaching = true;
                            try {
                                value = System.getProperty(StringUtils.trim(matcher.group(1)));
                                String reg = StringUtils.trim(matcher.group(2));
                                Matcher subMatcher = Pattern.compile(reg).matcher(value);
                                if (subMatcher.find()) {
                                    value = subMatcher.group(1);
                                }
                            } catch (Exception e) {
                                value = System.getProperty(value.substring(1));
                            }
                        }
                    }
                    if (!isMaching) {
                        value = System.getProperty(value.substring(1));
                    }
                }
                queryLabels.put(key, value);
            });
            if (logger.isDebug()) {
                logger.debug(" >>>>Ignite <<< LABEL label = " + queryLabels);
            }
            this.labels = queryLabels;
        }

        String registeredAddresses = getRegisteredAddresses().stream()
                .map(InetSocketAddress::toString)
                .collect(Collectors.joining(","));
        logger.warn(">> Use KubernetesLabelIpFinder ipfinder : " + registeredAddresses);

    }



    @Override
    public Collection<InetSocketAddress> getRegisteredAddresses() throws IgniteSpiException{
        Collection<InetSocketAddress> ipAddresses = new ArrayList<>();

        // Construct label selector
        StringBuilder labelSelector = new StringBuilder();
        for (Map.Entry<String, String> entry : labels.entrySet()) {
            if (labelSelector.length() > 0) {
                labelSelector.append(",");
            }
            labelSelector.append(entry.getKey()).append("=").append(entry.getValue());
        }

        try {
            ApiClient client = ClientBuilder.cluster().build();
            Configuration.setDefaultApiClient(client);

            CoreV1Api api = new CoreV1Api();
            V1PodList list = api.listNamespacedPod(
                    namespace,
                    null,
                    null,
                    null,
                    null,
                    labelSelector.toString(),
                    null,
                    null,
                    null,
                    null,
                    null
            );

            for (V1Pod pod : list.getItems()) {
                String ip = pod.getStatus().getPodIP();
                if (ip != null && !ip.isEmpty()) {
                    ipAddresses.add(new InetSocketAddress(ip,port));
                }
            }
        } catch (Exception e) {
            throw new IgniteSpiException("Error fetching pods: " + e.getMessage(), e);
        }
        return ipAddresses;
    }

    @Override
    public void registerAddresses(Collection<InetSocketAddress> addrs) throws IgniteSpiException {

    }

    @Override
    public void unregisterAddresses(Collection<InetSocketAddress> addrs) throws IgniteSpiException {

    }
}

