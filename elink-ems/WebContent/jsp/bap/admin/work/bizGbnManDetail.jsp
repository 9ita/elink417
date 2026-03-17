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

	var url ='<c:url value="/bap/admin/work/bizGbnMan.json" />';
	var url_view ='<c:url value="/bap/admin/work/bizGbnMan.view" />';

    var isDetail = false;
    
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';

function isValid(){
	if($('input[name=bjobBzwkDstcd]').val() == ""){
      alert("일괄타입구분코드를 입력하여 주십시요.");
		return false;
	}else if($('input[name=bjobBzwkName]').val() == ""){
      alert("일괄타입구분명를 입력하여 주십시요.");
		return false;
	}
	
	return true;
}
function isValidGrid(){
	if($('select[name=addPrptyTypDstcd]').val() == ""){
		alert("프라퍼티구분코드를 선택하여 주십시요.");
		return false;
	}else if($('input[name=addPrptyName]').val() == ""){
		alert("프라퍼티명을 입력하여 주십시요.");
		return false;
	}else if($('input[name=addPrptyDesc]').val() == ""){
		alert("프라퍼티 설명을 입력하여 주십시요.");
		return false;
	}
	//중복체크
	var data = $("#grid").getRowData();
	for ( var i = 0; i < data.length; i++) {
		if (data[i]['PRPTYTYPDSTCD'] == $('select[name=addPrptyTypDstcd]').val()
		    && data[i]['PRPTYNAME'] == $('input[name=addPrptyName]').val()
		    ){
			alert("증복된 프라퍼티명이 존재합니다. 확인하여주십시요.");
		    return false;
		}
	}
	
	return true;
}

function unformatterFunction(cellvalue, options, rowObject){
	return "";
}

function formatterFunction(cellvalue, options, rowObject){
	var rowId = options["rowId"];
	var url = 'src=<c:url value="/img/btn_grid_delete.png" />';
	//var adptrIoDstCd    = options["colModel"]["ADPTRIODSTCD"];
	//var adptrPrptyName  = options["colModel"]["ADPTRPRPTYNAME"];
	return "<img id='btn_pop_delete' name='img_"+rowId+"' "+url+ " />";
}

function gridRendering(){
	$('#grid').jqGrid({
		datatype:"local",
		loadonce: true,
		rowNum: 10000,
		colNames:['프라퍼티타입',
                  '프라퍼티명',
                  '프라퍼티설명',
                  '삭제'
                  ],
		colModel:[
				{ name : 'PRPTYTYPDSTCD'   , align:'center' , width:30 ,
				          formatter: function (cellvalue) {
				              if ( cellvalue == 'O' ) {
				                  return '기관';
                              } else if (cellvalue == 'F') {
                                  return '파일';
                              } else {
                                  return cellvalue;
                              }
                          },
				          unformat: function (cellvalue) {
				              if ( cellvalue == '기관' ) {
				                  return 'O';
                              } else if (cellvalue == '파일') {
                                  return 'F';
                              } else {
                                  return cellvalue;
                              }
                          }
				 },
				{ name : 'PRPTYNAME' , align:'left'   , width:100},
				{ name : 'PRPTYDESC' , align:'left'   , width:200},
				{ name : 'DELETEYN'  , align:'center' , width:30, unformat: unformatterFunction, formatter: formatterFunction}
				],
        jsonReader: {
             repeatitems:false
        },	   
        loadComplete : function () {

        },
        onSortCol : function(){
        	return 'stop';	//정렬 방지
        },        
	    height: '300',
		autowidth: true,
		viewrecords: true
	});
	
	
	resizeJqGridWidth('grid','title','1000');	
}
function init(url,key,callback){
	$.ajax({  
		type : "POST",
		url: '<c:url value="/bap/admin/work/bizGbnMan.json" />',
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			if(typeof callback === 'function') {
				callback(url,key);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
}
function detail(url,key){
	if (!isDetail)return;
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL'
		    , bjobBzwkDstcd : key
		    },
		success:function(json){
			var data = json;
			var detail = json.detail;
			//adapterType
			$("input[name=bjobBzwkDstcd]").attr('readonly',true);
			$("input,select").each(function(){
				var name = $(this).attr('name').toUpperCase();
				$(this).val(detail[name]);
			});
			//Prop 
			$("#grid")[0].addJSONData(data);
        	$("img[name*=img]").click(function(){
				var name = $(this).attr("name");
				var rowId =name.split("_")[1];
				$('#grid').jqGrid('delRowData',rowId);
			});				
			
		},
		error:function(e){
			alert(e.responseText);
		}
	});

}
function propDetail(key) {
	$.ajax({
		type : "POST",
		url : url,
		dataType : "json",
		data : {
			cmd : 'LIST_PROP',
			bjobBzwkDstcd : key,   // 업무구분코드
		},
		success : function(json) {
			var data = json.prop;
			$("#grid")[0].addJSONData(data);
		},
		error : function(e) {
			alert(e.responseText);
		}
	});
}

