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

var url = '<c:url value="/common/scheduler/schedulerMan.json" />';

function init(){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=searchJobUseYn]")).setNoValueInclude(true).setNoValue("", 
						"<%= localeMessage.getString("combo.all")%>").setData(json.useYnTypeRows).setFormat(codeName3OptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=searchJobInst]")).setNoValueInclude(true).setNoValue("", 
					"<%= localeMessage.getString("combo.all")%>").setData(json.instanceList).rendering();
			
			if(typeof callback === 'function') {
				callback(url,key);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
$(document).ready(function() {
	init();
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	console.log(gridPostData);	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("scheduler.job") %> ',
				  '<%= localeMessage.getString("scheduler.desc") %> ',
                  '<%= localeMessage.getString("scheduler.cycle") %>',
                  '<%= localeMessage.getString("scheduler.class") %>',
                  '<%= localeMessage.getString("combo.useYn") %>',
                  '<%= localeMessage.getString("scheduler.instance") %>'
                  ,'<%= localeMessage.getString("scheduler.laststatus") %>'
                  ],
		colModel:[
				{ name : 'JOBNAME'      , align:'left'	, width : '80px', sortable:false  },
				{ name : 'JOBDESC'      , align:'left'  , width : '80px' },
				{ name : 'CRONDESC'     , align:'left'  , width : '100px' },
				{ name : 'JOBCLASSNAME' , align:'left'  },
				{ name : 'USEYN'        , align:'center', width : '20px'  },
				{ name : 'INSTANCENAME' , align:'left'  , width : '40px' },
				{ name : 'STATUS' 		, align:'center', width : '50px' }
				],
        jsonReader: {
             repeatitems:false
        },	          
		pager : $('#pager'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
		rowList : eval('[${rmsDefaultRowList}]'),
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},	
		loadComplete:function(d){
	    	//에러 행 색상 표시
	    	var rows = $(this).getDataIDs();
	    	for( var i= 0; i < rows.length; i++){
	    		var colName = "STATUS";
	    		var val = $("#grid").getCell(rows[i],colName);
	    		var color = "black";
	    		if(val.indexOf("success")>=0){
	    			if(val.indexOf("failed")>=0)		{ color = "orange";}
	    			else color = "blue";
	    		}else if(val.indexOf("started")>=0){
	    			if(val.indexOf("failed")>=0)		{ color = "purple";}
	    			else color = "green";		
	    		}else if(val.indexOf("failed")>=0){
	    			color = "red";
				}
	    		$("#grid").setCell(rows[i],colName,'',{color:color});
	    		//$("#"+rows[i]).find($("td[name=STATUS]")).css("color",color);
	    	} 
		},
		  loadError: function (jqXHR, textStatus, errorThrown) {
	        	var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	},	
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var url = '<c:url value="/common/scheduler/schedulerMan.view" />';
            url = url + '?cmd=DETAIL';
            url = url + '&page='+$(this).getGridParam("page");
            url = url + '&returnUrl='+getReturnUrl();
            url = url + '&menuId='+'${param.menuId}';
			//검색값
            url = url + '&'+getSearchUrl();
            //key값
            url = url + '&jobName='+rowData['JOBNAME'];
            goNav(url);
            
        }		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST");
		$("#grid").setGridParam({ postData: postData ,page:"1" }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url = '<c:url value="/common/scheduler/schedulerMan.view"/>';
		url = url + '?cmd=DETAIL';
		url = url + '&page='+$("#grid").getGridParam("page");
		url = url + '&returnUrl='+getReturnUrl();
        url = url + '&menuId='+'${param.menuId}';
		//검색값
        url = url + '&'+getSearchUrl();
		
        goNav(url);
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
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
					<button type="button" class="cssbtn" id="btn_new" level="W"><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	 --%>
				</div>
				<div class="title"><%= localeMessage.getString("scheduler.title") %></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:10%; min-width:110px;"><%= localeMessage.getString("scheduler.job") %></th>
							<td><input type="text" name="searchJobName" value="${param.searchJobName}"></td>
							<th style="width:10%; min-width:110px;"><%= localeMessage.getString("scheduler.desc") %></th>
							<td colspan="3"><input type="text" name="searchJobDesc" value="${param.searchJobDesc}"></td>
						</tr>		
						<tr>
							<th><%= localeMessage.getString("scheduler.class") %></th>
							<td><input type="text" name="searchJobClass" value="${param.searchJobClass}"></td>
							<th><%= localeMessage.getString("combo.useYn") %></th>
							<td><div class="select-style"><select name="searchJobUseYn" value="${param.searchJobUseYn}"/></div></td>
							<th style="width:10%; min-width:110px;"><%= localeMessage.getString("scheduler.instance") %></th>
							<td><div class="select-style"><select name="searchJobInst" value="${param.searchJobInst}"/></div></td>
						</tr>				
					</tbody>
				</table>
				
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

