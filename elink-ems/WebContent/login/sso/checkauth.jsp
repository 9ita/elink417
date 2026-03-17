<%@ page language="java" contentType="text/html; charset=UTF-8"%>
<%@ page import="org.apache.http.NameValuePair"%>
<%@ page import="org.apache.http.client.ClientProtocolException"%>
<%@page import="org.apache.http.client.methods.CloseableHttpResponse"%>
<%@page import="org.apache.http.impl.client.CloseableHttpClient"%>
<%@page import="org.apache.http.impl.client.HttpClients"%>
<%@page import="org.apache.http.conn.ConnectTimeoutException"%>
<%@page import="java.io.BufferedReader"%>
<%@page import="org.json.simple.JSONObject"%>
<%@page import="org.json.simple.parser.JSONParser"%>
<%@page import="org.apache.http.message.BasicNameValuePair"%>
<%@page import="java.util.ArrayList"%>
<%@page import="org.apache.http.client.entity.UrlEncodedFormEntity"%>
<%@page import="java.io.InputStreamReader"%>
<%@page import="org.apache.http.client.methods.HttpPost"%>
<%@page import="java.util.List"%>
<%@page import="org.slf4j.Logger" %>
<%@page import="org.slf4j.LoggerFactory" %>
<%@page import="java.io.IOException" %>
<%@ include file="agentInfo.jsp"%>

<%
    Logger logger = LoggerFactory.getLogger("checkauth");
    /**
     * checkauth - SSO로부터 호출 되는 페이지
     *      토큰 검증 진행
     */

     String resultCode = request.getParameter("resultCode") == null ? "" : request.getParameter("resultCode");
     String secureToken = request.getParameter("secureToken") == null ? "" : request.getParameter("secureToken");
     String secureSessionId = request.getParameter("secureSessionId") == null ? "" : request.getParameter("secureSessionId");
     String clientIp = request.getRemoteAddr();

     String resultMessage = "";
     String returnUrl = "";

     if (resultCode.equals(RESULT_CODE_SUCCESS) && "".equals(secureToken) == false && "".equals(resultCode) == false) {

     	 HttpPost httpPost = null;
         CloseableHttpClient httpClient = HttpClients.createDefault();

         try {
             // 인증서버에 토큰 검증 및 사용자 정보를 요청하기 위해 httpclient를 사용하여 전달
       	  httpPost = new HttpPost(TOKEN_AUTHORIZATION_URL);

  	      List<NameValuePair> params = new ArrayList<NameValuePair>();
 	      params.add(new BasicNameValuePair("secureToken", secureToken));
 	      params.add(new BasicNameValuePair("secureSessionId", secureSessionId));
 	      params.add(new BasicNameValuePair("requestData", requestData));
 	      params.add(new BasicNameValuePair("agentId", agentId));
 	      params.add(new BasicNameValuePair("clientIP", clientIp));
 	      httpPost.setEntity(new UrlEncodedFormEntity(params));

 	      CloseableHttpResponse postResponse = httpClient.execute(httpPost);

 	      String httpResponse = "";
 	      try {
 	          BufferedReader rd = new BufferedReader(new InputStreamReader(postResponse.getEntity().getContent(), "UTF-8"));
 	          httpResponse = rd.readLine();
 	      }catch (IllegalArgumentException e  ){
 	          logger.error("failed to Response buffer reader");
 	      }catch (IOException e ){
 	          logger.error("failed to Response buffer reader");
 	      } finally {
 	    	  postResponse.close();
 	      }

 	      logger.debug("[httpResponse] : " + httpResponse);
          JSONParser jsonParser = new JSONParser();
          JSONObject jsonObject = (JSONObject) jsonParser.parse(httpResponse);

          // 사용자 요청 정보
          JSONObject dataObject = (JSONObject) jsonObject.get("user");
          // 결과 코드와 메시지
          resultCode = (String) jsonObject.get("resultCode");
          resultMessage = (String) jsonObject.get("resultMessage");
          // Return URL(인증서버에서 리다이렉션될 주소를 전달)
          returnUrl = (String) jsonObject.get("returnUrl");
          logger.debug("resultMessage : " + resultMessage + ",returnUrl : " + returnUrl );

          HttpSession httpsession = request.getSession();
          // 요청 데이터 정보 추출
          if (RESULT_CODE_SUCCESS.equals(resultCode)) {
              // 검증 성공
              String[] keys = requestData.split(",");

              for (int i = 0; i < keys.length; i++) {
                  String value = (String) dataObject.get(keys[i]);
                  if (value == null) {
                      continue;
                  }

                  httpsession.setAttribute(keys[i], value);
              }
           } else {
               // SSO 검증 실패(로그아웃 필요)
               returnUrl = ERROR_PAGE;
           }

           // 결과 코드와 메시지, 사용자 요청 데이터를 세션에 저장
           httpsession.setAttribute("resultCode", resultCode);
           httpsession.setAttribute("resultMessage", resultMessage);
       } catch(ConnectTimeoutException timeOutEx) {
       	   logger.error("[Connection Time Out Exception] : " + timeOutEx.toString());
    	   // TODO - 인증서버와 통신 실패 시 개별 업무로 로그인 할 수 있도록 처리 해야 합니다.
           returnUrl = EXCEPTION_PAGE;
       } catch (ClientProtocolException clientEx) {
           logger.error("[checkauth HttpException] : " + clientEx.toString());
           // TODO - 인증서버와 통신 실패 시 개별 업무로 로그인 할 수 있도록 처리 해야 합니다.
           returnUrl = EXCEPTION_PAGE;
       } catch (Exception e) {
           logger.error("[checkauth Exception] : " + e.toString());
           returnUrl = ERROR_PAGE;
       } finally {
       		httpPost.releaseConnection();
       }
     } else {
         // 비정상 호출 할 경우 Business 페이지로 리다이렉션 처리
         logger.debug("unknown call");
         returnUrl = BUSINESS_PAGE;
     }

     response.sendRedirect(returnUrl);
%>
