<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ page import="com.eactive.eai.rms.onl.dashboard.service.Dashboard2RepositoryService"%>
<%@ page import="com.eactive.eai.rms.onl.tracking.vo.MemStaticsVo"%>
<%@ page import="com.eactive.eai.rms.onl.dashboard.controller.MobileMonitorController"%>
<%@ page import="com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ page import="java.io.*,java.util.*,java.sql.*,javax.sql.*,javax.naming.*,java.text.*"%>

<!DOCTYPE html>
<html lang="ko">
<head>
  <title>EAI 거래처리현황</title>
	<meta charset="utf-8">
  <meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no' />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/css/bootstrap.min.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/keen-dashboards.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/css/style_m_itsm.css" />
  <link rel="stylesheet" type="text/css" href="../../mobile/res/klh/chk/assets/css/style_for_mobilecheckList.css" />

  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/jquery/dist/jquery.min.js"></script>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/js/bootstrap.min.js"></script>
</script>
</head>

<script>
function numberComma(number){
	if(number != '0' && number != null){
		return number.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
	}else{
		return "0";
	}
	
}

function comma(str){
	str=String(str);
	return str.replace(/(\d)(?=(?:\d{3})+(?!\d))/g,'$1,');
}

function incComma(str){
	if(str > 0){
		var a='▲';
        var b='↑';
        str=String(str);
        a+=str.replace(/(\d)(?=(?:\d{3})+(?!\d))/g,'$1,');
        return a;
	}else{
		return 0;
	}
}
</script>

<script>
var iz = 0;
var oldData = "";

