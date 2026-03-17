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
	request.setCharacterEncoding("UTF-8");
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<style>
.modal {
	display: none;
	position: fixed;
	z-index: 1;
	padding-top: 100px;
	left: 0;
	top: 0;
	width: 100%;
	height: 100%;
	overflow: auto;
	background-color: rgb(0,0,0);
	background-color: rgba(0,0,0,0.4);
}

.modal-content {
	background-color: #fefefe;
	margin: auto;
	padding: 20px;
	border: 1px solid #888;
	width: 80%;
}
</style>
<script language="javascript" >

	var url      = '<c:url value="/bat/admin/adapter/adapterMan.json" />';
	var url_view = '<c:url value="/bat/admin/adapter/adapterMan.view" />';
	var url_excel = '<c:url value="/bat/admin/adapter/adapterMan.excel" />';

	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';
	
	function init( callback ) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
 				new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true)
 				.setNoValue('','<%= localeMessage.getString("combo.all")%>').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
/* 				$("select[name=searchEaiBzwkDstcd]").searchable(); */
				setSearchable('searchEaiBzwkDstcd');
				if (typeof callback === 'function') {
					callback();
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
		
	}

	function detail() {

		// 사용하는 어댑터만 목록에 출력
		$("select[name=searchDelYn]").val("").attr("selected","selected");
		
		// setting return parameters
		$.each(getSearchUrlForReturnArray(), function(key,params) {
			$("#ajaxForm input, #ajaxForm select").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				var key = params.split('=')[0];
				var value = params.split('=')[1];

				if ( name == key ) {
					if (tag == 'select') {
						$(tag+"[name="+name+"]").val(value).attr("selected","selected");
					} else if (tag == 'input' ) {
						$(tag+"[name="+name+"]").val(value);
					}
				}
			});
		});
		
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
      $("#grid").setGridParam({ url:url, postData: postData, datatype:"json" }).trigger("reloadGrid");
	}
	
function generageGridConnTable() {
	
	$('#gridConn').jqGrid({
      datatype:"local",
		mtype: 'POST',
		/*
		url: url,
		postData : {
			cmd: 'LIST_BAT_CONN_ALL'
		},
		*/
		colNames:[
			'HOST_NAME',
			'ADAPTER_CODE',
			'DESTINATION',
			'TYPE',
			'VALID',
			'MESSAGE'
		],
		colModel:[
			{ name : 'hostName', 	align:'center',	width:100 },
			{ name : 'adapterCode', align:'center',	width:100 },
			{ name : 'destination', align:'center',	width:150 },
			{ name : 'type', 		align:'center',	width:50 },
			{ name : 'valid', 		align:'center',	width:50 },
			{ name : 'message', 	align:'center',	width:400 }
		],
        jsonReader: {
             repeatitems:false
        },	          
        rowNum : 10000,
	    autoheight: true,
	    height : '550',
		autoWidth : true,
		viewrecords: true,
		gridview : true,
 		multiselect: false,
		multiboxonly: false,			
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			
        },
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	},
    	loadComplete:function (d) {
    		
		}
	});
	
}
	
