<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@page
	import="com.eactive.eai.rms.common.datasource.DataSourceTypeManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<c:set var="themeColor" value="<%=System.getProperty(\"theme.color\")%>"
	scope="application" />

<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>

<%
	request.setCharacterEncoding("utf-8");

	//IQMS 업무개선 프로젝트 관련 소스 변경
	String flagKey = request.getParameter("flagKey");
	session.setAttribute("flagKey", flagKey);

	String returnURL = request.getParameter("returnURL");

	if (returnURL == null) {
		returnURL = "";
	}

	String isRemoteReq = request.getParameter("isRemoteReq");
	if (isRemoteReq == null) {
		isRemoteReq = "";
	}
	String initMethod = request.getParameter("initMethod");

	if (initMethod == null || "".equals(initMethod)) {
		initMethod = "preChallenge";
	}

	String title = request.getParameter("title");
	if (title == null || "".equals(title)) {
		title = "KB국민은행";
	}

%>
<!DOCTYPE html>

<html>
<head>
<META HTTP-EQUIV="X-UA-Compatible" CONTENT="IE=edge">
<META HTTP-EQUIV="Content-Type" Pragma="no-cache" Cache-control="no-cache" CONTENT="text/html; charset=utf-8">
<!-- <META HTTP-EQUIV="Content-Type" CONTENT="text/html; charset=utf-8"> -->
<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
<META HTTP-EQUIV="Cache-control" CONTENT="no-cache">

<title><%=title%></title>
<style>
	ul, li, body, html, * {margin:0; padding:0;}
	li {list-style:none;}
	body{background-color:#eff3f6;}
		.linkSite {display:block; width:1000px; margin:0 auto; margin-top:150px;}
		.linkSite h1 {/* text-align:center; */ padding-bottom:20px;}
		.linkSite a:link {display:block; width:235px; height:80px; padding-left:15px; color:#fff; line-height:5; text-decoration:none; background-color:grey;}
		.linkSite a:hover, .linkSite a:visited {text-decoration:underline; color:#fff;}
		.spanStyle:hover, .spanStyle:visited {text-decoration:underline; color:#fff;}
		.linkSite > ul > li {display:inline-block; float:left; margin:5px;}
		.linkSite > ul > li > ul > li {margin-bottom:5px;}
/* 		.linkSite > ul > li:first-child > ul > li a {background-color:#729fc9;}  */
/* 		.linkSite > ul > li:nth-child(2) > ul > li a {background-color:#5982a9;}  */
/* 		.linkSite > ul > li:last-child > ul > li a {background-color:#315983;}  */
	h5{
		color:#001696;
		padding:5px 5px 5px 5px;
	}
	.etc{
		color:#000000;
		padding:5px 5px 5px 5px;
	}
	.spanStyle{
			/* border-radius:7px; */
		    cursor: pointer;
		    display: inline-block;
		    width: 65px;
		    height: 25px;
		    text-align: center;
		    vertical-align: middle;
		    padding-top: 3px;
	}
	.spanStyle:hover{
		 opacity: 0.7;
	}
</style>

<script type="text/javascript">

// if( self.name == 'mainFrame' || self.name == 'leftFrame' || self.name == 'topFrame') {
// 	parent.window.location.href='<c:url value="/"/>';
// }

function openWindow(surl) {
	var sw = screen.width;
	var sh = screen.height;
	var mode = "width="+ sw +",height="+ sh +",left=0,top=0";
// 	mode = mode + ",channelmode=yes"; //only IE titlebar=yes
// 	mode = mode + ",,fullsctreen=yes"; // only IE titlebar=no
	mode = mode + ",location=yes,menubar=yes,scrollbars=yes,resizable=yes,status=yes,titlebar=yes,toolbar=yes";
	var win = window.open(surl, "_blank", mode);
	win.focus();
}

function openWindowMMI(surl) {
	var sw = screen.width;
	var sh = screen.height;
	var mode = "width="+ sw +",height="+ sh +",left=0,top=0";
// 	mode = mode + ",channelmode=yes"; //only IE titlebar=yes
// 	mode = mode + ",,fullsctreen=yes"; // only IE titlebar=no
	mode = mode + ",location=yes,menubar=yes,scrollbars=yes,resizable=yes,status=yes,titlebar=yes,toolbar=yes";
	var win = window.open(surl, "_new", mode);
	win.opener = null;
	win.focus();
}

function goPage(page,type,svcType){
	if(page == 'T'){ //TOBE
		if(type == 't'){//개발
			openWindow("http://192.168.68.41:30711/monitoring/login/sso/business.jsp?serviceType="+svcType);
		}else if (type == 's'){//스테이징
			openWindow("http://192.168.68.141:30711/monitoring/login/sso/business.jsp?serviceType="+svcType);
		}else if (type == 'd'){//DR
			openWindow("http://172.17.201.194:30711/monitoring/login/sso/business.jsp?serviceType="+svcType);
		}else{ //운영
			//운영 L4 IP로 변경
			//openWindow("http://172.17.219.194:30711/monitoring/login/sso/business.jsp?serviceType="+svcType);
			//10월9일 반영 
			  openWindow("http://172.17.176.11:30711/monitoring/login/sso/business.jsp?serviceType="+svcType);
		}
	
	}else if(page == 'A'){ //ASIS
		
		if(type == 't'){//개발 온라인
			openWindow("http://192.168.241.90:30711/monitoring");
		}else if (type == 'i'){ //개발 일괄
			openWindow("http://192.168.241.89:30811/batch/");
		}else if (type == 'pi'){ //운영 일괄
			openWindow("http://192.168.84.72:30811/batch/");
		}else if (type == 'd'){ //DMZ 스테이징
			openWindow("http://192.168.241.89:30711/monitoring");
		}else{ //운영온라인
			openWindow("http://kbeaimon.kbstar.com:30711/monitoring/");
		}
		
	}else{ //오픈뱅킹
		if(type == 't'){//개발
			openWindow("http://192.168.68.31:30711/monitoring/login/selectLogin.jsp");
		}else if (type == 's'){//스테이징
			openWindow("http://192.168.68.131:30711/monitoring/login/selectLogin.jsp");
		}else{ //운영
			openWindow("http://192.168.83.31:30711/monitoring/login/selectLogin.jsp");
		}
		
	}
	
}


function goSsoPage(){
	window.open("http://172.17.197.24:9080/assets/install/ISignPlusWA_Setup_3.0.23.0.exe","_blank");
}

function goSitePop(type){
	if(type == 'MMI'){
		openWindowMMI("http://10.37.10.103:8010/sqa/login.do");
	}else if(type == 'ITSM'){
		openWindow("http://itsm.kbstar.com/");
	}else{
		openWindow("http://kbiqms.kbstar.com/");
	}
}



</script>
</head>
<body>
<center>
	<table border=0>
	<tr><td  align="left">
	<div class="linkSite">
		<h1>EAI 업무개발자 링크 사이트</h1>
		<h5>※ THE K 본오픈 시스템 최초 접속시  ISign+ WA 설치팝업 안뜨는 경우  >> <span class="spanStyle2" style="cursor:pointer" onClick="goSsoPage()">[설치 클릭해 주세요]</span>  </h5>
		<h5>※ 설치 후 접속이 안될경우, 설정 -> 호환성 보기 설정 -> kbstar.com 제거  설정 후 재시도 바랍니다</h5>
		<ul> 
<!-- 			<li> -->
<!-- 				<ul>  -->
<!-- 					<li><a href="http://192.168.241.90:30711/monitoring" target="_blank" style="background-color:#729fc9;" >[ASIS] 개발 온라인 </a></li> -->
<!-- 					<li><a href="http://192.168.241.89:30811/batch/" target="_blank" style="background-color:#729fc9;">[ASIS] 개발 일괄</a></li> -->
<!-- 					<li><a href="http://kbeaimon.kbstar.com:30711/monitoring/" target="_blank" style="background-color:#729fc9;">[ASIS] 운영 온라인</a></li> -->
<!-- 					<li><a href="http://192.168.84.72:30811/batch/" target="_blank" style="background-color:#729fc9;">[ASIS] 운영 일괄 </a></li> -->
<!-- 					<li><a href="http://192.168.241.89:30711/monitoring" target="_blank" style="background-color:#729fc9;">[ASIS] DMZ 스테이징</a></li> -->
<!-- 				</ul> -->
<!-- 			</li> -->
			<li>
				<ul>
					<li>
						<div style="background-color:#febd36;width:650px; height:80px; padding-left:15px; color:#fff; text-align: center;" >
							<div style="padding-top: 10px;">
								<span style="color:#fff;">개발</span>
							</div>
							<div style="padding-top: 10px;">
								<span class="spanStyle" style = "background-color:#f77b0d" onClick="goPage('T','t','DSG')">개발</span>  
								<span class="spanStyle" style = "background-color:#f77b0d" onClick="goPage('T','t','ZSG')">DMZ</span>  
								<span class="spanStyle" style = "background-color:#f77b0d"  onClick="goPage('T','t','ISG')">일괄</span>
							</div>
						</div>
					</li>
					<li>
						<div style="background-color:#16a085;width:650px; height:80px; padding-left:15px; color:#fff;text-align: center;" >
							<div style="padding-top: 10px;">
								<span style="color:#fff;">스테이징</span>
							</div>
							<div style="padding-top: 10px;">
								<span class="spanStyle" style = "background-color:#036853" onClick="goPage('T','s','NSG')">내부</span>  
								<span class="spanStyle" style = "background-color:#036853" onClick="goPage('T','s','DSG')">대외</span>  
								<span class="spanStyle" style = "background-color:#036853" onClick="goPage('T','s','GSG')">공동</span>
								<span class="spanStyle" style = "background-color:#036853" onClick="goPage('T','s','ASG')">오픈</span>  
								<span class="spanStyle" style = "background-color:#036853" onClick="goPage('T','s','ZSG')">DMZ</span>  
								<span class="spanStyle" style = "background-color:#036853" onClick="goPage('T','s','ISG')">일괄</span>
							</div>
						</div>
					<li>
						<div style="background-color:#008cc5;width:650px; height:80px; padding-left:15px; color:#fff;text-align: center;" >
							<div style="padding-top: 10px;">
								<span style="color:#fff;">운영</span>
							</div>
							<div style="padding-top: 10px;">
								<span class="spanStyle" style = "background-color:#005082" onClick="goPage('T','','NSG')">내부</span>  
								<span class="spanStyle" style = "background-color:#005082" onClick="goPage('T','','DSG')">대외</span>  
								<span class="spanStyle" style = "background-color:#005082" onClick="goPage('T','','GSG')">공동</span>
 								<span class="spanStyle" style = "background-color:#005082" onClick="goPage('T','','ASG')">오픈</span> 
								<span class="spanStyle" style = "background-color:#005082" onClick="goPage('T','','ZSG')">DMZ</span>
								<span class="spanStyle" style = "background-color:#005082" onClick="goPage('T','','ISG')">일괄</span>
							</div>
						</div>
					</li>
					
					<li>
						<div style="background-color:#505050;width:650px; height:80px; padding-left:15px; color:#fff;text-align: center;" >
							<div style="padding-top: 10px;">
								<span style="color:#fff;">DR</span>
							</div>
							<div style="padding-top: 10px;">
								<span class="spanStyle" style = "background-color:#000000" onClick="goPage('T','d','NSG')">내부</span>  
								<span class="spanStyle" style = "background-color:#000000" onClick="goPage('T','d','DSG')">대외</span>  
								<span class="spanStyle" style = "background-color:#000000" onClick="goPage('T','d','GSG')">공동</span>
 								<span class="spanStyle" style = "background-color:#000000" onClick="goPage('T','d','ASG')">오픈</span> 
								<span class="spanStyle" style = "background-color:#000000" onClick="goPage('T','d','ZSG')">DMZ</span>
								<span class="spanStyle" style = "background-color:#000000" onClick="goPage('T','d','ISG')">일괄</span>
							</div>
						</div>
					</li>
					
					
				</ul>
			</li>
<!-- 			<li> -->
<!-- 				<ul> -->
<!-- 					<li><a href="#" onClick="javascript:openWindow('http://192.168.68.31:30711/monitoring/login/selectLogin.jsp');return false;" target="_blank" style="background-color:#febd36;">[openbank] 개발 </a></li> -->
<!-- 					<li><a href="#" onClick="javascript:openWindow('http://192.168.68.131:30711/monitoring/login/selectLogin.jsp');return false;" target="_blank" style="background-color:#16a085;">[openbank] 스테이징 </a></li> -->
<!-- 					<li><a href="#" onClick="javascript:openWindow('http://192.168.83.31:30711/monitoring/login/selectLogin.jsp');return false;" target="_blank"style="background-color:#008cc5;">[openbank] 운영</a></li> -->
<!-- 				</ul> -->
<!-- 			</li> -->
			
		</ul>
	</div>
	</td></tr>
	<tr><td align="left">	
	<div  style="padding-top: 10px;">
		<h4>[참고사이트]</h4>
 		<h5 class="etc">MMI  <a href="javascript:goSitePop('MMI');">(http://mmidev.kbstar.com)</a> : 서비스코드 레이아웃 변환룰 등록 </h5>
		<h5 class="etc">ITSM <a  href="javascript:goSitePop('ITSM');">(http://itsm.kbstar.com)</a> : 서비스코드 운영적용 요청</h5>
		<h5 class="etc">IQMS <a  href="javascript:goSitePop('IQMS');">(http://kbiqms.kbstar.com)</a> : EAI업무관리코드 신규 (표준화정보관리->주요코드신청->기타코드->EAI업무관리코드)</h5>
	</div>
	</td></tr>
	</table>
	</center>	
</body>
</html>

