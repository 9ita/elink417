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
var url      ='<c:url value="/onl/admin/common/comDomainMan.json" />';
var url_view ='<c:url value="/onl/admin/common/comDomainMan.view" />';
var url_excel ='<c:url value="/onl/admin/common/comDomainMan.excel" />';



$(document).ready(function() {

	putSelectFromParam();
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
 		url: url,
 		postData : gridPostData,
		colNames:['<%= localeMessage.getString("domain.name") %>',
                  '<%= localeMessage.getString("domain.type") %>',
                  '<%= localeMessage.getString("domain.option") %>',
                  '<%= localeMessage.getString("domain.value") %>',

                  ],
		colModel:[
				{ name : 'DOMAINNM' , align:'left'  },
				{ name : 'DOMAINTYPE' , align:'left'  },
				{ name : 'DOMAINOPTION'      , align:'left'  },
				{ name : 'DOMAINVAL'     , align:'left', hidden:true  },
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
			//$(this).setGridParam({datatype:'local'});
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	},
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId}';       
			//검색값
            url2 += '&'+getSearchUrl();
            
            //key값
            url2 += '&domainNM='+rowData['DOMAINNM'];
            goNav(url2);
            
        }
 
            		
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 += '?cmd=DETAIL';
		url2 += '&page='+$("#grid").getGridParam("page");
		url2 += '&returnUrl='+getReturnUrl();
        url2 += '&menuId='+'${param.menuId}';
		//검색값
        url2 += '&'+getSearchUrl();
		
        goNav(url2);
	});

	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); 
		$("#grid").setGridParam({ postData: postData, page : "1" }).trigger("reloadGrid");
	});
	$("#btn_excel").click(function(event) {
        event.stopPropagation(); // Do not propagate the event.
        // Create an object that will manage to download the file.
        var target = "excelDown" ; // iframe의 name
        //(url,cmd,gridObj,formObject,fileName,merge)
		gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'공통코드도메인');
		return false;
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
					<button type="button" class="cssbtn" id="btn_excel" level="W" ><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
					<button type="button" class="cssbtn" id="btn_new" level="W" ><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/> --%>
<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />		 --%>
				</div>
				<div class="title"><%= localeMessage.getString("domain.title") %></div>
				<form id="ajaxForm"  onsubmit="return false;">
					<table class="search_condition" cellspacing=0;>
						<tbody>
							<tr>
								<th style="width:10%; min-width:100px;"><%= localeMessage.getString("domain.type") %></th>
								<td>
									<div class="select-style">
										<select name="searchDomType" value="${param.searchDomType}">
											<option value=""><%= localeMessage.getString("combo.all") %></option>
											<option value="INPUT">INPUT</option>
											<option value="SELECT">SELECT</option>
											<option value="RADIO">RADIO</option>
											<option value="CHECK">CHECK</option>
										</select>	
									</div>
								</td>
								<th style="width:10%;  min-width:100px;"><%= localeMessage.getString("domain.option") %></th>
								<td>
									<div class="select-style">
										<select name="searchDomOpt" value="${param.searchDomOpt}">
											<option value=""><%= localeMessage.getString("combo.all") %></option>
											<option value="NONE">NONE</option>	
											<option value="CODE">CODE</option>
											<option value="SQL">SQL</option>
											<option value="MASKING">MASKING</option>
										</select>
									</div>
								</td>
								<th style="width:10%;  min-width:110px;"><%= localeMessage.getString("domain.name") %></th>
								<td>
									<input type="text" name="searchDomainNM" value="${param.searchDomainNM}">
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

