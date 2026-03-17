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
var url      ='<c:url value="/onl/admin/adapter/spcfTmAdapterMan.json" />';
var url_view ='<c:url value="/onl/admin/adapter/spcfTmAdapterMan.view" />';
var url_excel='<c:url value="/onl/admin/adapter/spcfTmAdapterMan.excel" />';
function init(callback){
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=searchAdptrMngDstCd]")).setData(json.adptrTypeRows).setNoValueInclude(true).setFormat(codeName3OptionFormat).rendering();
				putSelectFromParam();
				//$("select[name=eaiBzwkDstcd]").searchable();
				setSearchable('searchEaibzwkdstcd');
				if (typeof callback === 'function') {
					callback();
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
}
function detail(){
	
}


function dataFormater(cellvalue, options, rowObject){ 
	if (cellvalue==null|| cellvalue==undefined) return "";
	var display = "<%=localeMessage.getString("spcfAdtr.formatter1") %>";
	
	if(cellvalue == '1'){
		display="Daily";
	}else if(cellvalue == '2'){
		display="<%=localeMessage.getString("spcfAdtr.formatter2") %>";
	}
	return display;
}	

function dateFormater(cellvalue, options, rowObject){ //20190513134307
	if (cellvalue==null|| cellvalue==undefined) return "";
	//if (cellvalue.trim().length !=14) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"년 ";
	display=display+cellvalue.substr(4,2)+"월 ";
	display=display+cellvalue.substr(6,2)+"일 ";
	display=display+cellvalue.substr(8,2)+":";
	display=display+cellvalue.substr(10,2);
	return display;
}	


function list(_page)
{   
	var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$("#grid").setGridParam({ url:url, postData: postData}).trigger("reloadGrid");
}


$(document).ready(function() {	
	
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		colNames:['<%= localeMessage.getString("spcfAdtr.adptrbzwkgroupname") %>',
                  '<%= localeMessage.getString("spcfAdtr.adptrmngdstcd") %>',
                  '<%= localeMessage.getString("spcfAdtr.adptrstarthms") %>',
                  '<%= localeMessage.getString("spcfAdtr.adptrstophms") %>',
                  '<%= localeMessage.getString("spcfAdtr.lastamnuserid") %>',
                  '<%= localeMessage.getString("spcfAdtr.lastamndyms") %>'
                  ],
		colModel:[
				{ name : 'ADPTRBZWKGROUPNAME' , align:'left'    ,width:100},
				{ name : 'ADPTRMNGDSTCD' 	  , align:'center'  ,width:50 , formatter:dataFormater },
				{ name : 'ADPTRSTARTHMS'      , align:'left'  	,width:50 },
				{ name : 'ADPTRSTOPHMS'       , align:'left'  	,width:50 },
				{ name : 'LASTAMNUSERID'      , align:'center'  ,width:50 },
				{ name : 'LASTAMNDYMS'        , align:'center'  ,width:50 , formatter: dateFormater}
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
		loadComplete:function (d){
			
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
	    		alert('HTTP status code: ' + jqXHR.status + '\n' +
	                    '에러:  세션이 종료되었습니다. ');
	    		parent.location.href='<%=request.getContextPath()%>/';	
	    	}
        	
    	},
		gridComplete : function(d) {
				var colModel = $(this).getGridParam("colModel");
				for (var i = 0; i < colModel.length; i++) {
					$(this).setColProp(colModel[i].name,{sortable : false});
				}

		},
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';
        	url2 += '&sortName='+$("#grid").getGridParam("sortname");
        	url2 += '&sortOrder='+$("#grid").getGridParam("sortorder");            
			//검색값
            url2 += '&'+getSearchUrl();
            
            //key값
            url2 += '&adptrBzwkGroupName='+rowData['ADPTRBZWKGROUPNAME'];
            goNav(url2);
        },
        onCellSelect: function(rowId, index, contents, event){
        
       }
       
	});
	

	$("#btn_search").click(function(){
		$('#gridDetail').jqGrid('clearGridData');
		list("1");
	});
	
	$("#btn_new").click(function(){
		var url2 = '<c:url value="/onl/admin/adapter/spcfTmAdapterMan.view"/>';
		url2 += '?cmd=DETAIL';
		url2 += '&page='+$("#grid").getGridParam("page");
		url2 += '&returnUrl='+getReturnUrl();
        url2 += '&menuId='+'${param.menuId}';
        url2 += '&sortName='+$("#grid").getGridParam("sortname");
        url2 += '&sortOrder='+$("#grid").getGridParam("sortorder");
		//검색값
        url2 += '&'+getSearchUrl();
		
        goNav(url2);
	});

	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%= localeMessage.getString("spcfAdtr.title")%>');
		return false;
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
		
	
	buttonControl();
	init(list);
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
			<div class="content_middle">
				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_excel" level="R" ><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_new" level="W" ><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="R"/> --%>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" /> --%>
				</div>
				<div class="title"><%=localeMessage.getString("spcfAdtr.title") %><span class="tooltip"><%= localeMessage.getString("spcfAdtr.tooltip") %></span></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:15%;"><%=localeMessage.getString("spcfAdtr.searchAdprGrp") %></th>
								<td style="width:35%;">
									<input type="text" name="searchAdptrBzwkGroupName" value="${param.searchAdptrBzwkGroupName}">
								</td>
								<th style="width:15%;"><%=localeMessage.getString("spcfAdtr.searchmngCd") %></th>
								<td style="width:35%;">
									<div style="position: relative; width: 100%;">
											<select name="searchAdptrMngDstCd" value="${param.searchAdptrMngDstCd} }">
											</select>
									</div>
								</td>
							</tr>
						</tbody>
					</table>
				</form>
				 <table id="grid" ></table>
				<div id="pager"></div> 
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>

