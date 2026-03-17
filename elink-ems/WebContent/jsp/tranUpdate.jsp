<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.Dashboard2RepositoryService"%>
<%@ page import="com.eactive.eai.rms.onl.tracking.vo.MemStaticsVo"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.controller.MobileMonitorController"%>
<%@ page import="com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*"%>


<!DOCTYPE html>
<html lang="ko">
<head>
  <title>EAI 거래처리현황 Update</title>
	<meta charset="utf-8">
  <meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no' />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/css/bootstrap.min.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/keen-dashboards.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/style_m_itsm.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/css/style_for_mobilecheckList.css" />

  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/jquery/dist/jquery.min.js"></script>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/js/bootstrap.min.js"></script>
  <script type="text/javascript" src="<%=request.getContextPath()%>/js/ajax.js">
</script>
</head>

<body class="application">

<% 
	String trCount = mmC.transValue();

	int totalTrans = 0;
	int timeoutTrans = 0;
	int bizErrTrans = 0;
	int connErrTrans = 0;
	
	String[] oriValue = trCount.split(";");
	String resultValue = "";
	String batch = "";
	
	for (int i = 0 ; i < oriValue.length; i++){
		String[]  instTran = oriValue[i].split(",");
		String[] detailValue = new String[instTran.length];
		
		for (int k = 0 ; k < instTran.length; k++){
			if(oriValue[i].indexOf("BATCH") > -1){
				
				batch = oriValue[i].replace(",", ":");
				batch = batch.substring(0, batch.length()-1);
				
			}else{
				if(k == 2){
					totalTrans = totalTrans + Integer.parseInt(instTran[k]);
				}else if(k == 3){
					timeoutTrans = timeoutTrans + Integer.parseInt(instTran[k]);
				}else if(k == 4){
					bizErrTrans = bizErrTrans + Integer.parseInt(instTran[k]);
				}else if(k == 5){
					connErrTrans = connErrTrans + Integer.parseInt(instTran[k]);
				}
				detailValue[k]  = instTran[k];
				
				if(!instTran[k].equals(";")){
					if(resultValue.equals("")){
						resultValue = detailValue[k];
					}else{
						resultValue = resultValue + ":" + detailValue[k];
					}	
				}
			}
			
		}
	
	}
	resultValue = resultValue + ":" + batch; //배치 추가
	resultValue = resultValue + ":" + totalTrans + ":" + timeoutTrans + ":" + bizErrTrans + ":" + connErrTrans + ":";
	out.print(resultValue);
%>


<%!
MobileMonitorController mmC = new MobileMonitorController();
%>

</body>
</html>