$(document).ready(function() {	
	
	if(devSvr) {
		svrType = "stg";
	} else if (stgSvr){
		svrType = "prod";
	} else if (!prdSvr){
		svrType = "dev";
	}
	
	$('#grid').jqGrid({
      datatype:"local",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
      colNames:[
            '<%=localeMessage.getString("dashMain.ser")%>',
            '환경',
            '<%=localeMessage.getString("batAdapterMan.adptCd")%>',
               '<%=localeMessage.getString("batAdapterMan.systemCd")%>',
               '<%=localeMessage.getString("batAdapterMan.adapterType")%>',    
               '<%=localeMessage.getString("batAdapterMan.host")%>',
//	            '타겟 IP',
               '<%= localeMessage.getString("batAdapterMan.svrPort")%>',
	            '<%=localeMessage.getString("batAdapterMan.userId")%>',	
               'FTP TYPE',
	            'DB JNDI',
	            '<%=localeMessage.getString("batAdapterMan.dbName")%>',
               'DB PORT',
	            '<%=localeMessage.getString("batAdapterMan.dbType")%>',       
	            '<%=localeMessage.getString("batAdapterMan.useYn")%>',
// 	            '계정 PW',
// 	            '파일경로',	            
	            '<%=localeMessage.getString("spcfAdtr.lastamndyms")%>',
	            '<%=localeMessage.getString("spcfAdtr.lastamnuserid")%>',
	            '<%=localeMessage.getString("procWork.modifyDay")%>',
	            '<%=localeMessage.getString("user.updateBy")%>'
                  ],
		colModel:[
				{ name : 'ENVRDVSNCD'  , align:'center' ,width:50, formatter : 
							function(cellvalue) {
								if (cellvalue == 'D') {
									return 'Dev';
								} else if (cellvalue == 'T') {
									return 'Test';
								} else if (cellvalue == 'O') {
									return 'Prod';
								} else {
									return cellvalue;
								}
							}  	
				},
            { name : 'ENVRDVSNNM'  , align:'center' ,width:75, hidden:true },
            { name : 'ADPTRCD'  , align:'center' ,width:100    },
            { name : 'SYSDVSNCD'  , align:'center' ,width:70    },
            { name : 'USAGNM'  , align:'center' ,width:60    },            
            { name : 'CNTNDNS'  , align:'center' ,width:260    },      
//            { name : 'CNTNIP'  , align:'center' ,width:120    },
            { name : 'APPORT'  , align:'center' ,width:70    },
            { name : 'CNTNID'  , align:'center' ,width:80    },
            { name : 'FTPTYPE'  , align:'center' ,width:75    },      
            { name : 'DBJNDI'  , align:'center' ,width:160    },
            { name : 'DBSID'  , align:'center' ,width:80    },
            { name : 'DBPORT'  , align:'center' ,width:70    },
            { name : 'DBTYPE'  , align:'center' ,width:70    },      
					
				{ name : 'USEYN'  , align:'center' ,width:60 ,
					 formatter: function (cellvalue) {
		                 if ( cellvalue == '1' ) {
		                 	return '<%=localeMessage.getString("combo.usey")%>';
                        } else {
                         	return '<span style="color:red"><%=localeMessage.getString("combo.usen")%></span>';
                        }
                     }
				},				
// 				{ name : 'CNTNPW'   , align:'center' , width:80 },
// 				{ name : 'FIXPATH'  , align:'center' , width:100},				
				{ name : 'REGDATE'  , align:'center' , width:80 },
				{ name : 'REGUSERID', align:'center' , width:60 },
				{ name : 'MODDATE'  , align:'center' , width:80 },
				{ name : 'MODUSERID', align:'center' , width:60 }
				],
        jsonReader: {
             repeatitems:false
        },	          
		pager : $('#pager'),
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
 		multiselect: true,
		multiboxonly: false,
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var adptrCd = rowData['ADPTRCD'];
            var url = '<c:url value="/bat/admin/adapter/adapterMan.view" />';
            url = url + '?cmd=DETAIL';
            url = url + '&page='+$(this).getGridParam("page");
            url = url + '&returnUrl='+getReturnUrl();
            url = url + '&menuId='+'${param.menuId}';
			//검색값
            url = url + '&'+getSearchUrl();
            //key값
            url = url + '&adptrCd='+adptrCd;
            goNav(url);
        },
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
        		var location ='<%=request.getContextPath()%>/';
	        	comloadError(jqXHR, textStatus, errorThrown ,location);
	    	}
    	}
	});
	
	resizeJqGridWidth('grid','title','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	
	$("#btn_new").click(function(){
		var url = '<c:url value="/bat/admin/adapter/adapterMan.view"/>';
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
		
		var id = "grid";
		var data = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("삭제 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;			
		
		var adptrCdList = [];
		for (var i = 0; i <data.length; i++) {
			adptrCdList.push(data[i]["ADPTRCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DELETE"
		});
		postData.push({
			name : "adptrCdList",
			value : adptrCdList
		});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert(data.length+"건의 어댑터가 삭제 되었습니다.");
				$("#btn_search").click();
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	
	$("#btn_download").click(function(event) {
		
		if ( confirm( "엑셀파일을 다운로드하시겠습니까?" ) != true ) return;
		
 		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST', page : '1', rows : '100000' },
			success:function(json) {
		 		event.stopPropagation(); // Do not propagate the event.
		 		gridJsonToExcelSubmit(url_excel,"LIST_GRID_TO_EXCEL",json.rows,$("#grid"),$("#ajaxForm"),"어댑터 목록",null);
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	
	generageGridConnTable();
	
	$("#btn_conn_check").click(function(event) {
		if ( confirm( "모든 어댑터에 대한 연결검증을 수행합니다.\n해당 작업은 수 분가량 소요될 수 있습니다." ) != true ) return;
		
		modal.style.display = "block";
		
		$("#gridConn").setGridParam({ url:url, postData: {cmd: 'LIST_BAT_CONN_ALL'} }).trigger("reloadGrid");
		$('#gridConn').setGridWidth(1400, true);
	});
	
	$("#btn_download_connectionReport").click(function() {

		/*
		var gridDataArray = [];
		var ids = $("#gridConn").jqGrid('getDataIDs');
		for(var i=0;i<ids.length;i++){
			gridDataArray.push($("#gridConn").getRowData(ids[i]));
		}
		*/

		var $form = $(document.createElement('form')).attr({ action: url, method: 'post'});
		var $input_cmd = $(document.createElement('input')).attr({ type: 'hidden', name: 'cmd', 	 value: 'LIST_BAT_CONN_EXCEL'});
		//var $input_grd = $(document.createElement('input')).attr({ type: 'hidden', name: 'gridData', value: JSON.stringify(gridDataArray)});
		$form.append($input_cmd);
		//$form.append($input_grd);
		$form.appendTo("body").submit().remove();
		
	});
	
	$("img[id=btn_clone_"+svrType+"]").click(function() {

		var id = "grid";
		var data = new Array();
		var ids = $("#grid").jqGrid('getDataIDs');
		var chkcnt = 0;
		
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("복사 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( "복사하시겠습니까?" ) != true ) return;
		
		var adptrCdList = [];
		for (var i = 0; i <data.length; i++) {
			adptrCdList.push(data[i]["ADPTRCD"].trim());
		}
		
		var postData = $('#ajaxForm').serializeArray();
		postData.push({
			name : "cmd",
			value : "LIST_DOWNLOAD_SQL"
		});
		postData.push({
			name : "adptrCdList",
			value : adptrCdList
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
					alert("어댑터 "+data.length+"건이 복사되었습니다.");
				} else if (args.error != "") {
					if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
						alert("일부 어댑터가 이미 존재하여 복사되지 않었습니다.");
					} else {
						alert("오류가 발생하여 일부 어댑터가 복사되지 않았습니다. 오류 : "+args.error);
					}
				}
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
	});
	
	var modal = document.getElementById("modal");
	window.onclick = function(event) {
		if(event.target == modal) {
			modal.style.display = "none";
		}
	}
	
	buttonControl();
   init(detail);
	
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
			<div class="content_middle" id="title">
				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_new" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
					<button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
				</div>
				<div class="title"><%= localeMessage.getString("batAdapterMan.title")%><span class="tooltip"><%= localeMessage.getString("batAdapterMan.tooltip")%></span></div>
				<form id="ajaxForm">
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:100px;"><%= localeMessage.getString("batAdapterMan.adptCd")%></th>
							<td style="width:150px;">
								<input type="text" name="searchAdptrCd" value="${param.searchAdptrCd}">
							</td>
							<th style="width:100px;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
							<td style="width:150px;">
								<div class="select-style">
									<select name="searchAdptrKind" value="${param.searchAdptrKind}">
										<option value=""><%= localeMessage.getString("combo.all")%></option>
										<option value="DB">DB</option>
                              <option value="AP">AP</option>                           
									</select>
								</div><!-- end.select-style -->	
							</td>
							<th style="width:100px;"><%= localeMessage.getString("batInterfaceMan.popSndRecvDiv")%></th>
							<td style="width:150px;">
								<div class="select-style">
									<select name="searchSndRcvKind" value="${param.searchSndRcvKind}">
										<option value=""><%= localeMessage.getString("combo.all")%></option>
										<option value="IN"><%= localeMessage.getString("batAdapterMan.send")%></option>
										<option value="OT"><%= localeMessage.getString("batAdapterMan.recv")%></option>
									</select>
								</div><!-- end.select-style -->		
							</td>
		                  	</tr>
							<tr>
							<th style="width:100px;"><%=localeMessage.getString("batAdapterMan.dns")%></th>
							<td style="width:150px;">
								<input type="text" name="searchSvrIp" value="${param.searchSvrIp}">
							</td>
							<th style="width:100px;"><%= localeMessage.getString("batAdapterMan.svrPort")%></th>
							<td style="width:150px;">
								<input type="text" name="searchSvrPort" value="${param.searchSvrPort}">
							</td>
							<th style="width:100px;"><%=localeMessage.getString("batAdapterMan.useYn")%></th>
							<td style="width:150px;">
								<div class="select-style">
									<select name="searchDelYn" value="${param.searchDelYn}">
										<option value=""><%= localeMessage.getString("combo.all")%></option>
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
										<option value="0"><%=localeMessage.getString("combo.usen")%></option>
									</select>
								</div><!-- end.select-style -->		
							</td>							
						</tr>
					</tbody>
				</table>
				</form>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->
		<div id="modal" class="modal">
			<div class="modal-content" id="modal-content">
				<div align="right" style="margin-bottom: 10px;">
					<img src="<c:url value="/img/btn_download.png"/>" id="btn_download_connectionReport" level="W" style="cursor: pointer;" />
				</div>
				<div>
					<table id="gridConn"></table>
				</div>
			</div>
		</div>				
	</body>
</html>