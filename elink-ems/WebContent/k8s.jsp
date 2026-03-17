<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.io.IOException,                                 
java.util.ArrayList,                                 
java.util.List,                                      
java.util.stream.Collectors,                         
org.springframework.http.ResponseEntity,             
org.springframework.stereotype.Controller,           
org.springframework.web.bind.annotation.GetMapping,  
org.springframework.web.bind.annotation.PathVariable,
com.eactive.eai.rms.common.spring.BaseController,    
io.kubernetes.client.openapi.ApiClient,              
io.kubernetes.client.openapi.ApiException,           
io.kubernetes.client.openapi.Configuration,          
io.kubernetes.client.openapi.apis.CoreV1Api,         
io.kubernetes.client.openapi.models.V1Endpoints,     
io.kubernetes.client.openapi.models.V1Service,       
io.kubernetes.client.util.ClientBuilder,
com.fasterxml.jackson.annotation.JsonInclude.Include, 
com.fasterxml.jackson.core.JsonProcessingException,   
com.fasterxml.jackson.databind.DeserializationFeature,
com.fasterxml.jackson.databind.ObjectMapper"%>
<%!
   public static List<String> getServiceEndpoints(String namespace, String serviceName) throws ApiException, IOException {
      ApiClient client = ClientBuilder.cluster().build();
      Configuration.setDefaultApiClient(client);
   
      CoreV1Api api = new CoreV1Api();
      // Get the endpoints for the specified service in the given namespace
      V1Endpoints endpoints = api.readNamespacedEndpoints(serviceName, namespace, null);
   
      List<String> addresses = new ArrayList<>();
      if (endpoints != null && endpoints.getSubsets() != null) {
         endpoints.getSubsets().forEach(subset -> {
            if (subset.getAddresses() != null) {
               subset.getAddresses().forEach(address -> {
                  addresses.add(address.getIp());
               });
            }
         });
      }
      return addresses;
   }

   public static String getServiceEndpointsJson(String namespace, String serviceName) throws ApiException, IOException {
      ApiClient client = ClientBuilder.cluster().build();
      Configuration.setDefaultApiClient(client);
   
      CoreV1Api api = new CoreV1Api();
      // Get the endpoints for the specified service in the given namespace
      V1Endpoints endpoints = api.readNamespacedEndpoints(serviceName, namespace, null);
            
      System.out.println(endpoints);
            
      return endpoints.toString();
   }
%>
<%

   String namespace = request.getParameter("namespace");
   String serviceName = request.getParameter("serviceName");
   
   /*
   List<String> endPoints = getServiceEndpoints(namespace, serviceName);
   
   String result = "";
   
   for(String endPoint : endPoints) {
      result += endPoint;
   }
   */
   String result = "";
   try {
      result = getServiceEndpointsJson(namespace, serviceName);
   } catch (Exception e) {
      e.printStackTrace();
      result = e.getMessage();
   }
   
   response.setContentType("text/plain;");
   
%>
<%=result%>