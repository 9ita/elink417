<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>

<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
	String loginUser = SessionManager.getUserId(request);
	String loginUserName = SessionManager.getUserName(request);
%>

<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>

<script language="javascript" >
var url      ='<c:url value="/common/board/dataBoardMan.json" />';
var url_view ='<c:url value="/common/board/dataBoardMan.view" />';
var url_upload ='<c:url value="/common/board/dataBoardMan.file" />';

var replay ="${param.replay}";

var loginUser = "<%=loginUser %>";
var loginUserName = "<%=loginUserName %>";

var isDetail = false;

function isValid(){
	var t = $('input[name=title]');
	var c = $('textarea[name=ctnt]');
	if(t.val() == "" || t.val().trim().length == 0){
		alert("<%= localeMessage.getString("board.title.validate") %>");
		t.select();
		return false;
	}
	
	if(c.val() == "" || c.val().trim().length == 0){
		alert("<%= localeMessage.getString("board.ctnt.validate") %>");
		c.select();
		return false;
	}
	
	return true;
}

function init(url,key,callback){
	if(typeof callback === 'function') {
		callback(url,key);
	}	
}

function detail(url,key){
	if (!isDetail) {
		$("#userIdName").text(loginUserName + " (" + loginUser +")");
		$("input[name=author]").val(loginUser);
		$("input[name=authorName]").val(loginUserName);
		$("#trUploadedFile").css("display","none");
		return;
	}
	
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL', seqNo : key},
		success:function(json){
			var data = json;
			$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
			});
			
			//------------------------------------------------------------------
			// multi를 지원할 경우 아래를 주석처리
			// 답변버튼은 최상위레벨이고, 답변이 없는 경우만
			if( $("input[name=lvl]").val() != "1" 
					|| $("input[name=answer]").val() =='1'
					) {				
				$("#btn_reply").css('display',"none");				
			}
			//------------------------------------------------------------------
			
			// 작성자 display 처리
			var author = $("input[name=author]").val();
			var authorName = $("input[name=authorName]").val();
			$("#userIdName").text(authorName +" ("+author+")");
			
			var fileNameArr = data['FILENAME'].split("\t");
			var pathArr = data['LOCATION'].split("\t");
			var htmlStr = "";
			if(fileNameArr[0]){
				for(var i=0; i<fileNameArr.length; i++){
					htmlStr+='<a href="javascript:download(\''+pathArr[i]+'\');">'
							+	'<p>'
							+		'<img src="<c:url value="/images/icon_item.png"/>"/> &nbsp; '+fileNameArr[i]
							+	'</p>'
							+'</a>';
				}
			$("#uploadList").html(htmlStr);
			}
			else {
				$("#uploadList").html("");
			}
			
			$("input[name=menuId]").val("${param.menuId}");
			
			boardControl();
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var key ="${param.seqNo}";
	$("input[name=author]").attr('readonly',true);
	if (key != "" && key !="null"){
		isDetail = true;
	}
	
	init(url,key,detail);
	
	$("#btn_reply").click(function() {
		 var url2 = url_view;
         url2 += '?cmd=DETAIL';
         url2 += '&returnUrl='+getReturnUrl();
         url2 += '&menuId='+'${param.menuId}';
         //key값
         url2 += '&seqNo='+key;
         url2 += '&replay=1';         
         goNav(url2);
	});
	
	$("#btn_modify").click(function() {
		if (!isValid())return;
		if (isDetail){
			$("input[name=cmd]").val("UPDATE");
		}
		else{
			$("input[name=cmd]").val("INSERT");
		}
		
		if(replay == '1') {			
			$("input[name=cmd]").val("INSERT");
		}
		
		$("#ajaxForm").submit();
	});
	
	$("#btn_delete").click(function(){
		$("input[name=cmd]").val("DELETE");
		var postData = $('#ajaxForm').serializeArray();
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("<%= localeMessage.getString("common.deleteMsg") %>");
				goNav(returnUrl);//LIST로 이동

			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});	

	$("#btn_previous").click(function(){
		goNav(returnUrl);//LIST로 이동
	});
	$("#file").change(function(){
		$("#fileList").html("");
		var files = document.getElementById("file").files;
		var file ;
		var strHtml="";
		
		if(files.length>7){	//DB컬럼 길이가 500이라서 7개까지가 max..
			alert("첨부파일 최대갯수는 7개 입니다.");
			if(isChromeBrowse){	//ie
				$("#file").replaceWith($("#file").clone(true));
			}else{
				$("#file").val("");
			}
			return;
		}
		for(var i=0; i<files.length; i++){
			file = files[i];
			strHtml+="<p>"+file.name+"</p>";
		}
		
		$("#fileList").html(strHtml);
	});
	
	buttonControl(isDetail);		
});
 
 function download(path) {
	var seqNo = "${param.seqNo}";
	var dowload_url = "<c:url value="/common/board/dataBoardMan.file" />?cmd=DOWNLOAD&seqNo=" +seqNo+"&path="+path;
	
	if(seqNo != "") {
	 	location.href = dowload_url;
	}
 }

 function boardControl() {
	var obj = $("div[class=title]");
	var author = $("input[name=author]").val();
		
	// edit only, author user
	if(loginUser != author) {
		 $("#btn_modify").hide();
		 $("#btn_delete").hide();
		 $("#trUploadingFile").css("display","none");
		 $("#trUploadedFileList").css("display","none");
		 $("input[name=title]").attr('readonly',true);
		 $("textarea[name=ctnt]").attr('readonly',true);
	}
	
	if (isDetail) {
		if(replay == '1') {
			$("#btn_reply").hide();
			obj.html(obj.html()+" "+"<%= localeMessage.getString("board.headtitle.reply") %>");
			$("#trUploadedFile").css("display","none");
			$("#trUploadingFile").css("display","");
			$("#trUploadedFileList").css("display","");
			$("#btn_modify").show();
			$("input[name=title]").attr('readonly',false);
			 $("textarea[name=ctnt]").attr('readonly',false);
			 var title = $("input[name=title]").val();
			 $("input[name=title]").val("RE : " + title);
			 
			 var ctnt = $("textarea[name=ctnt]").val();
			 $("textarea[name=ctnt]").val("\n\n\n-------------------- <%= localeMessage.getString("board.ctnt.reply") %> --------------------\n" + ctnt);
		}
		else {
			obj.html(obj.html()+" "+"<%= localeMessage.getString("board.headtitle.view") %>");
		}
	}
	else {
		obj.html(obj.html()+" "+"<%= localeMessage.getString("board.headtitle.write") %>");
	}	
}
</script>
</head>
	<body>
		<div class="right_box">
			<div class="content_top">
				<ul class="path">
					<li><a href="#">${rmsMenuPath}</a></li>					
				</ul>
			</div><!-- end content_top -->
			<div class="content_middle">
				<div class="search_wrap">
					<img src="<c:url value="/img/btn_reply.png"/>" alt="" id="btn_reply" level="W" status="DETAIL" />
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>
					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				
					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>
				</div>
				<div class="title"><%= localeMessage.getString("dataBoard.title") %><span class="tooltip"><%= localeMessage.getString("dataBoard.tooltip") %></span></div>				
				
				<table id="grid" ></table>
				<div id="pager"></div>
				
				<!-- detail -->
				<form id="ajaxForm" method="POST" enctype="multipart/form-data" action="<c:url value="/common/board/dataBoardMan.file"/>">				
				<input type="text" name="seqNo"  style="display:none"/>			
				<input type="text" name="sortSeq"  style="display:none"/>
				<input type="text" name="lvlNo"  style="display:none"/>
 				<input type="text" name="lvl"  style="display:none"/>
 				<input type="text" name="answer"  style="display:none"/>
 				<input type="text" name="cmd" style="display:none" value="INSERT"/>
 				<input type="text" name="menuId" style="display:none" value="${param.menuId}"/>
 				
 				<input type="text" name="filename" style="display:none" />
 				<input type="text" name="author"  value="" style="display:none"/>
 				<input type="text" name="authorName"  value="" style="display:none"/>
				<table class="table_row" cellspacing="0">
					<tr>
						<th style="width:100;"><%= localeMessage.getString("board.author") %> *</th>
						<td><p id="userIdName"></p></td>
					</tr>
					<tr>
						<th style="width:100;"><%= localeMessage.getString("board.title") %> *</th>
						<td><input type="text"  name="title" /></td>
					</tr>
					<tr height="400px">
						<th style="width:100;"><%= localeMessage.getString("board.ctnt") %> *</th>
						<td><textarea  name="ctnt" style="height:100%"></textarea></td>
					</tr>
					<tr id="trUploadedFile">
						<th style="width:100;"><%= localeMessage.getString("board.filename") %></th>
						<td><div id="uploadList"></div></td>
					</tr>
					<tr id="trUploadingFile">
						<th style="width:100;" rowspan=2><%= localeMessage.getString("board.filename") %></th>
						<td><input type="file"  name="file" id="file" style="width:80%" multiple ></td>
					</tr>
					<tr id="trUploadedFileList">
						<td><div id = "fileList"></div></td>
					</tr>
				</table>
				</form>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

