<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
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

var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
var devSvr		= <%=SystemUtil.isDevServer()%>;
var prdSvr		= <%=SystemUtil.isProdServer()%>;
var stgSvr		= <%=SystemUtil.isStagingServer()%>;
var svrType		= '';

function viewChange(e) {
	if (e.value == "1"){
		$("#clone").show();
		$("input[name=searchBjobBzwkPrcssDstcd]").css({'background-color' : '#e5e5e5'});
		$("input[name=cloneBjobBzwkPrcssDstcd]").css({'background-color' : '#e5e5e5'});
		$("input[name=cloneBjobBzwkPrcssDstcd]").focus();
    } else {
		$("#clone").hide();
		$("input[name=searchBjobBzwkPrcssDstcd]").css({'background-color' : ''});
    }
}

function getGridData() {
	var id = "grid";
	var data = new Array();
	var ids = $("#grid").jqGrid('getDataIDs');
	
	for(var i=0;i<ids.length;i++){
		if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
			data.push($("#grid").getRowData(ids[i]));
		}
	}
	
	return data;
}

function lpad(str, padLen, padStr) {
	if (padStr.length > padLen) {
		alert("좌측에 채우고자 하는 문자열이 요청 길이보다 큽니다.");
		return str;
	}
	str += "";
	padStr += "";
	while (str.length < padLen) str = padStr + str;
	str = str.length >= padLen ? str.substring(0, padLen) : str;
	return str;
}

function cloneunformatter(cellvalue, options, rowObject) {
	return "";
}

