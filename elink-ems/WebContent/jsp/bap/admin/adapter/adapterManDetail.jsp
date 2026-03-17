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
<jsp:include page="/jsp/common/include/css.jsp" />
<jsp:include page="/jsp/common/include/script.jsp" />

<script language="javascript">
	
	var url = '<c:url value="/bap/admin/adapter/adapterMan.json" />';
	var url_view = '<c:url value="/bap/admin/adapter/adapterMan.view" />';
	
	var isDetail = false;
    var isClone = false;	
	var lastsel2;
	
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';
	
	function isValid() {
		if ($('input[name=prptyGroupDesc]').val() == "") {
			alert("프라퍼티 그룹 설명을 입력하여 주십시요.");
			return false;
		}

		return true;
	}
	function isValidGrid() {
		if ($('input[name=prptyName]').val() == "") {
			alert("프러퍼티 키를 입력하여 주십시요.");
			return false;
		} else if ($('input[name=prpty2Val]').val() == "") {
			alert("프러퍼티 값 입력하여 주십시요.");
			return false;
		}
		//중복체크
		if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
			$("#grid").saveRow(lastsel2,false,"clientArray");
		}
		var data = $("#grid").getRowData();
		for ( var i = 0; i < data.length; i++) {
			if (data[i]['PRPTYNAME'] == $('input[name=prptyName]').val()) {
				alert("증복된 프라퍼티키가 존재합니다. 확인하여주십시요.");
				return false;
			}
		}

		return true;
	}
	function unformatterFunction(cellvalue, options, rowObject) {
		return "";
	}

	function formatterFunction(cellvalue, options, rowObject) {
		var rowId = options["rowId"];
		return "<img id='btn_pop_delete' name='img_"+rowId+"' />";
	}
	
	function gridRendering() {
		$('#grid').jqGrid({
			datatype:"local",
			loadonce: true,
			rowNum: 10000,
			autoencode : true,
			editurl : "clientArray",
			colNames : [ '프라퍼티 키', '프라퍼티 값' ],
			colModel : [ { name : 'PRPTYNAME' , align : 'left'},
			             { name : 'PRPTY2VAL'      , align:'left' , title:false, editable: true}],
			jsonReader : {
				repeatitems : false
			},
			loadComplete : function() {
			},
			gridComplete : function() {
				$("#clonYn").val("0").attr("selected","selected");
			},
	        onSortCol : function(){
	        	return 'stop';	//정렬 방지
	        },
			onSelectRow: function(rowid,status){
	    	if (lastsel2 !=undefined){
	            if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
	        	  $("#grid").saveRow(lastsel2,false,"clientArray");
				}
	    	}
	        $('#grid').restoreRow(lastsel2);
	        $('#grid').editRow(rowid,true);
	        lastsel2=rowid;
	    },        
			
			height : '350',
			autowidth : true,
			//autoheight : true,
			viewrecords : true
		});

		resizeJqGridWidth('grid', 'content_middle', '1000');
	}
	
	function viewChange(e) {
		if (e.value == "1"){
			$("#clone").show();
			$("input[name=cloneAdptrBzwkGroupName]").css({'background-color' : '#e5e5e5'});
			$("input[name=cloneAdptrBzwkGroupDesc]").css({'background-color' : '#e5e5e5'});
			$("input[name=cloneAdptrBzwkGroupName]").focus();
	    } else {
			$("#clone").hide();
		}
	}
	
	function init(key, callback) {
		if (typeof callback === 'function') {
			callback(key);
		}
	}
	
	function detail(key) {

		if (!isDetail){
			var prptNames = [ 'adapter.group.name' ,
			                  'bound.usage'        ,  
			                  'default.session'    ,  
			                  'll.field.index'     ,  
			                  'll.field.length'    ,  
			                  'max.connection'     ,  
			                  'max.session'        ,  
			                  'session.timeout'    ,  
			                  'socket.type'        ,  
			                  'trace.level'        ,  
			                  'timeout'            ,  
			                  'reponse.rule.code'  ,  
			                  'response.olny'      ,  
			                  'use.polling'        ,
							  'use.proxy.protocol.v2' ];
			var prptValus = [ ''        ,
			                  'INBOUND' ,
			                  '1'       ,
			                  '0'       ,
			                  '4'       ,
			                  '1'       ,
			                  '1'       ,
			                  '20'      ,
			                  'SERVER'  ,
			                  '0'       ,
			                  '30'      ,
			                  ' '       ,
			                  'N'       ,
			                  'N'       ,
							  'N'		];
			                  
			for ( var inx=0; inx < prptNames.length; inx++){
				var  newData = new Object();
				newData.id = inx+1;
				newData.PRPTYNAME = prptNames[inx];
				newData.PRPTY2VAL = prptValus[inx];
				$("#grid").addRowData(newData.id,newData);
			}
			return;
		}
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				adptrBzwkGroupName : key
			},
			success : function(json) {
				var data = json;
				var detail = json.detail;
				$("input[name=adptrBzwkGroupName]").attr('readonly', true);
				$("input,select").each(function(){
					var name = $(this).attr('name').toUpperCase();
					$(this).val(detail[name]);
				});
				$("#grid")[0].addJSONData(data);
			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	$(document).ready(function() {
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.adptrBzwkGroupName}";

		if (key != "" && key != "null") {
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

		init(key, detail);

		$("#btn_modify").click(function() {
			
			if (!isValid())return;
			if (isDetail && isClone) {
				if ( confirm( "복제하시겠습니까?" ) != true ) return;
			} else if (isDetail) {
				if ( confirm( "수정하시겠습니까?" ) != true ) return;
			} else {
				if ( confirm( "등록하시겠습니까?" ) != true ) return;
			}
			
			if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
				$("#grid").saveRow(lastsel2,false,"clientArray");
			}
			var data = $("#grid").getRowData();
			var gridData = new Array();
			for ( var i = 0; i < data.length; i++) {
				gridData.push(data[i]);
			}

			//공통부만 form으로 구성
			var postData = $('#ajaxForm').serializeArray();

			postData.push({
				name : "gridData",
				value : JSON.stringify(gridData)
			});

			if (isDetail && isClone){
				postData.push({ name: "cmd" , value:"INSERT"});
			} else if (isDetail) {
				postData.push({ name: "cmd" , value:"UPDATE"});
			} else {
				postData.push({ name: "cmd" , value:"INSERT"});
			}
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(args) {
					if (isClone) {
						alert('복제 되었습니다.');
					} else {
						alert("저장 되었습니다.");
					}
					goNav(returnUrl);//LIST로 이동
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
		$("#btn_delete").click(function() {
			
			if ( confirm( "삭제하시겠습니까?" ) != true ) return;			
			
			var postData = $('#ajaxForm').serializeArray();
			postData.push({
				name : "cmd",
				value : "DELETE"
			});
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(args) {
					alert("삭제 되었습니다.");
					goNav(returnUrl);//LIST로 이동

				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
		$("#btn_previous").click(function() {
			goNav(returnUrl);//LIST로 이동
		});
		$("#btn_pop_input").click(function() {
			if (!isValidGrid()) {
				return;
			}
			var data = new Object();
			data["PRPTYNAME"] = $("input[name=prptyName]").val();
			data["PRPTY2VAL"] = $("input[name=prpty2Val]").val();

			var rows = $("#grid")[0].rows;
			var index = Number($(rows[rows.length - 1]).attr("id"));
			if (isNaN(index))
				index = 0;
			var rowid = index + 1;
			$("#grid").jqGrid('addRow', {
				rowID : rowid,
				initdata : data,
				position : "last", //first, last
				useDefValues : false,
				useFormatter : false,
				addRowParams : {
					extraparam : {}
				}
			});
			$("#" + $('#grid').jqGrid('getGridParam', 'selrow')).focus();
			$("img[name=img_" + rowid + "]").click(function() {
				var name = $(this).attr("name");
				var rowId = name.split("_")[1];
				$('#grid').jqGrid('delRowData', rowId);
			});

		});

		$("#btn_clone").click(function(){
			
			if (!isValid()) return;

			// 복제 어댑터 그룹명 & 설명
			var cloneAdptrBzwkGroupName = $("input[name=cloneAdptrBzwkGroupName]").val();
			var cloneAdptrBzwkGroupDesc = $("input[name=cloneAdptrBzwkGroupDesc]").val();
			
			// 복제 어댑터 그룹명 입력여부 체크.
			if(cloneAdptrBzwkGroupName == "")
			{
				alert("복제할 어댑터 그룹명을 입력하세요.");
				$("input[name=cloneAdptrBzwkGroupName]").focus();
				return;
			}
			var cloneAdptrKey = cloneAdptrBzwkGroupName.split("_")[1]+"_"+cloneAdptrBzwkGroupName.split("_")[2];
			
			var adptrBzwkGroupName = $("input[name=adptrBzwkGroupName]").val();
			var adptrKey = adptrBzwkGroupName.split("_")[1]+"_"+adptrBzwkGroupName.split("_")[2];
			
			// 어댑터 그룹명 치환
			$("input[name=adptrBzwkGroupName]").val(adptrBzwkGroupName.replace(adptrKey,cloneAdptrKey));
			var adptrBzwkName = $("input[name=adptrBzwkName]").val();
			$("input[name=adptrBzwkName]").val(adptrBzwkName.replace(adptrKey,cloneAdptrKey));
			var prptyGroupName = $("input[name=prptyGroupName]").val();
			$("input[name=prptyGroupName]").val(prptyGroupName.replace(adptrKey,cloneAdptrKey));
			
			// 어댑터 그룹설명 치환
			$("input[name=adptrBzwkGroupDesc]").val(cloneAdptrBzwkGroupDesc);
			$("input[name=adptrDesc]").val(cloneAdptrBzwkGroupDesc);
			$("input[name=prptyGroupDesc]").val(cloneAdptrBzwkGroupDesc);
			
			$("input[name=cloneAdptrBzwkGroupName]").val("");
			$("input[name=cloneAdptrBzwkGroupDesc]").val("");

			var data = $("#grid").getRowData();
			for ( var i = 0; i < data.length; i++) {
				if (data[i]["PRPTYNAME"] == "adapter.group.name") {
					data[i]["PRPTY2VAL"] = data[i]["PRPTY2VAL"].replace(adptrKey,cloneAdptrKey); // 프로퍼티 어댑터 그룹명 치환
					$("#grid").setRowData(i+1,data[i]);
				} else if (data[i]["PRPTYNAME"] == "description") {
					data[i]["PRPTY2VAL"] = cloneAdptrBzwkGroupDesc;
					$("#grid").setRowData(i+1,data[i]);
				}
			}
			
			isClone = true;
		});	
		
 		$("#btn_download_sql").click(function() {
 			
         if ( confirm( "입력쿼리를 다운로드하시겠습니까?" ) != true ) return;
			
			var adptrBzwkGroupNameList = [];
			adptrBzwkGroupNameList.push($("input[name=adptrBzwkGroupName]").val());
			
			var postData = $('#ajaxForm').serializeArray();
			var sqlFileName = "BAP_ADPTR_INPUT_QUERY.sql";
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
			});
 			postData.push({
 				name : "adptrBzwkGroupNameList",
 				value : adptrBzwkGroupNameList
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
					
					alert("일괄어댑터 입력 SQL문이 다운로드되었습니다.")
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
 		
		$("img[id=btn_clone_"+svrType+"]").click(function() {
			
			if ( confirm( "복사하시겠습니까?" ) != true ) return;			
 			
			var adptrBzwkGroupNameList = [];
			adptrBzwkGroupNameList.push($("input[name=adptrBzwkGroupName]").val());
			
 			var postData = $('#ajaxForm').serializeArray();
 			postData.push({
 				name : "cmd",
 				value : "LIST_DOWNLOAD_SQL"
 			});
 			postData.push({
 				name : "adptrBzwkGroupNameList",
 				value : adptrBzwkGroupNameList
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
 		
		buttonControl(key);
		titleControl(key);
		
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
			<div class="content_middle" id="content_middle">
				<div class="search_wrap">
<%--					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" status="DETAIL"/>--%>
<%--					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" status="DETAIL"/>--%>
<%--					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" status="DETAIL"/>					--%>
					<!-- 삭제 -->
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" ><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button>
					<!-- 수정 -->
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button>
					<!-- 이전 -->
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style=""><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
				<div class="title">어댑터</div>						
				
				<form id="ajaxForm">
					<!-- <div class="table_row_title">일괄전송 어댑터</div> -->
	
					<table id="detail" class="table_row"  cellspacing="0"  >
						<tr>
							<th style="width:180px;">어댑터 그룹명</th>
							<td colspan="3" ><input type="text" name="adptrBzwkGroupName"/></td>
						</tr>
						<tr>
							<th>어댑터 유형</th>
							<td colspan="3">
								<div class="select-style">
									<select name="adptrCd" style="width:100%" >
									<option value="SOC">SocketAdapter</option>
									</select> 
								</div>
							</td>
						</tr>
						<tr>
							<th>어댑터 그룹설명</th>
							<td colspan="3"><input type="text" name="adptrBzwkGroupDesc"/> </td>
						</tr>
						<tr>
							<th>어댑터 사용 구분</th>
							<td style="width:38%;">
								<div class="select-style">
								<select name="adptrUseYn" style="width:100%" >
									<option value="1">사용</option>
									<option value="0">사용안함</option>
								</select> 
								</div>
							</td>
							<th style="width:180px;">복제 사용여부</th>
							<td>
								<div class="select-style" >
									<select name="clonYn" id="clonYn" readonly="readonly" onchange="viewChange(this)" >
										<option value="1">사용함</option>
										<option value="0">사용안함</option>
									</select>
								</div>
							</td>
						</tr>
						<tr id="clone" hidden="hidden">
							<th>복제 어댑터 그룹명</th>
							<td><input type="text" name="cloneAdptrBzwkGroupName"></td>
							<th>복제 어댑터 그룹설명</th>
							<td><input type="text" name="cloneAdptrBzwkGroupDesc" style="display:inline-block; width:calc(100% - 90px);"> 
								<img id="btn_clone" src="<c:url value="/img/btn_clone1.png" />" level="W" status="DETAIL" class="btn_img"/>
								<img id="btn_download_sql" src="<c:url value="/img/icon_download.png"/>" class="btn_img" level="W" status="DETAIL"/>									
							</td>
						</tr>

					</table>
					
					<table id="adapter" class="table_row"  cellspacing="0"  >					
						<tr>
							<th style="width:180px;">어댑터 이름</th>
							<td><input type="text" name="adptrBzwkName"/> </td>
						</tr>
						<tr>
							<th>리스너 클래스명</th>
							<td>
								<div class="select-style">
								<select name="lstnerClsName" style="width:100%" >
									<option value="com.eactive.eai.adapter.socket.SocketAdapterListener">com.eactive.eai.adapter.socket.SocketAdapterListener</option>
								</select> 
								</div>
							</td>
						</tr>
						<tr>
							<th>어댑터 설명</th>
							<td><input type="text" name="adptrDesc"/> </td>
						</tr>
						<tr>
							<th>프라퍼티그룹명</th>
							<td><input type="text" name="prptyGroupName"/> </td>
						</tr>
						<tr>
							<th>프라퍼티그룹 설명</th>
							<td><input type="text" name="prptyGroupDesc"/> </td>
						</tr>						
					</table>
					</form>
					
					<!-- grid -->
					<table id="grid" ></table>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>