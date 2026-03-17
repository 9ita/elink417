<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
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

		var url      = '<c:url value="/bat/admin/adapter/adapterMan.json" />';
		var url_view = '<c:url value="/bat/admin/adapter/adapterMan.view" />';
		var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
		var isDetail = false;
		var lastsel2;

		function unformatterFunction(cellvalue, options, rowObject) {
			return "";
		}

		function formatterFunction(cellvalue, options, rowObject) {
			var rowId = options["rowId"];
			return "<img id='btn_pop_delete' name='img_"+rowId+"' src=<c:url value='/images/bt/pop_delete.gif' /> />";
		}

		function layoutViewChange(e) {
			if (e.value == "1"){
				$("#formDB").show();
			} else {
				$("#formDB").hide();
			}

			resizeJqGridWidth('grid', 'content_middle', '1000');
		}

		function updateDbSeq(oldSeq,newSeq,adptrCd, workgrpCd) {

			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : {
					cmd : 'UPDATEDBSEQ',
					adptrCd : adptrCd,
					intfIdSeq : oldSeq,
					intfIdSeqUpdate : newSeq
				}
			});

		}

		function gridRendering() {
			$('#grid').jqGrid({
				datatype:"local",
				loadonce: true,
				rowNum: 10000,
				editurl : "clientArray",
				colNames : [
					'<%= localeMessage.getString("batAdapterMan.num")%>',
					'<%= localeMessage.getString("batAdapterMan.itemNameKo")%>',
					'<%= localeMessage.getString("batAdapterMan.itemNameEn")%>',
					'<%= localeMessage.getString("batAdapterMan.dataType")%>',
					'<%= localeMessage.getString("batAdapterMan.length")%>',
					'<%= localeMessage.getString("batAdapterMan.del")%>'
				],
				colModel : [ { name : 'ORDERSEQ'   , align : 'center', width : 200},
					{ name : 'COLDESC'    , align : 'left'  , width : 200, editable : true},
					{ name : 'COLDESCENG' , align : 'left'  , width : 200, editable : true},
					{ name : 'COLTYPE'    , align : 'center', width : 200, editable : true, edittype:'select', editoptions:{value:"1:varchar;2:number"}, formatter:"select"},
					{ name : 'COLSIZE'    , align : 'right' , width : 200, editable : true},
					{ name : 'DELETEYN'   , align : 'center', width : 200, unformat : unformatterFunction, formatter : formatterFunction }],
				jsonReader : {
					repeatitems : false
				},
				loadComplete : function() {
				},
				onSelectRow : function(rowid,status){
					if (lastsel2 !=undefined){
						if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
							$("#grid").saveRow(lastsel2,false,"clientArray");
						}
					}
					$('#grid').restoreRow(lastsel2);
					$('#grid').editRow(rowid,true);
					lastsel2=rowid;
					$("img[name=img_" + rowid + "]").click(function() {
						var name = $(this).attr("name");
						var rowId = name.split("_")[1];
						$('#grid').jqGrid('delRowData', rowId);
					});
				},
				onSortCol : function(){
					return 'stop';	//정렬 방지
				},
				height : '200',
				autowidth : true,
				//autoheight : true,
				viewrecords : true

			});

			resizeJqGridWidth('grid', 'content_middle', '1000');
		}

		function init(intfId, key1, key2, callback){
			$.ajax({
				type: "POST",
				url : url,
				dataType: "json",
				data:{cmd: 'LIST_SUBDB_INIT_COMBO'},
				success: function(json){
					new makeOptions("CODE","NAME").setObj($("select[name=dbmsType]")).setData(json.listDbmsType).rendering();		// DB유형 목록

					if(typeof callback === "function"){
						callback(intfId, key1, key2);
					}
				},
				error: function(e){
					alert("error");
				}
			});
		}

		function detail(intfId, key1, key2) {

			$("#btn_clone").hide();

			var arrRoleID = roleString.split(",");
			for(var i = 0; i < arrRoleID.length; i++)
			{
				if(arrRoleID[i] == "admin") {
					$("#btn_clone").show();
					break;
				}
			}

			if (!isDetail)
				return;

			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : {
					cmd : 'DETAILDB',
					intfId : intfId,
					adptrCd : key1,
					intfIdSeq : key2,
				},
				success : function(json) {
					var data = json;
					var detail = json.detail;

					$("input[name=adptrCd]").css({'background-color' : '#e5e5e5'});
					$("input[name=intfIdSeq]").css({'background-color' : '#e5e5e5'});
					$("input[name=intfId]").css({'background-color' : '#e5e5e5'});

					$("input[name=dbmsName]").attr("disabled",true);
//				$("input[name=dbmsName]").css({'background-color' : '#e5e5e5'});
					$("input[name=dbmsIp]").attr("disabled",true);
					$("input[name=dbmsIp]").css({'background-color' : '#e5e5e5'});
					$("input[name=dbmsPort]").attr("disabled",true);
					$("input[name=dbmsPort]").css({'background-color' : '#e5e5e5'});
					$("input[name=ivalue]").attr("disabled",true);
					$("input[name=ivalue]").css({'background-color' : '#e5e5e5'});
					$("input[name=pvalue]").attr("disabled",true);
					$("input[name=pvalue]").css({'background-color' : '#e5e5e5'});
//				$("select[name=delYn]").attr("disabled",true);
//				$("select[name=delYn]").css({'background-color' : '#e5e5e5'});
					/* 				$("select[name=workGrpCd]").attr("disabled",true);
                                    $("select[name=sndRcvKind]").attr("disabled",true);
                                    $("select[name=adptrKind]").attr("disabled",true);
                                    $("select[name=workGrpCd]").css({'background-color' : '#e5e5e5'});
                                    $("select[name=sndRcvKind]").css({'background-color' : '#e5e5e5'});
                                    $("select[name=adptrKind]").css({'background-color' : '#e5e5e5'}); */
					$("input,select").each(function(){
						var name = $(this).attr('name');
						if ( name != null ) {
							$(this).val(detail[name.toUpperCase()]);
							if ($("select[name=dbEventWhere]").val() == null) {
								if ("${param.sndRcvKind}" == "1") {
									$("select[name=dbEventWhere]").val("1").attr("selected","selected");
								} else {
									$("select[name=dbEventWhere]").val("2").attr("selected","selected");
								}
							}
						}
					});
					$("textarea").each(function(){
						var name = $(this).attr('name');
						if ( name != null ) {
							var txt = detail[name.toUpperCase()].replace('\\r\\n', '<br/>');
							$(this).val(txt);
						}
					});
					$("#grid")[0].addJSONData(data);

					if ($("#layoutYn").val() == null) {
						$("#layoutYn").val("0");
					}
					// 레이아웃 사용 시에만 레이아웃 GRID 출력
					if ($("#layoutYn").val() == "1"){
						$("#formDB").show();
					} else {
						$("#formDB").hide();
					}
				},
				error : function(e) {
					alert(e.responseText);
				}
			});

		}
		$(document).ready(function() {
			var key1 = "${param.adptrCd}";
			var key2 = "${param.intfIdSeq}";
			var intfId = "${param.intfId}";
			var returnUrl = '${param.returnUrl}';
			var reqCmd = "${param.reqCmd}";
			var isDetailParam = "${param.isDetailParam}";

			$("input[name*=Cnt]").inputmask('decimal',{groupSeparator:',',digits:0,autoGroup:true,prefix:'',rightAlign:false,autoUnmask:true,removeMaskOnSubmit:true});

			returnUrl = returnUrl + '?cmd='+'DETAIL';
			returnUrl = returnUrl + '&page='+'${param.page}';
			returnUrl = returnUrl + '&menuId='+'${param.menuId}';
			//검색조건
			returnUrl = returnUrl + '&'+ getSearchUrlForReturn();
			returnUrl = returnUrl + '&adptrCd=' + key1;
			returnUrl = returnUrl + '&intfIdSeq=' + key2;
			returnUrl = returnUrl + '&intfId='+'${param.intfId}';
			returnUrl = returnUrl + '&workGrpCd='+'${param.workGrpCd}';
			returnUrl = returnUrl + '&bjobDmndMsgID='+'${param.bjobDmndMsgID}';
			if (reqCmd != "" && reqCmd == 'DETAIL') {
				returnUrl = returnUrl + '&reqCmd='+reqCmd;
				returnUrl = returnUrl + '&bjobMsgScheID='+'${param.bjobMsgScheID}';
				returnUrl = returnUrl + '&returnUrl='+'${param.reqUrl}';
			}

			if (isDetailParam != "" && isDetailParam != "null") {
				isDetail = true;
			}

			gridRendering();

			init(intfId, key1, key2, detail);

			detail(intfId, key1, key2);

			$("#pvalue").on('focus',function () {
				$("#pvalue").attr('type','text');
			});

			$("#pvalue").on('blur',function () {
				$("#pvalue").attr('type','password');
			});

			$("#btn_modify").click(function() {

				if ( confirm( "수정하시겠습니까?" ) != true ) return;

				if (Number($("input[name=selectUnitCnt]").val()) < 1) {
					alert('필수 입력값이 입력되지 않았습니다.');
					return;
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

				if (isDetail) {
					postData.push({
						name : "cmd",
						value : "UPDATEDB"
					});
				} else {
					postData.push({
						name : "cmd",
						value : "INSERTDB"
					});
				}
				$.ajax({
					type : "POST",
					url : url,
					data : postData,
					success : function(json) {
						alert('<%= localeMessage.getString("common.saveMsg")%>');
						goNav(returnUrl);
					},
					error : function(e) {
						alert(e.responseText);
					}
				});
			});
			$("#btn_delete").click(function() {

				if ( confirm( "삭제하시겠습니까?" ) != true ) return;

				var adptrSeqArr = "${param.adptrSeqArr}".split(",");
				var adptrSeqArrUpdate = [];
				for (var i=0; i<adptrSeqArr.length; i++) {
					if (key2 < adptrSeqArr[i]) {
						adptrSeqArrUpdate.push(adptrSeqArr[i]);
					}
				}
				if (adptrSeqArr.length == 1 && $("input[name=intfIdSeq]").val() == '1') {
					alert('<%= localeMessage.getString("batAdapterMan.alert4")%>');
					return;
				}
				var intfId = $("input[name=intfId]").val().trim();
				if (intfId.length > 0) {
					alert("인터페이스["+intfId+"]에 등록된 어댑터는 삭제할 수 없습니다.");
					return;
				}

				var postData = $('#ajaxForm').serializeArray();
				postData.push({
					name : "cmd",
					value : "DELETEDB"
				});
				$.ajax({
					type : "POST",
					url : url,
					data : postData,
					success : function(args) {

						for (var i=0; i<adptrSeqArrUpdate.length; i++) {
							var updateSeq = adptrSeqArrUpdate[i]-1;
							updateDbSeq(""+adptrSeqArrUpdate[i],""+updateSeq,key1);
						}

						alert('<%= localeMessage.getString("common.deleteMsg")%>');
						goNav(returnUrl);
					},
					error : function(e) {
						alert(e.responseText);
					}
				});
			});
			$("#btn_previous").click(function() {
				goNav(returnUrl);
			});
			$("#btn_pop_input").click(function() {
				var rows = $("#grid")[0].rows;
				var index = Number($(rows[rows.length-1]).attr("id"));
				if (isNaN(index)) index=0;
				var rowid = index + 1;
				var data = new Object();
				data['ORDERSEQ'] = rowid;
				$("#grid").jqGrid('addRow', {
					rowID : rowid,
					initdata : data,
					position :"last",    //first, last
					useDefValues : false,
					useFormatter : false,
					addRowParams : {extraparam:{}}
				});
				//$("#grid").saveRow(rowid,false,"clientArray");
				$("img[name=img_" + rowid + "]").click(function() {
					var name = $(this).attr("name");
					var rowId = name.split("_")[1];
					$('#grid').jqGrid('delRowData', rowId);
					var dataRow = $("#grid").getRowData();
					for(var i=0;i<dataRow.length;i++){
						dataRow[i]['ORDERSEQ'] = i+1;
						$("#grid").saveRow(i,false,"clientArray");
					}
				});
			});
			$("#btn_clone").click(function(){

				if ( confirm( "복제하시겠습니까?" ) != true ) return;

				var data = $("#grid").getRowData();
				var gridData = new Array();
				for ( var i = 0; i < data.length; i++) {
					gridData.push(data[i]);
				}

				var postData = $('#ajaxForm').serializeArray();
				postData.push({ name: "cmd" , value:"CLONE"});
				postData.push({ name: "gridData" , value:JSON.stringify(gridData)});

				$.ajax({
					type : "POST",
					url:url,
					data:postData,
					success:function(args){
						alert('<%= localeMessage.getString("common.croneMsg") %>');
						var adptrCd    = $("input[name=adptrCd]").val();
						var intfIdSeq = $("input[name=intfIdSeq]").val();
						var workGrpCd  = '${param.workGrpCd}';
						var url2 = '<c:url value="/bat/admin/adapter/adapterMan.view" />' + "?cmd=SUBDB";
						url2 = url2 + '&page='+'${param.page}';
						url2 = url2 + '&returnUrl='+getReturnUrl();
						url2 = url2 + '&menuId='+'${param.menuId}';
						//key값
						url2 = url2 + '&adptrCd='+adptrCd;
						url2 = url2 + '&intfIdSeq='+(Number(intfIdSeq)+1);
						url2 = url2 + '&workGrpCd='+'${param.workGrpCd}';
						url2 = url2 + '&'+getSearchUrlForReturn();

						goNav(url2);
					},
					error:function(e){
						alert(e.responseText);
					}
				});
			});
			$("#btn_update_pvalue").click(function(){

				if ( confirm( "비밀번호를 일괄 변경하시겠습니까?" ) != true ) return;

				var postData = [];
				postData.push({ name: "cmd" , value:"UPDATE_ALL_DB"});
				postData.push({ name: "adptrCd" , value:$("input[name=adptrCd]").val()});
				postData.push({ name: "pvalue" , value:$("#pvalue").val()});

				$.ajax({
					type : "POST",
					url:url,
					data:postData,
					success:function(args){
						alert($("input[name=adptrCd]").val()+" 어댑터그룹에 전체 반영되었습니다.");
						goNav(returnUrl);
					},
					error:function(e){
						alert(e.responseText);
					}
				});
			});

			$("#btn_db_connect").click(function(){

				var postData = [];
				postData.push({ name: "cmd" , value:"LIST_DB_CONNECT"});
				postData.push({ name: "dbmsname" , value:$("input[name=dbmsName]").val()});
				postData.push({ name: "dbmstype" , value:$("select[name=dbmsType]").val()});
				postData.push({ name: "dbmsip" 	 , value:$("input[name=dbmsIp]").val()});
				postData.push({ name: "dbmsport" , value:$("input[name=dbmsPort]").val()});
				postData.push({ name: "ivalue" 	 , value:$("input[name=ivalue]").val()});
				postData.push({ name: "pvalue" 	 , value:$("input[name=pvalue]").val()});

				$.ajax({
					type : "POST",
					url:url,
					data:postData,
					success : function(args) {
						if (args.message != null) {
							if (args.message == 'SUCCESS') {
								alert("DBMS 연결에 성공하였습니다.");
							} else {
								alert("DBMS 연결에 실패하였습니다.\r\n" + args.message);
							}
						}
					},
					error:function(e){
						alert(e.responseText);
					}
				});
			});

			buttonControl(isDetailParam);
			titleControl(isDetailParam);

			$(window).on('resize.jqGrid', function () {
				jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());
			});

			jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());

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
			<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button><!-- 수정 -->
			<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
			<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
		</div>
		<div class="title"><%=localeMessage.getString("batInterfaceMan.step")%> (DB)</div>
		<form id="ajaxForm">
			<table class="table_row" cellspacing="0">
				<!-- Row 1 -->
				<tr>
					<th><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
					<td><input type="text" name="intfId" value="${param.intfId}" readonly="readonly" /></td>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.seq")%></th>
					<td style="width:38%;"><input type="text" name="intfIdSeq" value="${param.intfIdSeq}" readonly="readonly"></td>
				</tr>
				<!-- Row2 -->
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.stepName")%></th>
					<td><input type="text" name="sqlName" /></td>
					<th><%=localeMessage.getString("batAdapterMan.stepDesc")%></th>
					<td><input type="text" name="sqlNameDesc" /></td>
				</tr>
				<!-- Row3 -->
				<tr>
					<th><%=localeMessage.getString("dashMain.proUni")%> (select)</th>
					<td><input type="text" name="selectUnitCnt" value="1000" /></td>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.adptCd")%></th>
					<td><input type="text" name="adptrCd" value="${param.adptrCd}" readonly="readonly"></td>
				</tr>
				<!-- Row4 -->
				<tr>
					<th><%=localeMessage.getString("dashMain.proUni")%> (commit)</th>
					<td><input type="text" name="txCommitUnitCnt" value="1000" /></td>
					<th><%=localeMessage.getString("batAdapterMan.useYn")%></th>
					<td>
						<div class="select-style">
							<select name="delYn" >
								<option value="1"><%=localeMessage.getString("combo.usey")%></option>
								<option value="0"><%=localeMessage.getString("combo.usen")%></option>
							</select>
						</div>
					</td>
					<!--
                     <th>dbEventWhere</th>
							<td>
								<div class="select-style">
									<select name="dbEventWhere" value="${param.dbEventWhere}">
										<option value="1">SND_DATA</option>
										<option value="2">RCV_DATA</option>
										<option value="3">SND_FLAG</option>
									</select>
								</div>	
							</td>
                      -->
				</tr>
				<!-- Row5 -->
				<!--
                  <tr>
                      <th><%=localeMessage.getString("batAdapterMan.dbType")%></th>
                     <td><div class="select-style"><select name="dbmsType" ></select></div></td> 
						</tr>
                  -->
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.useLayout")%></th>
					<td>
						<div class="select-style">
							<select name="layoutKey" id="layoutYn" readonly="readonly"
									onchange="layoutViewChange(this)">
								<option value="1"><%=localeMessage.getString("combo.usey")%>
								</option>
								<option value="0"><%=localeMessage.getString("combo.usen")%>
								</option>
							</select>
						</div>
					</td>
					<th><%=localeMessage.getString("batAdapterMan.dbType")%>
					</th>
					<td>
						<div class="select-style"><select name="dbmsType"></select></div>
					</td>
				</tr>
				<tr>
					<th>SQL</th>
					<td colspan="3"><textarea name="dbSql" style="width:100%;height:400px"></textarea></td>
				</tr>
			</table>
		</form>

		<form id="formDB" hidden="hidden">
			<div style="margin-bottom:15px; text-align:right;">
				<button style="display: none;" type="button" class="cssbtn" id="btn_pop_input" level="W" status="NEW, DETAIL"><i class="material-icons">add</i><%=localeMessage.getString("button.input")%></button>
			</div>
			<table id="grid"></table>
		</form>

	</div><!-- end content_middle -->
</div><!-- end right_box -->
</body>
</html>