checktime = setInterval(function(){
	if(!document.hasFocus()){
		console.log("포커스 없으므로 실행안함");
	}else{
		console.log("실행");
		
			$.ajax({
				//호출 URL << 키를 만드는 url 입니다
				url:"/mobile/chk/systemMon.sp?routeURL=eai_tranUpdate.jsp",
				//url:"http://192.168.205.216:30711/monitoring/tranUpdate.jsp",
				type:"POST",
				dataType:"text",
				//보낼폼
				success:function(data){
				//내부:ieanao:12:1:0:3:대외:ieadao:3:2:0:0:공동:ieakao:0:0:0:0:DMZ:ieazao:0:0:0:2:15:3:0:5:
					
				//내부:ieanao:29186:2:1352:0:오픈:ieaaao:1:0:0:0:대외:ieadao:70134:16:2151:0:공동망:ieakao:1813:1:259:0:DMZ:ieazao:14528:32:0:0:115662:51:3762:0: 
				var splitData = data.trim().split(":");
				var splitOldData = oldData.trim().split(":");
				oldData = data;
		
				//내부 거래처리 
				$('#terTran11').html(numberComma(splitData[2]));
				//내부 타임아웃
				$('#terTran12').html(numberComma(splitData[3]));
				//내부 업무에러
				$('#terTran13').html(numberComma(splitData[4]));
				//내부 통신에러
				$('#terTran14').html(numberComma(splitData[5]));
				//내부 거래처리증가
				$('#terTran15').html(incComma(splitData[2]-splitOldData[2]));
				//내부 업무에러증가
				$('#terTran16').html(incComma(splitData[4]-splitOldData[4]));
				//내부 통신에러증가
				$('#terTran17').html(incComma(splitData[5]-splitOldData[5]));

				//오픈뱅킹 거래처리 
				$('#terTran41').html(numberComma(splitData[8]));
				//오픈뱅킹 타임아웃
				$('#terTran42').html(numberComma(splitData[9]));
				//오픈뱅킹 업무에러
				$('#terTran43').html(numberComma(splitData[10]));
				//오픈뱅킹 통신에러
				$('#terTran44').html(numberComma(splitData[11]));
				//오픈뱅킹 거래처리증가
				$('#terTran45').html(incComma(splitData[8]-splitOldData[8]));
				//오픈뱅킹 업무에러증가
				$('#terTran46').html(incComma(splitData[10]-splitOldData[10]));
				//오픈뱅킹 통신에러증가
				$('#terTran47').html(incComma(splitData[11]-splitOldData[11]));
			
				//대외 거래처리 
				$('#terTran21').html(numberComma(splitData[14]));
				//대외 타임아웃
				$('#terTran22').html(numberComma(splitData[15]));
				//대외 업무에러
				$('#terTran23').html(numberComma(splitData[16]));
				//대외 통신에러
				$('#terTran24').html(numberComma(splitData[17]));
				//대외 거래처리증가
				$('#terTran25').html(incComma(splitData[14]-splitOldData[14]));
				//대외 업무에러증가
				$('#terTran26').html(incComma(splitData[16]-splitOldData[16]));
				//대외 통신에러증가
				$('#terTran27').html(incComma(splitData[17]-splitOldData[17]));

				//공동 거래처리 
				$('#terTran31').html(numberComma(splitData[20]));
				//공동 타임아웃
				$('#terTran32').html(numberComma(splitData[21]));
				//공동 업무에러
				$('#terTran33').html(numberComma(splitData[22]));
				//공동 통신에러
				$('#terTran34').html(numberComma(splitData[23]));
				//공동 거래처리증가
				$('#terTran35').html(incComma(splitData[20]-splitOldData[20]));
				//공동 업무에러증가
				$('#terTran36').html(incComma(splitData[22]-splitOldData[22]));
				//공동 통신에러증가
				$('#terTran37').html(incComma(splitData[23]-splitOldData[23]));
				
				
				//DMZ 거래처리 
				$('#terTran51').html(numberComma(splitData[26]));
				//DMZ 타임아웃
				$('#terTran52').html(numberComma(splitData[27]));
				//DMZ 업무에러
				$('#terTran53').html(numberComma(splitData[28]));
				//DMZ 통신에러
				$('#terTran54').html(numberComma(splitData[29]));
				//DMZ 거래처리증가
				$('#terTran55').html(incComma(splitData[26]-splitOldData[26]));
				//DMZ 업무에러증가
				$('#terTran56').html(incComma(splitData[28]-splitOldData[28]));
				//DMZ 통신에러증가
				$('#terTran57').html(incComma(splitData[29]-splitOldData[29]));
				
				//일괄전송 거래처리 
				$('#terTran61').html(numberComma(splitData[32]));
				
				$('#terTran62').html(numberComma(splitData[33]));
				
				$('#terTran63').html(numberComma(splitData[34]));
				
				$('#terTran64').html(numberComma(splitData[35]));
			
				$('#terTran65').html(numberComma(splitData[36]));
			
				$('#terTran66').html(numberComma(splitData[37]));

				//합계 거래처리 
				//$('#terTran51').html(numberComma(splitData[24]));
				//합계 타임아웃
				//$('#terTran52').html(numberComma(splitData[25]));
				//합계 업무에러
				//$('#terTran53').html(numberComma(splitData[26]));
				//합계 통신에러
				//$('#terTran54').html(numberComma(splitData[27]));
				//합계 거래처리증가
				//$('#terTran55').html(incComma(splitData[24]-splitOldData[24]));
				//합계 업무에러증가
				//$('#terTran56').html(incComma(splitData[26]-splitOldData[26]));
				//합계 통신에러증가
				//$('#terTran57').html(incComma(splitData[27]-splitOldData[27]));
				
				//console.log("|after:"+splitData[27]+"|before:"+splitOldData[27] +"| = "+(splitData[27]-splitOldData[27]));
				},
				//실패
				error:function(e){
					AjaxFail_CallBack(e)
				}
			});	
	}
}, 3000);

jQuery(window).on('unload', function() {

    if(checktime) {
      clearInterval(checktime);
   }

});

