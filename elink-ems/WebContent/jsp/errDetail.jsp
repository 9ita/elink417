<%@ page contentType="text/html;charset=utf-8" language="java"%>
<%@ page pageEncoding="utf-8"%>
<%@page import="org.springframework.web.context.support.WebApplicationContextUtils"%>
<%@page import="org.springframework.web.context.WebApplicationContext"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*,com.eactive.eai.rms.common.util.*,com.eactive.eai.rms.common.datasource.*,com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="com.eactive.eai.rms.common.context.MonitoringContext"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.controller.MobileMonitorController"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.MobileMonitorService"%>

<!DOCTYPE html>
<html lang="ko">
<head>
  <title>EAI 에러현황</title>
  <meta charset="utf-8">
  <meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no' />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/css/bootstrap.min.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/keen-dashboards.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/style_m_itsm.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/css/style_for_mobilecheckList.css" />

  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/jquery/dist/jquery.min.js"></script>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/js/bootstrap.min.js"></script>
</head>
<body class="application">


<%!

 	String groupCoCd = " KB0";
	
//최대 90바이트까지만 화면출력
	public String cutSize(String msg){
		String returnMsg ="";
		if(!(msg == null || msg.equals(""))){
			if(msg.length() < 30){
			}else if(msg.length() < 60){
				returnMsg = msg.substring(0,29) + "<br>" + msg.substring(29,msg.length());
			}else if(msg.length() < 90){
				returnMsg = msg.substring(0,29) + "<br>" + msg.substring(29,59) + "<br>" + msg.substring(59,msg.length());
			}else{
				returnMsg = msg.substring(0,29) + "<br>" + msg.substring(29,59) + "<br>" + msg.substring(59,89);
			}
		}
		return returnMsg;
	} 
	

%>

<%
 WebApplicationContext wac = WebApplicationContextUtils.getWebApplicationContext(((HttpServletRequest)request).getSession().getServletContext());
 MobileMonitorService mobileMonitorService = (MobileMonitorService)wac.getBean("mobileMonitorService");


 MobileMonitorController mmC = new MobileMonitorController();
 Vector rsSet = null;
 String eaiGuid = mmC.returnFilterString(request.getParameter("guid"));
 String apCd = mmC.returnFilterString(request.getParameter("apcd"));
 String systemType = mmC.returnFilterString(request.getParameter("systemType"));

 
 rsSet = mobileMonitorService.getDetailInfomation(eaiGuid,systemType, apCd );

 
 String inApCocd[] = (rsSet.get(13).toString()).split("\\(");
 String inApCd = inApCocd[0].trim();
 String outApCocd[] = (rsSet.get(15).toString()).split("\\(");
 String outApCd = outApCocd[0].trim();
 
%>
<SCRIPT>

var name="";
var tel="";
var t_mobile="<td id=telnum class=\"content_detail\"><button><a href=";
$(window).load(function(){
	moveCPNum1();
	moveCPNum2();
});

function moveCPNum1(){
$.ajax({
				//호출 URL << 키를 만드는 url 입니다
                url:"/mobile/chk/getTel.sp?BizName=<%=inApCd%>",
                type:"POST",
                dataType:"text",
                
                //보낼폼
                success:function(data1){
                        var da=JSON.parse(data1);
                        var empInfoList = da.EMPDATA;
                        if(empInfoList.length==1){
                        	$('#telnum_in').html("담당자 조회 오류");
                        	$('#subtelnum_in').html("담당자 연락처 오류");
                        }else{
	                        for(var i=0;i<empInfoList.length;i++){
	                            name="("+empInfoList[i].EMPGROUP+")"+empInfoList[i].EMPNAME;
	                            tel=empInfoList[i].EMPTEL;
								t_mobile+="\"tel:"+tel+"\">"+name+"mobile</button></td>";
								if(i==0){
									$('#telnum_in').html(t_mobile);
									t_mobile="<td id=telnum class=\"content_detail\"><button><a href=";	
								}
								if(i==2||i==empInfoList.length-1){
									$('#subtelnum_in').html(t_mobile);
									t_mobile="<td id=telnum class=\"content_detail\"><button><a href=";
								}
	                        }
                        }
                },
                error:function(e){
                	AjaxFail_CallBack(e)
        		}
});

}

function moveCPNum2(){
	$.ajax({
					//호출 URL << 키를 만드는 url 입니다
	                url:"/mobile/chk/getTel.sp?BizName=<%=outApCd%>",
	                type:"POST",
	                dataType:"text",
	                
	                //보낼폼
	                success:function(data1){
	                        var da=JSON.parse(data1);
	                        var empInfoList = da.EMPDATA;
					        if(empInfoList.length==1){
	                        	$('#telnum_out').html("담당자 조회 오류");
	                        	$('#subtelnum_out').html("담당자 연락처 오류");
	                        }else{
		                        for(var i=0;i<empInfoList.length;i++){
		                                name="("+empInfoList[i].EMPGROUP+")"+empInfoList[i].EMPNAME;
		                                tel=empInfoList[i].EMPTEL;
										t_mobile+="\"tel:"+tel+"\">"+name+"mobile</button></td>";
										if(i==0){
											$('#telnum_out').html(t_mobile);
											t_mobile="<td id=telnum class=\"content_detail\"><button><a href=";	
										}
										if(i==2||i==empInfoList.length-1){
											$('#subtelnum_out').html(t_mobile);
											t_mobile="<td id=telnum class=\"content_detail\"><button><a href=";
										}
						        }
	                        }
	                },
	                error:function(e){
	                	AjaxFail_CallBack(e)
	        		}
	});
	}

</SCRIPT>

