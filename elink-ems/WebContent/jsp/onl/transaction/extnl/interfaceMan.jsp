<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");

%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >
var url      = '<c:url value="/onl/transaction/extnl/interfaceMan.json" />';
var url_view = '<c:url value="/onl/transaction/extnl/interfaceMan.view" />';

var selectName = "searchEaiBzwkDstcd";	// selectBox Name

function dateFormater(cellvalue, options, rowObject){
	if (cellvalue==null|| cellvalue==undefined) return "";
	if (cellvalue.trim().length < 16) return "";
	var display = "";
	display=display+cellvalue.substr(0,4)+"-";
	display=display+cellvalue.substr(4,2)+"-";
	display=display+cellvalue.substr(6,2)+" ";

	display=display+cellvalue.substr(8,2)+":";
	display=display+cellvalue.substr(10,2)+":";
	display=display+cellvalue.substr(12,2)+".";
	display=display+cellvalue.substr(14,2);

	return display;
}

	function init(callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_COMBO'},
			success:function(json){
				new makeOptions("CODE","NAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue("","전체").setData(json.bizList).setFormat(codeName3OptionFormat).rendering();

				setSearchable(selectName);	// 콤보에 searchable 설정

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
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ url:url,postData: postData, datatype : "json" }).trigger("reloadGrid");
	}
	
	function search(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ url:url,postData: postData ,page:1 }).trigger("reloadGrid");
	}
	function ioFormatter(cellvalue,options,rowObject){
		var serviceType = sessionStorage["serviceType"];
		if(cellvalue == "I"){
			if(serviceType == "EAI") return "당발";
			else if(serviceType =="FEP") return "타발";
		}else if(cellvalue =="O"){
			if(serviceType == "EAI") return "타발";
			else if(serviceType=="FEP") return "당발";	

		}

	}
$(document).ready(function() {	
	init(detail);
	$('#grid').jqGrid({
		datatype : "local",
		mtype : 'POST',
		//url : url,
		//postData : gridPostData,
		colNames : [ '업무구분',
		             'IF서비스코드',
		             '인터페이스ID설명',
		             '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
		             '당타발구분',
		             '전문요청구분',
		             '내외부구분',
		             '요청',
		             '응답',
					 '최종 수정자',
				     '수정일자'
		              ],
		colModel : [ { name : 'EAIBZWKDSTCD'            , align : 'center' , width:'40'	,sortable:false},
		             { name : 'EAISVCNAME'              , align : 'left'   , width:'100'},
		             { name : 'EAISVCDESC'              , align : 'left'   },
		             { name : 'EAITRANNAME'             , align : 'left'   , width:'150'},
		             { name : 'IO'                      , align : 'center' , width:'50' ,editoptions:{value:"I:당발;O:타발"}, formatter:"select"},
		             { name : 'SPLIZDMNDDSTCD'          , align : 'center' , width:'50' , edittype:'select',editoptions:{value:"S:요청;R:응답"}, formatter:"select"},
		             { name : 'STNDTELGMWTINEXTNLDSTCD' , align : 'center' , width:'50' , edittype:'select',editoptions:{value:"1:내부;2:외부"}, formatter:"select"},
		             { name : 'FROMNAME'                , align : 'center' , width:'40' },
		             { name : 'TONAME'                  , align : 'center' , width:'40' },
					 { name : 'AUTHOR'                  , align : 'center' , width:'40' },
					 { name : 'EAILASTAMNDYMS'			, align: 'center'  , formatter: dateFormater, width: "100"}
		],
		jsonReader : {
			repeatitems : false
		},
		pager : $('#pager'),
		page : '${param.page}',
		rowNum : '${rmsDefaultRowNum}',
		autoheight : true,
		height : $("#container").height(),
		autowidth : true,
		viewrecords : true,
		rowList : eval('[${rmsDefaultRowList}]'),
		loadComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});
			}
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
        	if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},		
		ondblClickRow : function(rowId) {
			var rowData = $(this).getRowData(rowId);
			var key = rowData['EAISVCNAME'];
			var url2 = url_view;
			url2 += '?cmd=DETAIL';
			url2 += '&page=' + $(this).getGridParam("page");
			url2 += '&returnUrl=' + getReturnUrl();
			url2 += '&menuId=' + '${param.menuId}';
			//검색값
			url2 += '&' + getSearchUrl();
			//key값
			url2 += '&eaiSvcName=' + key;
			goNav(url2);
		}
	});
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
		search();
	});
	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 += '?cmd=DETAIL';
		url2 += '&page='+$("#grid").getGridParam("page");
		url2 += '&returnUrl='+getReturnUrl();
        url2 += '&menuId='+'${param.menuId}';
		//검색값
        url2 += '&'+getSearchUrl();
		//key값
        url2 += '&eaiSvcName=';
		
        goNav(url2);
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
				</div>
				<div class="title">인터페이스ID 관리</div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("eaiMsg.bizCodeName")%></th>
							<td>
								<select name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
								</select>
							</td>
							<th style="width:180px;">IF서비스코드</th>
							<td>
								<input type="text" name="searchEaiSvcName" value="${param.searchEaiSvcName}">
							</td>
							<th style="width:180px;">인터페이스ID 설명</th>
							<td>
								<input type="text" name="searchEaiSvcDesc" value="${param.searchEaiSvcDesc}">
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

