<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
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

var queryGbn = "";
var infId    = "";
var query    = "";

$(document).ready(function() {
    queryGbn = window.dialogArguments["queryGbn"];
    infId = window.dialogArguments["infId"];
    query = window.dialogArguments["query"];
    if(queryGbn == "E"){
       $("#title").text("데이터추출쿼리");
    }if(queryGbn == "L"){
       $("#title").text("데이터적재쿼리");
    }if(queryGbn == "R"){
       $("#title").text("결과반영쿼리");
    }
    
    $("#query").text(query);
    
    $("#btn_apply").click(function(){
       if(!confirm($("#title").text() + "를 반영하시겠습니까?")){
           return;
       }
        var retData=new Object();
        retData['query']    = $("#query").val();      //어댑터ID
        window.returnValue     = retData;
        $("#btn_close").trigger("click");
    });
    $("#btn_close").click(function(){
        window.close();
    });
    
    $("input[name^=search]").keydown(function(key){
        if (key.keyCode == 13){
            $("#btn_search").click();
        }
    });
    
    $(window).resize(function(){
       
    });
    //buttonControl();
    
});

</script>
</head>
    <body>
        <div class="popup_box">
            <div class="search_wrap">
                <img src="<c:url value="/img/btn_apply.png"/>" alt="" id="btn_apply" level="R" />
                <img src="<c:url value="/img/btn_close.png"/>" alt="" id="btn_close" level="R" />    
            </div>
            <div class="title" id="title"></div>
            <textarea name="query" id="query" style="width:100%" rows="60" maxlength="32700"></textarea>
        </div><!-- end.popup_box -->
    </body>
</html>