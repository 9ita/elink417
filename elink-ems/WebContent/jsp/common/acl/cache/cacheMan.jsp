<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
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
$(document).ready(function() {
	
    $("#bt_delete").click(function() {
        console.log('bt_delete')
        var postData = $('#ajaxForm').serializeArray();
        postData.push({ name: "cmd" , value:"UPDATE"});
        
        var confirmOk = confirm("Cache ["+ $('#cacheName').val() +"] 를 삭제하시겠습니까?");
        if (!confirmOk) {
            return;
        }
        
        $.ajax({
            type : "POST",
            url: '<c:url value="/common/acl/cache/cacheMan.json" />',
            data:postData,
            success:function(args){
                alert("삭제 되었습니다.");
            },
            error:function(e){
                alert(e.responseText);
            }
        });
    });
	
	buttonControl();
});
</script>
</head>
    <body>
        <div class="right_box">

            <!-- path -->
            <div class="content_top">
                <ul class="path">
                    <li><a href="#">${rmsMenuPath}</a></li>
                </ul>
            </div><!-- end content_top -->
            <div class="content_middle" id="content_middle">
                <!-- button -->
                <div class="search_wrap">
                </div>
                <!-- title -->
                <div class="title">
                	Cache 관리</div>

                <form id="ajaxForm">
                    <select id="cacheName" name="cacheName" >
                        <option value="CLEAR_ALL">전체 Cache 삭제</option>
                        <c:forEach items="${values }" var="cacheName">
                            <option value="${cacheName }">${cacheName }</option>
                        </c:forEach>
                    </select>
                    <br /><br /> <img id="bt_delete" alt=""
					src="<c:url value="/images/bt/bt_delete.gif"/>" level="W" />
			</form>
            </div><!-- end content_middle -->
        </div><!-- end right_box -->
    </body>
</html>