function popupAfter(arg) {
	debugger;
    var args = null;
    
    if(arg == null || arg == undefined ) {//chrome
    	args = this.dialogArguments;
    	args.returnValue = this.returnValue;
    } else {//ie
    	args = arg;
    }
    
    propDetail(args.returnValue);
}

$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var url ='<c:url value="/bap/admin/work/bizGbnMan.json" />';
	var key ="${param.bjobBzwkDstcd}";
	
	if (key != "" && key !="null"){
		isDetail = true;
	}	
	
	if(devSvr) {
			svrType = "stg";
	} else if (stgSvr){
		svrType = "prod";
	} else if (!prdSvr){
		svrType = "dev";
	}
	
	gridRendering();

	init(url,key,detail);

	$("#btn_modify").click(function(){
		if (!isValid())return;

		if (isDetail) {
			if ( confirm( "수정하시겠습니까?" ) != true ) return;
		} else {
			if ( confirm( "등록하시겠습니까?" ) != true ) return;
		}
		
		var data     = $("#grid").getRowData();
		var gridData = new Array();
		for (var i = 0; i <data.length; i++) {
			gridData.push(data[i]);
		}
	
		//공통부만 form으로 구성
		var postData = $('#ajaxForm').serializeArray();
		postData.push({ name: "gridData" , value:JSON.stringify(gridData)});
		
		if (isDetail){
			postData.push({ name: "cmd" , value:"UPDATE"});
		}else{
			postData.push({ name: "cmd" , value:"INSERT"});
		}
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("저장 되었습니다.");
				goNav(returnUrl);//LIST로 이동
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	$("#btn_delete").click(function(){
		
		if ( confirm( "삭제하시겠습니까?" ) != true ) return;		
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({ name: "cmd" , value:"DELETE"});
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("삭제 되었습니다.");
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
	$("#btn_pop_input").click(function(){
		if (!isValidGrid()){
			return;
		}
	
		var data = new Object();
		data["PRPTYTYPDSTCD"]=$("select[name=addPrptyTypDstcd]").val(); 
		data["PRPTYNAME"]=$("input[name=addPrptyName]").val(); 
		data["PRPTYDESC"]=$("input[name=addPrptyDesc]").val(); 
	
		var rows = $("#grid")[0].rows;
		var index = Number($(rows[rows.length-1]).attr("id"));
		if (isNaN(index)) index=0;
	    var rowid = index + 1;
		$("#grid").jqGrid('addRow', {
           rowID : rowid,          
           initdata : data,
           position :"last",    //first, last
           useDefValues : false,
           useFormatter : false,
           addRowParams : {extraparam:{}}
		});
		$("#"+$('#grid').jqGrid('getGridParam','selrow')).focus();
		$("img[name=img_"+rowid+"]").click(function(){
			var name = $(this).attr("name");
			var rowId =name.split("_")[1];
			$('#grid').jqGrid('delRowData',rowId);
		});	
		
	});

	$("#btn_pop_prop_search").click(function(){
		var url = url_view;
		var bjobBzwkDstcd = $("input[name=bjobBzwkDstcd]").val();
        url = url + '?cmd=SEARCHPOP';
        url = url + '&page=1';
        url = url + '&rowNum=10';
        url = url + '&returnUrl='+getReturnUrl();
        url = url + '&menuId='+'${param.menuId}';
        url = url + '&key='+bjobBzwkDstcd;
		//검색값
        url = url + '&'+getSearchUrl();        
    
        var args = new Object();
	    args['bjobBzwkDstcd']  = bjobBzwkDstcd;

	    var result = showModal(url,args,800,800,popupAfter);
	});
	
	$("#btn_download_sql").click(function() {
		
		if ( confirm( "입력쿼리를 다운로드하시겠습니까?" ) != true ) return;		
		
		var postData = $('#ajaxForm').serializeArray();
		var sqlFileName = "BZWKDSTCD_INPUT_QUERY.sql";
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "bjobBzwkDstcd",
			value : $("input[name=bjobBzwkDstcd]").val()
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
				
            alert("업무구분코드 입력 SQL문이 다운로드되었습니다.")
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	$("img[id=btn_clone_"+svrType+"]").click(function() {

		if ( confirm( "복사하시겠습니까?" ) != true ) return;
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "bjobBzwkDstcd",
			value : $("input[name=bjobBzwkDstcd]").val()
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
					alert("정상 반영되었습니다.");
				} else if (args.error != "") {
					if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
						alert("이미 존재하여 정상 반영되지 않었습니다.");
					} else {
						alert("오류가 발생하여 정상 반영되지 않았습니다. 오류 : "+args.error);
					}
				}
 				goNav(returnUrl);
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
	});
	
	buttonControl(isDetail);
	titleControl(isDetail);
	
   /* if(devSvr) {
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_prod");
		setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_stg");
	} else if (stgSvr){
		setBtnHide(roleString, " ", "btn_clone_dev");
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_prod");
	} else if (prdSvr){
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, " ", "btn_clone_dev");
	} else {
		setBtnHide(roleString, " ", "btn_clone_stg");
		setBtnHide(roleString, " ", "btn_clone_prod");		
		setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_dev");
   } */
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
			<div class="content_middle" id="title">
				<div class="search_wrap">
<%--					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" status="DETAIL"/>--%>
<%--					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" status="DETAIL"/>--%>
<%--					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" status="DETAIL"/>--%>
					<!-- 삭제 -->
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" ><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button>
					<!-- 수정 -->
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button>
					<!-- 이전 -->
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style=""><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
            <div class="title">일괄타입구분코드</div>                  
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<!-- 공통-->
						<tr>
                     <th style="width:180px;">일괄타입구분코드</th>
							<td><input type="text" name="bjobBzwkDstcd" style="display:inline-block; width:calc(100% - 65px);"/>
								<img id="btn_pop_prop_search" src="<c:url value="/img/btn_pop_search.png" />" level="W" status="NEW" class="btn_img"/>
                        <%-- <img id="btn_download_sql" src="<c:url value="/img/icon_download.png"/>" class="btn_img" level="W" status="DETAIL"/> --%> 
							</td>
						</tr>
						<tr>
                     <th>일괄타입구분명</th><td><input type="text" name="bjobBzwkName"/></td>
						</tr>
						<tr>
							<th>당메시지 사용여부 *</th>
							<td>
								<div class="select-style"><select name="thisMsgUseYn">
									<option value="1">사용</option>
									<option value="0">사용안함</option>
								</select></div>
							</td>
						</tr>
						<tr style="display:none">
						<td><input type="text" name="oldBjobBzwkName"/></td>
						</tr>
					</table>
				</form>
				
				<table class="table_row" cellspacing="0">
					<tr>
						<th style="width:180px;">프라퍼티 타입</th>
						<td>
							<div class="select-style"><select name="addPrptyTypDstcd" >
								<option value="F">파일</option>
								<option value="O">기관</option>
							</select></div>
						</td>
						<th style="width:180px;">프라퍼티명</th>
						<td><input type="text"  name="addPrptyName"/></td>
						<td style="width:60px;" rowspan="2" ><img id="btn_pop_input" src="<c:url value="/img/btn_pop_input.png" />" class="btn_img" /></td>
					</tr>
					<tr>
						<th>프라퍼티 설명</th><td colspan="3"><input type="text"  name="addPrptyDesc" /></td>
					</tr>
				</table>
				<!-- grid -->
				<table id="grid" ></table>
	
	
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

