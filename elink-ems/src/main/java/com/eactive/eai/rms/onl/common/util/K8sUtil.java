package com.eactive.eai.rms.onl.common.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.models.V1Pod;
import io.kubernetes.client.openapi.models.V1PodList;
import io.kubernetes.client.util.Config;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.eactive.eai.rms.onl.common.service.OnlAgentUtilServiceImpl;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.Configuration;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.openapi.models.V1EndpointAddress;
import io.kubernetes.client.openapi.models.V1EndpointSubset;
import io.kubernetes.client.openapi.models.V1Endpoints;
import io.kubernetes.client.util.ClientBuilder;

public class K8sUtil {
   private static final Logger logger = Logger.getLogger(K8sUtil.class);
   
    public static List<Map<String, String>> getServerInfoByK8sUrl(String namespace, String serviceName, int port, String extUrl) throws Exception {
       
       List<Map<String, String>> resultList = getServerInfoByK8sApi(namespace,serviceName);
       
       for (Map<String,String> map : resultList) {
          String EAISEVRINSTNCNAME = map.get("EAISEVRINSTNCNAME");
          String EAISEVRIP = map.get("EAISEVRIP"); 
          Map<String, String> serverInfo = new HashMap<>();

          serverInfo.put(OnlAgentUtilServiceImpl.FIELD_URL, "http://" + EAISEVRIP + ":" + port + extUrl);
          serverInfo.put(OnlAgentUtilServiceImpl.FIELD_INST_NAME, EAISEVRINSTNCNAME);
          map.putAll(serverInfo);
       }
       
       return resultList;
    }
    public static List<Map<String, String>> getServerInfoByK8sApi(String namespace, String serviceName) throws Exception {
       
       logger.info("K8sAgentUtilService getServerInfoByK8sApi start.");
       
       List<Map<String, String>> resultList = new ArrayList<>();
       
       try {
          ApiClient client = ClientBuilder.cluster().build();
          Configuration.setDefaultApiClient(client);
          
          if (StringUtils.isBlank(namespace)) {
             throw new RuntimeException("Can't find kubernetes_namespace in Engine Property");
          }
          if (StringUtils.isBlank(serviceName)) {
             throw new RuntimeException("Can't find kubernetes_servicename in Engine Property");
          }
          
          logger.info("getServerInfoByK8sApi Codes [ namespace: " + namespace + ", serviceName:" + serviceName + " ]");
          
          V1Endpoints endpoints = new CoreV1Api().readNamespacedEndpoints(serviceName, namespace, null);
          
          for (V1EndpointSubset subset : endpoints.getSubsets()) {
             for (V1EndpointAddress address : subset.getAddresses()) {
                Map<String, String> serverInfo = new HashMap<>();
                serverInfo.put("EAISEVRINSTNCNAME", address.getTargetRef().getName());
                serverInfo.put("EAISEVRIP", address.getIp());
                resultList.add(serverInfo);
             }
          }
          
          logger.info("getServerInfoByK8sApi resultList [ " + resultList.toString() + " ]");
          
       } catch (Exception e) {
          logger.error(e);
          throw new RuntimeException("K8S Mode로 AgentUtilService를 기동중 실패하였습니다.", e);
       }
       
       return resultList;
    }

   public static List<String> getServerInfoByK8sApi(String namespace, Map<String, String> labels) throws Exception {
      ApiClient client = ClientBuilder.cluster().build();
      Configuration.setDefaultApiClient(client);

      CoreV1Api api = new CoreV1Api();

      // Construct label selector
      StringBuilder labelSelector = new StringBuilder();
      for (Map.Entry<String, String> entry : labels.entrySet()) {
         if (labelSelector.length() > 0) {
            labelSelector.append(",");
         }
         labelSelector.append(entry.getKey()).append("=").append(entry.getValue());
      }

      try {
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

         List<String> podIPs = new ArrayList<>();
         for (V1Pod pod : list.getItems()) {
            String ip = pod.getStatus().getPodIP();
            if (ip != null && !ip.isEmpty()) {
               podIPs.add(ip);
            }
         }
         return podIPs;
      } catch (ApiException e) {
         throw new Exception("Error fetching pods: " + e.getResponseBody(), e);
      }
   }
    
}