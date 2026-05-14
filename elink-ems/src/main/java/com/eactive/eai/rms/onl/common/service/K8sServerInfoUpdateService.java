package com.eactive.eai.rms.onl.common.service;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.data.entity.onl.server.EAIServer;
import com.eactive.eai.rms.bap.manage.comm.property.BapPropertyDao;
import com.eactive.eai.rms.bap.manage.comm.server.BapServerService;
import com.eactive.eai.rms.bat.manage.comm.property.BatPropertyDao;
import com.eactive.eai.rms.bat.manage.comm.server.BatServerService;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.data.entity.onl.property.PropertyService;
import com.eactive.eai.rms.data.entity.onl.server.EAIServerService;
import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.Configuration;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.openapi.models.V1EndpointAddress;
import io.kubernetes.client.openapi.models.V1EndpointSubset;
import io.kubernetes.client.openapi.models.V1Endpoints;
import io.kubernetes.client.util.ClientBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.eactive.eai.rms.onl.common.service.K8sServerInfoUpdateService.SyncMode.DOMAIN;
import static com.eactive.eai.rms.onl.common.service.K8sServerInfoUpdateService.SyncMode.IP;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class K8sServerInfoUpdateService {

    public enum SyncMode {
        IP, DOMAIN
    }

    private final PropertyService onlinePropertyService;
    private final BatPropertyDao batPropertyDao;
    private final BapPropertyDao bapPropertyDao;

    private final EAIServerService eaiServerService;
    private final BatServerService batServerService;
    private final BapServerService bapServerService;

    public void updateOnlineServerInfo(SyncMode syncMode) {

        try {

            // Get k8s config from property
            String namespace = onlinePropertyService.getPrpty2valById("RMIInfo", "kubernetes_namespace");
            String serviceName = onlinePropertyService.getPrpty2valById("RMIInfo", "kubernetes_servicename");
            String defServicePort = onlinePropertyService.getPrpty2valById("RMIInfo", "kubernetes_serviceport");

            // Get serverInfo from k8s API
            List<Map<String, String>> serverListFromK8s = getServerInfoFromK8SAPI(namespace, serviceName, defServicePort, syncMode);
            Set<String> keysFromK8s = serverListFromK8s.stream().map(map -> map.get("eaiSevrInstncName")).collect(Collectors.toSet());

            List<EAIServer> serverListFromDb = eaiServerService.selectEaiServerIpList();
            Set<String> keysFromDb = serverListFromDb.stream().map(EAIServer::getEaisevrinstncname).collect(Collectors.toSet());

            log.info("Now Datasource: " + DataSourceContextHolder.getDataSourceType().getName() + " params: " + serverListFromK8s.toString());

            // saveAll from k8s
            eaiServerService.saveAll(
                    serverListFromK8s.stream().filter(k8s -> !keysFromDb.contains(k8s.get("eaiSevrInstncName"))).map(this::mapToEntity).collect(Collectors.toSet())
            );

            // deleteAll not exists in k8s
            eaiServerService.deleteAll(
                    serverListFromDb.stream().filter(entity -> !keysFromK8s.contains(entity.getId())).collect(Collectors.toSet())
            );

            // Send Command
            Map<Boolean, List<Map<String, String>>> partitioned =
                    serverListFromK8s.stream()
                            .collect(Collectors.partitioningBy(row -> keysFromDb.contains(row.get("eaiSevrInstncName"))));

            OnlAgentUtilServiceImpl agentUtilService = (OnlAgentUtilServiceImpl) ApplicationContextProvider.getContext().getBean("onlAgentUtilService");

            List<Map<String, String>> reloadTarget = partitioned.get(Boolean.TRUE);
            List<Map<String, String>> removeTarget = partitioned.get(Boolean.FALSE);

            log.debug("K8sServerInfoUpdateJob] Reload Targets: " + reloadTarget.toString());
            log.debug("K8sServerInfoUpdateJob] Remove Targets: " + removeTarget.toString());

            for (Map<String, String> reload : reloadTarget) {
                try {
                    HashMap broadcast = agentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.eaiserver.ReloadEAIServerCommand", reload.get("eaiSevrInstncName")));
                    log.info("K8sServerInfoUpdateJob] BroadCast Reload Command Result: " + broadcast.toString());
                } catch (Exception e) {
                    log.error("K8sServerInfoUpdateJob] BroadCast Reload Command Fail!!!: ", e);
                }
            }

            for (Map<String, String> remove : removeTarget) {
                try {
                    HashMap broadcast = agentUtilService.broadcast(new CommonCommand("com.eactive.eai.agent.eaiserver.RemoveEAIServerCommand", remove.get("eaiSevrInstncName")));
                    log.info("K8sServerInfoUpdateJob] BroadCast Remove Command Result: " + broadcast.toString());
                } catch (Exception e) {
                    log.error("K8sServerInfoUpdateJob] BroadCast Remove Command Fail!!!: ", e);
                }
            }
            // Send Command End

        } catch (Exception skipped) {
            log.error("(skipped) updateOnlineServerInfo Failed.", skipped);
        }

    }

    private EAIServer mapToEntity(Map<String, String> map) {
        EAIServer insServer = new EAIServer();
        insServer.setEaisevrinstncname(map.get("eaiSevrInstncName"));
        insServer.setEaisevrip(map.get("eaiSevrIp"));
        insServer.setSevrlsnportname(map.get("sevrLsnPortName"));
        insServer.setFlovrsevrname(map.get("flovrSevrName"));
        insServer.setHostname(map.get("hostName"));
        insServer.setCloudrouterurl("");
        return insServer;
    }

    public void updateBatServerInfo(SyncMode syncMode) {

        try {
            // Get k8s config from property
            List<Map<String, Object>> rmiInfoDetail = batPropertyDao.propertyDetail(new HashMap<String,Object>() {{
                put("prptyGroupId", "RMIInfo");
            }});

            String namespace = (String) rmiInfoDetail.stream().filter(row -> row.get("PRPTYID").equals("kubernetes_namespace")).map(row -> row.get("PRPTYDETAIL")).findAny().orElseThrow(() -> new RuntimeException(""));
            String serviceName = (String) rmiInfoDetail.stream().filter(row -> row.get("PRPTYID").equals("kubernetes_servicename")).map(row -> row.get("PRPTYDETAIL")).findAny().orElseThrow(() -> new RuntimeException(""));
            String defServicePort = (String) rmiInfoDetail.stream().filter(row -> row.get("PRPTYID").equals("kubernetes_serviceport")).map(row -> row.get("PRPTYDETAIL")).findAny().orElseThrow(() -> new RuntimeException(""));

            // Get serverInfo from k8s API
            List<Map<String, String>> paramMapList = getServerInfoFromK8SAPI(namespace, serviceName, defServicePort, syncMode);

            // Delete & Insert
            batServerService.transactionMergeBatServerList(paramMapList);

        } catch (Exception skipped) {
            log.error("(skipped) updateBatServerInfo Failed.", skipped);
        }

    }

    public void updateBapServerInfo(SyncMode syncMode) {

        try {
            // Get k8s config from property
            List<Map<String, Object>> rmiInfoDetail = bapPropertyDao.propertyDetail(new HashMap<String,Object>() {{
                put("prptyGroupId", "RMIInfo");
            }});

            String namespace = (String) rmiInfoDetail.stream().filter(row -> row.get("PRPTYID").equals("kubernetes_namespace")).map(row -> row.get("PRPTYDETAIL")).findAny().orElseThrow(() -> new RuntimeException(""));
            String serviceName = (String) rmiInfoDetail.stream().filter(row -> row.get("PRPTYID").equals("kubernetes_servicename")).map(row -> row.get("PRPTYDETAIL")).findAny().orElseThrow(() -> new RuntimeException(""));
            String defServicePort = (String) rmiInfoDetail.stream().filter(row -> row.get("PRPTYID").equals("kubernetes_serviceport")).map(row -> row.get("PRPTYDETAIL")).findAny().orElseThrow(() -> new RuntimeException(""));

            // Get serverInfo from k8s API
            List<Map<String, String>> paramMapList = getServerInfoFromK8SAPI(namespace, serviceName, defServicePort, syncMode);

            // Delete & Insert
            bapServerService.transactionMergeBapServerList(paramMapList);

        } catch (Exception skipped) {
            log.error("(skipped) updateBatServerInfo Failed.", skipped);
        }

    }

    private List<Map<String, String>> getServerInfoFromK8SAPI(String namespace, String serviceName, String defServicePort, SyncMode syncMode) throws Exception {

        ApiClient client = ClientBuilder.cluster().build();
        Configuration.setDefaultApiClient(client);

        V1Endpoints endpoints = new CoreV1Api().readNamespacedEndpoints(serviceName, namespace).execute();

        List<Map<String, String>> paramMapList = new ArrayList<>();

        for (V1EndpointSubset subset : endpoints.getSubsets()) {
            for (V1EndpointAddress address : subset.getAddresses()) {

                String eaiSevrInstncName = address.getTargetRef().getName();
                String eaiSevrIp = address.getIp();
//                  String sevrLsnPortName = String.valueOf(subset.getPorts().get(0).getPort()); // RMIInfo의 defaultPort(kubernetes_serviceport) 사용
                String flovrSevrName = "";
                String hostName = address.getTargetRef().getName();

                Map<String, String> paramMap = new HashMap<>();
                paramMap.put("eaiSevrInstncName", eaiSevrInstncName);
                paramMap.put("sevrLsnPortName", defServicePort);
                paramMap.put("flovrSevrName", flovrSevrName);
                paramMap.put("hostName", hostName);

                if (IP.equals(syncMode)) {
                    paramMap.put("eaiSevrIp", eaiSevrIp);
                } else if (DOMAIN.equals(syncMode)) {
                    paramMap.put("eaiSevrIp", hostName);
                } else {
                    throw new Exception("Invalid JobDataMap value SYNC_MODE: " + syncMode);
                }

                paramMapList.add(paramMap);

            }
        }

        return paramMapList;
    }

}