<body class="application">

  <div class="navbar navbar-inverse navbar-fixed-top" role="navigation">
    <div class="container-fluid">
      <div class="navbar-header">
        <button type="button" class="navbar-toggle" data-toggle="collapse" data-target=".navbar-collapse">
          <span class="sr-only">Toggle navigation</span>
          <span class="icon-bar"></span>
          <span class="icon-bar"></span>
          <span class="icon-bar"></span>
        </button>
        <a class="navbar-brand"  href="./panel.sp">EAI 에러상세</a>
      </div>
      <div class="navbar-collapse collapse">
        <ul class="nav navbar-nav navbar-left">
          <li><a href="./panel.sp">메인화면</a></li>
        </ul>
      </div>
    </div>
  </div>

  <div class="row">
      <div class="col-sm-12 col-md-12">
        <div class="chart-wrapper2">
          <div class="chart-stage">

						<!-- 상세정보 시작 --> 
						<table width="100%" border="0" cellspacing="0" cellpadding="0">
							<tr>
								<td class="title_detail orange">에러 상세정보</td>
							</tr>
							<tr>
								<td>
									<table width="100%" border="0" cellspacing="20" cellpadding="0">
										<tr>
											<td>
											
											<% if ( rsSet != null ) { %>
												<table width="100%" border="0" cellspacing="0" cellpadding="0" class="table detail">
													<tr>
														<td width="10%" class="article_detail gray">EAI 서비스코드</td>
														<td colspan="3" width="32%" class="content_detail"><%=rsSet.get(7)%> </td>
													</tr>
													<tr>
														<td width="10%" class="article_detail gray">EAI 서비스코드 명</td>
														<td colspan="3" width="32%" class="content_detail"><%=rsSet.get(8)%> </td>
													</tr>
													<tr>
														<td width="10%" class="article_detail gray">기동 업무명</td>
														<td colspan="3" width="32%" class="content_detail"><%=rsSet.get(13)%></td>
													</tr>
													<tr>
														<td class="article_detail gray">기동 담당자1</td>
														<td id=telnum_in class="content_detail"></td>
														<td class="article_detail gray">기동 담당자2</td>
														<td id=subtelnum_in class="content_detail"></td>
													</tr>
													
													<!--  <tr>
														<td class="article_detail gray">기동 담당자</td>
														<td colspan="3" class="content_detail"><%=rsSet.get(12)%></td>
													</tr>-->
													<% if (systemType.equals("NSG")){//INSIDE %> 
														<tr>
															<td class="article_detail gray">수동 업무명</td>
															<td colspan="3" colspan="3" class="content_detail"><%=rsSet.get(15)%></td>
														</tr>
													<!-- 	<tr>
															<td class="article_detail gray">수동 담당자</td>
															<td colspan="3" class="content_detail"><%=rsSet.get(14)%></td>
														</tr> -->
														<tr>
															<td class="article_detail gray">수동 담당자1</td>
															<td id=telnum_out class="content_detail"></td>
															<td class="article_detail gray">수동 담당자2</td>
															<td id=subtelnum_out class="content_detail"></td>
														</tr>
													<% } else  {%>
														<tr>
															<td width="10%" class="article_detail gray">대외기관 명</td>
															<td colspan="3" width="32%" class="content_detail"> 
																<%=rsSet.get(2) %>
																<% if ( !"null".equalsIgnoreCase(rsSet.get(5).toString())) {%> <br> - <%=rsSet.get(5) %> <% } %></td>
														</tr>
														<tr>
															<td class="article_detail gray">대외기관 담당자</td>
															<td colspan="3" class="content_detail"><%=rsSet.get(3) %></td>
														</tr>
														<tr>
															<td class="article_detail gray">대외기관 연락처</td>
															<td colspan="3" class="content_detail"><%=rsSet.get(4) %></td>
														</tr>
													<% } %>
													
													<tr>
														<td class="article_detail gray">에러종류</td>
														<td colspan="3" class="content_detail"><%=rsSet.get(1) %></td>
													</tr>
													<tr>
														<td class="article_detail gray big">에러내용</td>
														<td colspan="3" class="content_detail"> <%=rsSet.get(10) %></td>
													</tr>
													<tr>
														<td class="article_detail gray big">상세내용</td>
														<td colspan="3" class="content_detail"> <%=cutSize(rsSet.get(6).toString()) %></td>
													</tr>
												</table>
											<% } else  {%>
												<table width="100%" border="0" cellspacing="0" cellpadding="0" class="table detail">
													<tr>
														<td width="10%" class="article_detail gray">오류</td>
														<td width="32%" class="content_detail">대외기관 정보가 존재하지 않습니다</td>
													</tr>
												</table>
											<% } %>
											</td>
										</tr>
									</table>
								</td>
							</tr>
							<tr>
								<td>
									<table width="100%" border="0" cellspacing="0" cellpadding="0" class="table detail2">
										<tr>
											<td width="30%" class="article_detail yellow">거래시간</td>
											<td class="content_detail"><%=CommonUtil.getSimpleFormatTime(rsSet.get(9).toString())%></td>
										</tr>
										<tr>
											<td class="article_detail yellow">점검시스템</td>
											<td class="content_detail"><%=rsSet.get(11)%></td>
										</tr>
										<tr>
											<td class="article_detail yellow">그룹회사 코드값</td>
											<td class="content_detail"><%=groupCoCd%></td>
										</tr>
									</table>
								</td>
							</tr>
							<tr>
								<td>
									<table width="100%">
										<tr>
											<td align="center"><a href="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=<%=systemType%>" class="btn orange">목록</a></td>
										</tr>
									</table>
								</td>
							</tr>
						</table>
          </div>
        </div>
      </div>
    </div>

  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/jquery/dist/jquery.min.js"></script>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/js/bootstrap.min.js"></script>
</body>
</html>