$(function() {
	var URL = "";
	$("#terTran12").click(function() {
		var URL = "";
		URL = $("#terTran12").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran22").click(function() {
		var URL = "";
		URL = $("#terTran22").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran32").click(function() {
		var URL = "";
		URL = $("#terTran32").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	
	$("#terTran42").click(function() {
		var URL = "";
		URL = $("#terTran42").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	
	$("#terTran13").click(function() {
		var URL = "";
		URL = $("#terTran13").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran23").click(function() {
		var URL = "";
		URL = $("#terTran23").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran33").click(function() {
		var URL = "";
		URL = $("#terTran33").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran43").click(function() {
		var URL = "";
		URL = $("#terTran43").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	
	$("#terTran14").click(function() {
		var URL = "";
		URL = $("#terTran14").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran24").click(function() {
		var URL = "";
		URL = $("#terTran24").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	$("#terTran34").click(function() {
		var URL = "";
		URL = $("#terTran34").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	
	$("#terTran44").click(function() {
		var URL = "";
		URL = $("#terTran44").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	
	//일괄전송 에러건수 클릭 추가
	$("#terTran63").click(function() {
		var URL = "";
		URL = $("#terTran63").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
	
	//일괄전송 에러건수 클릭 추가
	$("#terTran64").click(function() {
		var URL = "";
		URL = $("#terTran64").data('value');
		console.log("URL:"+URL);
		location.href = URL;
	});
});
</script>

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
        <a class="navbar-brand"  href="./panel.sp">EAI 거래처리현황</a>
      </div>
      <div class="navbar-collapse collapse">
        <ul class="nav navbar-nav navbar-left">
          <li><a href="./panel.sp">메인화면</a></li>
        </ul>
      </div>
    </div>
  </div>
  <div class="container-fluid">
    <div class="row">
      <div class="col-sm-12 col-md-12">
        <div class="chart-wrapper2">
          <div class="chart-stage">
						<table border="0" cellpadding="0" cellspacing="0" class="table uncompleted">
							<thead>
								<tr>
									<th width="10%">업무그룹</th>  
									<!-- <th width="10%">합계</th> -->
									<th width="10%">내부</th>
									<th width="10%">대외</th>
									<th width="10%">공동</th>  
									<th width="10%">오픈</th>                                                                     
									<th width="10%">DMZ</th>
								</tr>
							</thead>
							<tbody>	
	       						<tr>
					            	<td width="10%" class="center_style">거래처리<br>건수</td>   
	 								<!-- <td  width="10%" class="right_style" id="terTran51">0</td> -->
	                        		<td width="10%" class="right_style" id="terTran11">0</td>
	                        		<td width="10%" class="right_style" id="terTran21">0</td>
	                        		<td width="10%" class="right_style" id="terTran31">0</td>
	                        		<td width="10%" class="right_style" id="terTran41">0</td>
	                        		<td width="10%" class="right_style" id="terTran51">0</td>
	                      		</tr>
	      						<tr>
	                            	<td width="10%" class="center_style">거래처리<br>증가</td>
	                                <!-- <td  width="10%" class="right_style" id="terTran55">0</td> -->
	                                <td width="10%" class="right_style" id="terTran15">0</td>
									<td width="10%" class="right_style" id="terTran25">0</td>
	                        		<td width="10%" class="right_style" id="terTran35">0</td>
	                        		<td width="10%" class="right_style" id="terTran45">0</td>
	                        		<td width="10%" class="right_style" id="terTran55">0</td>
	                            </tr>
	      						<tr>
	                                <td width="10%" class="center_style">TIME<br>OUT</td>
	                                <!-- <td  width="10%" class="right_style" id="terTran52">0</td> -->
	                                <td width="10%" class="right_style" id="terTran12" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=NSG!errType=TIMEOUT">0</td>
	                                <td width="10%" class="right_style" id="terTran22" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=DSG!errType=TIMEOUT">0</td>
	                        		<td width="10%" class="right_style" id="terTran32" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=GSG!errType=TIMEOUT">0</td>
	                        		<td width="10%" class="right_style" id="terTran42" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ASG!errType=TIMEOUT">0</td>
	                        		<td width="10%" class="right_style" id="terTran52">0</td>
	                            </tr>
	      						<tr>
	                                <td width="10%" class="center_style">업무에러<br>건수</td>
	                                <!-- <td  width="10%" class="right_style" id="terTran53">0</td> -->
	                                <td width="10%" class="right_style" id="terTran13" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=NSG!errType=BIZ">0</td>
	                                <td width="10%" class="right_style" id="terTran23" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=DSG!errType=BIZ">0</td>
	                        		<td width="10%" class="right_style" id="terTran33" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=GSG!errType=BIZ">0</td>
	                        		<td width="10%" class="right_style" id="terTran43" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ASG!errType=BIZ">0</td>
	                        		<td width="10%" class="right_style" id="terTran53">0</td>
	                            </tr>
	                			<tr>
	                            	<td width="10%" class="center_style">업무에러<br>증가</td>
	                                <!-- <td  width="10%" class="right_style" id="terTran56">0</td> -->
	                                <td width="10%" class="right_style" id="terTran16">0</td>
									<td width="10%" class="right_style" id="terTran26">0</td>
	                        		<td width="10%" class="right_style" id="terTran36">0</td>
	                        		<td width="10%" class="right_style" id="terTran46">0</td>
	                        		<td width="10%" class="right_style" id="terTran56">0</td>
	                            </tr>
	      			            <tr>
	                                <td width="10%" class="center_style">통신에러<br>건수</td>
	                                <!-- <td  width="10%" class="right_style" id="terTran54">0</td> -->
	                                <td width="10%" class="right_style" id="terTran14" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=NSG!errType=CONNECTION">0</td>
	                         		<td width="10%" class="right_style" id="terTran24" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=DSG!errType=CONNECTION">0</td>
	                        		<td width="10%" class="right_style" id="terTran34" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=GSG!errType=CONNECTION">0</td>
	                        		<td width="10%" class="right_style" id="terTran44" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ASG!errType=CONNECTION">0</td>
	                        		<td width="10%" class="right_style" id="terTran54">0</td>
	                            </tr>
                      			<tr>
	                            	<td width="10%" class="center_style">통신에러<br>증가</td>
	                                <!-- <td  width="10%" class="right_style" id="terTran57">0</td> -->
	                                <td width="10%" class="right_style" id="terTran17">0</td>
									<td width="10%" class="right_style" id="terTran27">0</td>
	                        		<td width="10%" class="right_style" id="terTran37">0</td>
	                        		<td width="10%" class="right_style" id="terTran47">0</td>
	                        		<td width="10%" class="right_style" id="terTran57">0</td>
	                            </tr>
	      			    	</tbody>
                      </table>
						<!-- 에러내용 끝 --> 
					 <table border="0" cellpadding="0" cellspacing="0" class="table uncompleted">
						<thead>
							<tr>
								<th width="10%">정상송신</th>  
								<th width="10%">정상수신</th>
								<th width="10%">에러송신</th>
								<th width="10%">에러수신</th>  
								<th width="10%">대기송신</th>                                                                     
								<th width="10%">대기수신</th>
							</tr>
						</thead>
						<tbody>	
                    		<tr>
				            	<td width="10%" class="right_style" id="terTran61">0</td>
                        		<td width="10%" class="right_style" id="terTran62">0</td>
                        		<td width="10%" class="right_style" id="terTran63" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ISG!errType=S">0</td>
                        		<td width="10%" class="right_style" id="terTran64" data-value="/mobile/chk/systemMon.sp?routeURL=eaierr.jsp^systemType=ISG!errType=R">0</td>
                        		<td width="10%" class="right_style" id="terTran65">0</td>
                        		<td width="10%" class="right_style" id="terTran66">0</td>
                      		</tr>
                      		</tbody>
	                   </table>
          </div>
        </div>
      </div>
    </div>
  </div>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/jquery/dist/jquery.min.js"></script>
  <script type="text/javascript" src="../../mobile/res/klh/chk/assets/lib/bootstrap/dist/js/bootstrap.min.js"></script>
</body>
</html>