<%@ page import="java.io.*"%>
<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="com.eactive.eai.adapter.AdapterGroupVO"%>
<%@ page import="com.eactive.eai.adapter.AdapterVO"%>
<%@ page import="java.util.*"%>
<%@ taglib prefix="c" uri="/WEB-INF/tld/c.tld"%>

<c:catch>

<%
    //파라미터
    String adapterType = request.getParameter("adapterType");
    String adapterGroupNm = request.getParameter("adapterGroupNm");
    String luGroupNm = request.getParameter("luGroupNm");
    String backupMode = request.getParameter("backupMode");
    
    boolean backup = false;

    //파라미터에 대한 null 처리
    if (adapterType == null)
      adapterType = "";
    if (adapterGroupNm == null)
      adapterGroupNm = "";
    if (luGroupNm == null)
      luGroupNm = "";
    if (backupMode == null)
      backupMode = "";
      
    if(backupMode.equals("true"))
      backup = true;
    else
      backup = false;

    //반환할 메세지 변수
    String returnMsg = "백업전환을 수행하였습니다.";
    //성공 실패여부 변수
    boolean sucess = false;

    com.eactive.eai.adapter.wca.cfg.SNAAdapterManager snaManager = com.eactive.eai.adapter.wca.cfg.SNAAdapterManager.getInstance();
    
    //snaManager.setManualBackupMode(adapterGroupNm, luGroupNm, backup);

%>

  <MESSAGE><%=returnMsg%></MESSAGE>

</c:catch>

