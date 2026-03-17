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
var url      = '<c:url value="/onl/adapter/sna/snaLuLogMan.json" />';
var url_view = '<c:url value="/onl/adapter/sna/snaLuLogMan.view" />';

function init(logType) {
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO',"logType":logType},
		success:function(json){
			
			if(logType == ''){
				new makeOptions("CODE","NAME").setObj($("select[name=searchLogLevel]")).setData(json.logLevelRows).setFormat(nameOptionFormat).rendering();
			}
			
			$("select[name=searchInstNm] option").remove();
			new makeOptions("CODE","NAME").setObj($("select[name=searchInstNm]")).setData(json.serverRows).setFormat(codeOptionFormat).rendering();
			
			putSelectFromParam();
			
			if(typeof callback === 'function') {
				callback(key);
			}
						
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}


$(document).ready(function() {	
	
	init('');	
	
    var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
    
	$('#grid').jqGrid({
		datatype:"json",
		/* mtype: 'POST',
		url: url,  */
		postData : gridPostData,
		colNames:['로그내용',
                  '로그내용',
                  '로그내용'
                  ],
		colModel:[
				{ name : 'hostNm'           , align:'center'   ,width:70 },
				{ name : 'taskCode'         , align:'left'     ,width:80 },
				{ name : 'luGroup'          , align:'left'     ,width:120 }
				
				],
        jsonReader: {
             repeatitems:false
        },	         
// 		pager : $('#pager'),
// 		page : '${param.page}',
		rowNum : 10000,
	    //autoheight: true,
	    height : '550',
		autowidth: true,
		viewrecords: true,
		loadComplete:function (d){
	    	
	    },
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
	                    '에러:  세션이 종료되었습니다. ');
	    		parent.location.href='<%=request.getContextPath()%>/';	
	    	}
        	
    	},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},			
		ondblClickRow: function(rowId) {
		}
			
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		postData["logType"] = $("input[name=logType]:checked").val();
		postData["searchText"] = $("input[name=searchText]").val();
		$("#grid").setGridParam({ url:url, postData: postData}).trigger("reloadGrid");
	});
	
	$("input[name=logType]").change(function(){
		var logType = $(this).val();
		
		init(logType);
	});
	
	buttonControl();
	
	
	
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
				<div class="search_wrap">
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />
				</div>
				<div class="title">SNA LU0 로그 정보</div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:130px;">로그구분</th>
							<td>
								<input type="radio" name="logType" value="WCA"  checked/><label for="logType_1">WCA</label>
								<input type="radio" name="logType" value="SNA"  /><label for="logType_2">SNA</label>
							</td>
							<th style="width:130px;">로그레벨</th>
							<td>
								<div>	
									<select name="searchLogLevel" value="${param.searchLogLevel}" style="width:100%;"> 
									</select>
								</div>
							</td>
						</tr>
						<tr>
							<th style="width:130px;">EAI서버인스턴스명</th>
							<td>
								<div>	
									<select name="searchInstNm" value="${param.searchInstNm}" style="width:100%;"> 
									</select>
								</div>
							</td>
							<th style="width:130px;">조건</th>
							<td>
								<input type="text" name="searchText" />
							</td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