function cloneformatter(cellvalue, options, rowObject) {
	var rowId = options["rowId"];
	var url = 'src=<c:url value="/img/btn_grid_clone.png" />';
	return "<img id='btn_pop_clone' name='img_clone_"+rowId+"' "+url+ " class='btn_img'/>";
}

 $(document).ready(function() {	
	
	var url = '<c:url value="/bap/admin/message/flowStepMan.json" />';
	var url_view = '<c:url value="/bap/admin/message/flowStepMan.view" />';
	
	if(devSvr) {
		svrType = "stg";
	} else if (stgSvr){
		svrType = "prod";
	} else if (!prdSvr){
		svrType = "dev";
	}
	
	// 일괄전송전문관리 모든 TAB의 조회조건을 특정 업무구분코드로 동기화한다.
	<% String sessionAttr = (String)session.getAttribute("searchbjobBzwkPrcssDstcd"); %>
	var sessionAttr = "<%= sessionAttr %>";
	if (sessionAttr != "null" && sessionAttr != "") {
		$("input[name=searchBjobBzwkPrcssDstcd]").val(sessionAttr); 
	}
	 
	var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:[
					'처리구분코드',
					'단계구분코드',
					'단계유형명',
					'흐름컴포넌트명',
					'전문클래스ID',
					'단위전문길이',
					'작업노드설명',
					'복제'
                  ],
                  
		colModel:[
				{ name : 'BJOBBZWKPRCSSDSTCD'  	, align:'left'	,width:40	,sortable:false  },
				{ name : 'BJOBSTGEDSTCD'        , align:'left'	,width:40  },
				{ name : 'BJOBSTGEPTRNNAME'     , align:'left'	,width:40  },
				{ name : 'BJOBFLOWCMPONAME'     , align:'left'	,width:40  },
				{ name : 'TELGMCLSID'           , align:'left'	,width:40  },
				{ name : 'UNITTELGMLEN'         , align:'left'	,width:40  },
				{ name : 'BJOBNODEDESC'         , align:'left'	,width:40, hidden : false  },
				{ name : 'CLONE' 				, align:'center',width:10, unformat:cloneunformatter, formatter:cloneformatter} 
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
		multiselect: true,
		multiboxonly: false,
		rowList : eval('[${rmsDefaultRowList}]'),
		loadComplete : function(rowId) {
			$("img[name^=img_clone]").click(function() {
				var name = $(this).attr("name");
				var rowId = name.split("_")[2];
				var rowData = $('#grid').getRowData(rowId);
				
				var postData = $('#ajaxForm').serializeArray();
				var urlPost ='<c:url value="/bap/admin/message/flowStepMan.json" />';

				var bjobStgeDstcd = rowData["BJOBSTGEDSTCD"].trim();
				var cloneBjobStgeDstcd = bjobStgeDstcd.substring(0,1)+lpad(Number(bjobStgeDstcd.substring(2,5))+10, 4, "0");
				
				postData.push({name: "bjobBzwkPrcssDstcd", value:rowData["BJOBBZWKPRCSSDSTCD"].trim()});
				postData.push({name: "telgmClsID", value:rowData["TELGMCLSID"].trim()});
	  			postData.push({name: "bjobStgeDstcd", value:cloneBjobStgeDstcd});
	  			postData.push({name: "bjobStgePtrnName", value:rowData["BJOBSTGEPTRNNAME"]});
	  			postData.push({name: "bjobFlowCmpoName", value:rowData["BJOBFLOWCMPONAME"]});
	  			postData.push({name: "unitTelgmLen", value:rowData["UNITTELGMLEN"]});
	  			postData.push({name: "bjobNodeDesc", value:rowData["BJOBNODEDESC"]});
	  			postData.push({name: "cmd", value:"INSERT"});
	  			
				$.ajax({
					type : "POST",
					url:urlPost,
					data:postData,
					success:function(args){
					},
					error:function(e){
						alert(e.responseText);
					}
				});
					
				$("input[name=searchBjobBzwkPrcssDstcd]").val(rowData["BJOBBZWKPRCSSDSTCD"].trim());
				$("#btn_search").click();
			});
		},
		gridComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});	//그리드 헤더 화살표 삭제(정렬X)		
			}
		
		},			
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var key = rowData['BJOBBZWKPRCSSDSTCD'];
            var key2 = rowData['BJOBSTGEDSTCD'];
            var url = url_view;
            url = url + '?cmd=DETAIL';
            url = url + '&page='+$(this).getGridParam("page");
            url = url + '&returnUrl='+getReturnUrl();
            url = url + '&menuId='+'${param.menuId}';
			//검색값
            url = url + '&'+getSearchUrl();
            //key값
            url = url + '&key='+key;
            url = url + '&key2='+key2;
            goNav(url);
        }      
	});
	
	
	resizeJqGridWidth('grid','content_middle','1000');

	$("#btn_search").click(function(){
	    var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url = url_view;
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

	$("#btn_delete").click(function() {
		
		var data = getGridData();

		if(data.length == 0){
			alert("삭제 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "삭제하시겠습니까?" ) != true ) return;			
		
		var bjobBzwkPrcssDstcdList = [];
		var bjobStgeDstcdList = [];
		for (var i = 0; i <data.length; i++) {
			bjobBzwkPrcssDstcdList.push(data[i]["BJOBBZWKPRCSSDSTCD"].trim());
			bjobStgeDstcdList.push(data[i]["BJOBSTGEDSTCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DELETE"
		});
		postData.push({
			name : "bjobBzwkPrcssDstcdList",
			value : bjobBzwkPrcssDstcdList
		});
		postData.push({
			name : "bjobStgeDstcdList",
			value : bjobStgeDstcdList
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert("업무흐름단계 "+data.length+"건이 삭제 되었습니다.");
				$("#btn_search").click();
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});	
	
	$("#clonYn").val("0").attr("selected","selected");
	
	$("#btn_clone").click(function(){

		var searchBjobBzwkPrcssDstcd = $("input[name=searchBjobBzwkPrcssDstcd]").val().trim();
		var cloneBjobBzwkPrcssDstcd = $("input[name=cloneBjobBzwkPrcssDstcd]").val().trim();
		var cloneTelgmClsID = $("input[name=cloneTelgmClsID]").val().trim();

		if (searchBjobBzwkPrcssDstcd == "") {
			alert("대상 업무처리구분코드를 입력해 주세요.");
			return;
		} else if (cloneBjobBzwkPrcssDstcd == "") {
			alert("복제 업무처리구분코드를 입력해 주세요.");
			return;
		}
		
		var data = getGridData();
		
		if(data.length == 0){
			alert("복제 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "복제하시겠습니까?" ) != true ) return;
		
		for (var i = 0; i <data.length; i++) {
			var postData = $('#ajaxForm').serializeArray();
			var urlPost ='<c:url value="/bap/admin/message/flowStepMan.json" />';

			var bjobBzwkPrcssDstcd = data[i]["BJOBBZWKPRCSSDSTCD"].trim();
			postData.push({name:"bjobBzwkPrcssDstcd", value:bjobBzwkPrcssDstcd.replace(searchBjobBzwkPrcssDstcd,cloneBjobBzwkPrcssDstcd)});

			var telgmClsID = data[i]["TELGMCLSID"].trim();
			if ( telgmClsID != "" && cloneTelgmClsID != "") {
				postData.push({name:"telgmClsID", value:telgmClsID.replace(telgmClsID,cloneTelgmClsID)});
			} else {
				postData.push({name:"telgmClsID", value:telgmClsID});
			}
  			postData.push({name: "bjobStgeDstcd", value:data[i]["BJOBSTGEDSTCD"]});
  			postData.push({name: "bjobStgePtrnName", value:data[i]["BJOBSTGEPTRNNAME"]});
  			postData.push({name: "bjobFlowCmpoName", value:data[i]["BJOBFLOWCMPONAME"]});
  			postData.push({name: "unitTelgmLen", value:data[i]["UNITTELGMLEN"]});
  			postData.push({name: "bjobNodeDesc", value:data[i]["BJOBNODEDESC"]});
  			postData.push({name: "cmd", value:"INSERT"});
  			
			$.ajax({
				type : "POST",
				url:urlPost,
				data:postData,
				success:function(args){
				},
				error:function(e){
					alert(e.responseText);
				}
			});
		}
		alert("업무흐름단계 "+data.length+"건이 복제되었습니다.");
		$("input[name=searchBjobBzwkPrcssDstcd]").val(cloneBjobBzwkPrcssDstcd);
		$("#btn_search").click();
	});
	
	$("#btn_download_sql").click(function() {
		
		var data = getGridData();
		
		if(data.length == 0){
			alert("입력쿼리 다운로드 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "입력쿼리를 다운로드하시겠습니까?" ) != true ) return;
		
		var bjobBzwkPrcssDstcdList = [];
		var bjobStgeDstcdList = [];
		for (var i = 0; i <data.length; i++) {
			bjobBzwkPrcssDstcdList.push(data[i]["BJOBBZWKPRCSSDSTCD"].trim());
			bjobStgeDstcdList.push(data[i]["BJOBSTGEDSTCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		var sqlFileName = "FLOW_STEP_INPUT_QUERY.sql";
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "searchBjobBzwkPrcssDstcdList",
			value : bjobBzwkPrcssDstcdList
		});
		postData.push({
			name : "searchBjobStgeDstcdList",
			value : bjobStgeDstcdList
		});
		postData.push({
			name : "fileName",
			value : sqlFileName
		});

		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				var filePath = args.path;
				var url2 = url_view + "?cmd=LIST_FILE_DOWNLOAD";
		      	url2 = url2 + '&returnUrl='+getReturnUrl();
		      	url2 = url2 + '&menuId='+'${param.menuId}';
			    url2 = url2 + '&filePath='+filePath;
			    url2 = url2 + '&fileName='+sqlFileName;
		            	
				goNav(url2);
				
				alert("메시지흐름단계 입력 SQL문이 다운로드되었습니다.")
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	
	$("img[id=btn_clone_"+svrType+"]").click(function() {

		var data = getGridData()
		
		if(data.length == 0){
			alert("복사 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "복사하시겠습니까?" ) != true ) return;
		
		var bjobBzwkPrcssDstcdList = [];
		var bjobStgeDstcdList = [];
		for (var i = 0; i <data.length; i++) {
			bjobBzwkPrcssDstcdList.push(data[i]["BJOBBZWKPRCSSDSTCD"].trim());
			bjobStgeDstcdList.push(data[i]["BJOBSTGEDSTCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "searchBjobBzwkPrcssDstcdList",
			value : bjobBzwkPrcssDstcdList
		});
		postData.push({
			name : "searchBjobStgeDstcdList",
			value : bjobStgeDstcdList
		});		
		postData.push({
			name : "svrType",
			value : svrType
		});
		
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
 				if (args.result != "" && args.error == "") {
					alert("메시지흐름단계 "+data.length+"건이 복사되었습니다.");
				} else if (args.error != "") {
					if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
						alert("일부 메시지흐름단계가 이미 존재하여 복사되지 않었습니다.");
					} else {
						alert("오류가 발생하여 복사되지 않았습니다. 오류 : "+args.error);
					}
				}
 				goNav(returnUrl);
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
	});
	buttonControl();
	
	if(devSvr) {
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_prod");
		setBtnHide(roleString, "admin", "btn_clone_stg");
	} else if (stgSvr){
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, "admin", "btn_clone_prod");			
	} else if (prdSvr){
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, " ", "btn_clone_dev");
	} else {
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, "admin", "btn_clone_dev");
	}
	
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
					<!-- <img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" /> -->
					<!-- <img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" /> -->
					<!-- <img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" /> -->
					<!-- 신규 -->
					<button type="button" class="cssbtn" id="btn_new" level="W"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
					<!-- 삭제 -->
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" ><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button>
					<!-- 검색 -->
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title">흐름단계 리스트<span class="tooltip">흐름단계 리스트를 관리합니다</span></div>
				
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:120px;">업무처리구분코드</th>
							<td style="width:200px;"><input type="text" name="searchBjobBzwkPrcssDstcd" value="${param.searchBjobBzwkPrcssDstcd}"></td>
							<th style="width:120px;">단계구분코드</th>
							<td style="width:200px;"><input type="text" name="searchBjobStgeDstcd" value="${param.searchBjobStgeDstcd}"></td>
<%--						<th style="width:120px;">흐름콤포넌트명</th>
							<td style="width:200px;"><input type="text" name="searchBjobFlowCmpoName" value="${param.searchBjobFlowCmpoName}"></td> --%>
							<th style="width:120px;">전문클래스ID</th>
							<td style="width:200px;"><input type="text" name="searchTelgmClsID" value="${param.searchTelgmClsID}"></td>
							<th style="width:120px;">복제 사용여부</th>
							<td style="width:200px;">
								<div class="select-style">							
								<select name="clonYn" id="clonYn" readonly="readonly" onchange="viewChange(this)">
									<option value="1">사용함</option>
									<option value="0">사용안함</option>
								</select>								
							</td>
						</tr>
						<tr id="clone" hidden="hidden">
							<th style="width:120px;">복제 업무처리구분코드</th>
							<td colspan="3"><input type="text" name="cloneBjobBzwkPrcssDstcd"></td>
							<th style="width:120px;">복제 전문클래스ID</th>
							<td colspan="3"><input type="text" name="cloneTelgmClsID" style="display:inline-block; width:calc(100% - 90px);">
								<img id="btn_clone" src="<c:url value="/img/btn_clone1.png" />" level="W" status="LIST" class="btn_img"/>
								<img id="btn_download_sql" src="<c:url value="/img/icon_download.png"/>" class="btn_img" level="W" status="DETAIL"/>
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