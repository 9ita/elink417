<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url      = '<c:url value="/onl/adapter/sna/snaLogInformationMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaLogInformationMan.view" />';

$(document).ready(function() {	

	
});
 
</script>
</head>
	<body>		
		<div class="right_box">
			<div class="content_top">
				<ul class="path">
					<li><a href="#">${rmsMenuPath}</a></li>					
				</ul>					
			</div><!-- end content_top -->
			<div class="content_middle" id="content_middle">
				<div class="title">SNA LU0 명령 실행 정보</div>
				<br>
				<div><img src="<c:url value="/common/image/sna_cmd_flow.gif"/>"/></div>
				<br>
				<table class="search_condition" cellspacing=0; style="width:70%;">
					<tbody>
						<tr>
							<th style="width:200px;">어댑터 상태 조회</th>
							<td><br>
								<p>SnaStatus -t 어댑터_그룹_이름 -g LU_그룹_이름 -s LU_이름 -r -i Interval -k Count</p>
								<p>WcaStatus -t 어댑터_그룹_이름 -g LU_그룹_이름 -s LU_이름 -r -i Interval -k Count</p>
								<p>-t 어댑터_그룹_이름  어댑터 그룹 이름 </p>
								<p>지정되지 않으면 모든 어댑터 그룹 상태 조회  </p>
								<p>-ta 어댑터_그룹_이름  어댑터 그룹 이름 및 해당 LU 세션 그룹 및 세션 정보  </p>
								<p>-g LU_그룹_이름  LU 그룹 상태 조회 </p>
								<p>지정되지 않으면 어댑터 그룹에 해당하는 모든 LU 세션 그룹 상태 조회  </p>
								<p>-ga LU_그룹_이름  LU 그룹 및 LU 세션 상태 조회  </p>
								<p>-s LU_이름  LU 상태 조회 </p>
								<p>지정되지 않으면 어댑터 그룹, LU 세션 그룹에 해당하는 LU 세션 상태 조회  </p>
								<p>-r 반복 조회 </p>
								<p>-i Interval 반복 조회 간격 설정(단위: 초)</p>
								<p>-k Count 반복 조회 횟수 설정</p>  
								<p>-host host_ip 명령 실행할 서버 설정  </p><br>
							</td>
						</tr>
						
						<tr>
							<th style="width:200px;"><p>어댑터 상태 어댑터 상태 초기화</p><br><p>Sna 어댑터 구동</p><br><p>Sna 어댑터 종료</p></th>
							<td><br>
								<p>SnaRestat / SnaStart / SnaStop -t 어댑터_그룹_이름 -g LU_그룹_이름 -s LU_이름</p>
								<p>-t 어댑터_그룹_이름  어댑터 그룹 이름</p>
								<p>지정되지 않으면 모든 어댑터 그룹 적용</p>
								<p>-g LU_그룹_이름  LU 그룹 상태 조회</p>
								<p>지정되지 않으면 어댑터 그룹에 해당하는 모든 LU 세션 그룹 적용</p>
								<p>-s LU_이름  해당 LU 적용</p>
								<p>-a 모든 어댑터 그룹 적용</p>
								<p>-host host_ip 명령 실행할 서버 설정</p><br>
							</td>
						</tr>
						
						<tr><br>
							<th style="width:200px;">로그 레벨 설정</th>
							<td><br>
								<p>SnaLog -t 어댑터_그룹_이름 -g LU_그룹_이름 -s LU_이름 -f 로그_on/off -l 로그_레벨 -n 파일사이즈</p>
								<p>-t 어댑터_그룹_이름  어댑터 그룹 이름</p>
								<p>지정되지 않으면 모든 어댑터 그룹 로그 설정</p>
								<p>-g LU_그룹_이름  LU 그룹 이름</p>
								<p>지정되지 않으면 어댑터 그룹에 해당하는 모든 LU 세션 그룹 로그 설정</p>
								<p>-s LU_이름  LU 로그 설정</p>
								<p>-f 로그 on/off  로그 on(Y)/off(N)</p>
								<p>-l 로그 레벨  레벨 [DEBUG, INFO, WARN]</p>
								<p>-f 로그 on/off  로그 on(Y)/off(N)</p>
								<p>-n 로그 파일 사이즈  레벨 파일 사이즈 (단위 : M)</p>
								<p>-host host_ip 명령 실행할 서버 설정</p><br>
							</td>
						</tr>
						
						<tr>
							<th style="width:200px;">LU 추가</th>
							<td><br>
								<p>SnaAddLU -t 어댑터_그룹_이름 -g LU_그룹_이름 -p PU_이름 -s LU_이름 -m 통신모드 -l Apply_ID</p>
								<p>-t 어댑터_그룹_이름  어댑터 그룹 이름</p>
								<p>-g LU_그룹_이름  LU 그룹 이름</p>
								<p>-p PU_이름  PU 이름</p>
								<p>-s LU_이름  LU 이름</p>
								<p>-m 통신모드 LU 세션 통신 모드  [ RR | DE | SO | RO ]</p>
								<p>-l Apply_ID Application ID</p>
								<p>-host host_ip 명령 실행할 서버 설정</p><br>
							</td>
						</tr>
						
						<tr>
							<th style="width:200px;">Softman 종료</th>
							<td><br>
								<p>SoftmanDown -t</p>
								<p>-t Softman 종료</p>
								<p>-host host_ip 명령 실행할 서버 설정</p><br>
							</td>
						</tr>
						
						<tr>
							<th style="width:200px;">백업 LU 구동 / 종료</th>
							<td><br>
								<p>BackupLUStart / BackupLUStop  -t 어댑터_그룹_이름 -g LU_그룹_이름 -s LU_이름</p>
								<p>-t 어댑터_그룹_이름  어댑터 그룹 이름</p>
								<p>지정되지 않으면 모든 어댑터 그룹 적용</p>
								<p>-g LU_그룹_이름  LU 그룹 이름</p>
								<p>지정되지 않으면 어댑터 그룹에 해당하는 모든 LU 세션 그룹</p>
								<p>-s LU_이름  LU 이름</p>
								<p>지정되지 않으면 LU 세션 그룹에 속한 모든 LU에 적용</p>
								<p>-host host_ip 명령 실행할 서버 설정</p><br>
							</td>
						</tr>
						
						<tr>
							<th style="width:200px;">Softlink 구동 / 종료</th>
							<td><br>
								<p>SoftlinkBoot / SoftlinkDown -t 어댑터_그룹_이름 -g LU_그룹_이름</p>
								<p>-t 어댑터_그룹_이름  어댑터 그룹 이름</p>
								<p>지정되지 않으면 모든 어댑터 그룹</p>
								<p>-g LU_그룹_이름  LU 그룹 이름</p>
								<p>지정되지 않으면 어댑터 그룹에 해당하는 모든 LU 세션 그룹</p>
								<p>-i Softlink 강제 종료</p>
								<p>지정되지 않으면 진행중인 통신 처리 완료 때까지 대기후 종료됨</p>								
								<p>-host host_ip 명령 실행할 서버 설정</p><br>
							</td>
						</tr>
						
					</tbody>
				</table>
				
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

