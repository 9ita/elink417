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
	<jsp:include page="/jsp/common/include/css.jsp" />
	<jsp:include page="/jsp/common/include/script.jsp" />

	<style>
		/** Simple Modal **/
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
			display: flex;
			align-content: center;
		}

		/** LoadingModal & SpinnerAnimation **/
		.loadingModal {
			display: none;
			justify-content: center;
			align-items: center;
			position: fixed;
			z-index: 2;
			left: 0;
			top: 0;
			width: 100%;
			height: 100%;
			background-color: rgb(0,0,0);
			background-color: rgba(0,0,0,0.4);
		}
		.spinner {
			display: inline-block;
			width: 80px;
			height: 80px;
		}
		.spinner:after {
			content: "";
			display: block;
			width: 64px;
			height: 64px;
			margin: 8px;
			border-radius: 50%;
			border: 6px solid #fff;
			border-color: #fff transparent #fff transparent;
			animation: spinner 1.2s linear infinite;
		}
		@keyframes spinner {
			0% {
				transform: rotate(0deg);
			}
			100% {
				transform: rotate(360deg);
			}
		}
	</style>

	<script language="javascript">

		var url      = '<c:url value="/bat/admin/adapter/adapterMan.json" />';
		var url_view = '<c:url value="/bat/admin/adapter/adapterMan.view" />';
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
				$("#formFile").show();
			} else {
				$("#formFile").hide();
			}

			jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());
		}

		function updateFileSeq(oldSeq,newSeq,adptrCd) {

			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : {
					cmd : 'UPDATEFILESEQ',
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
				colNames : [ '번호',
					'항목명(한글)',
					'항목명(영문)',
					'데이터타입',
					'길이',
					'삭제'],
				colModel : [ { name : 'ORDERSEQ'   , align : 'center', width : 200},
					{ name : 'COLDESC'    , align : 'left'	 , width : 200, editable : true},
					{ name : 'COLDESCENG' , align : 'left'	 , width : 200, editable : true},
					{ name : 'COLTYPE'    , align : 'center', width : 200, editable : true, edittype:'select', editoptions:{value:"1:varchar;2:number"}, formatter:"select"},
					{ name : 'COLSIZE'    , align : 'rigth' , width : 200, editable : true},
					{ name : 'DELETEYN'   , align : 'center', width : 200, unformat : unformatterFunction, formatter : formatterFunction }],
				jsonReader : {
					repeatitems : false
				},
				loadComplete : function() {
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
				viewrecords : true
			});

			jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());
		}

		function init(intfId, key1, key2, callback){
			$.ajax({
				type: "POST",
				url : url,
				dataType: "json",
				data:{cmd: 'LIST_SUBFILE_INIT_COMBO'},
				success: function(json){
					new makeOptions("CODE","NAME").setObj($("select[name=checkName]")).setNoValueInclude(true).setNoValue("","없음").setData(json.listChkFileExt).rendering();		// 체크파일확장자 목록
					new makeOptions("CODE","NAME").setObj($("select[name=ftpType]")).setData(json.listFtpType).rendering();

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

			if (!isDetail){
				return;
			}

			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : {
					cmd : 'DETAILFILE',
					intfId: intfId,
					adptrCd : key1,
					intfIdSeq : key2,
				},
				success : function(json) {
					var data = json;
					var detail = json.detail;
					$("input[name=adptrCd]").css({'background-color' : '#e5e5e5'});
					$("input[name=intfIdSeq]").css({'background-color' : '#e5e5e5'});
					$("input[name=intfId]").css({'background-color' : '#e5e5e5'});
					$("select[name=delYn]").attr("disabled",true);
					$("select[name=delYn]").css({'background-color' : '#e5e5e5'});
					/* 				$("select[name=workGrpCd]").attr("disabled",true);
                                    $("select[name=sndRcvKind]").attr("disabled",true);
                                    $("select[name=adptrKind]").attr("disabled",true);
                                    $("select[name=workGrpCd]").css({'background-color' : '#e5e5e5'});
                                    $("select[name=sndRcvKind]").css({'background-color' : '#e5e5e5'});
                                    $("select[name=adptrKind]").css({'background-color' : '#e5e5e5'}); */
					$("input,select,textarea").each(function(){
						var name = $(this).attr('name');
						if ( name != null ) {
							$(this).val(detail[name.toUpperCase()]);
						}
					});
					$("#grid")[0].addJSONData(data);

					// 레이아웃 사용 시에만 레이아웃 GRID 출력
					if ($("#layoutYn").val() == "1"){
						$("#formFile").show();
					} else {
						$("#formFile").hide();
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

			$("#rmtSevrFTPUserPwdName").on('focus',function () {
				$("#rmtSevrFTPUserPwdName").attr('type','text');
			});

			$("#rmtSevrFTPUserPwdName").on('blur',function () {
				$("#rmtSevrFTPUserPwdName").attr('type','password');
			});

			$("#btn_modify").click(function() {

				if ( confirm( '<%=localeMessage.getString("common.checkModify")%>' ) != true ) return;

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
						value : "UPDATEFILE"
					});
				} else {
					postData.push({
						name : "cmd",
						value : "INSERTFILE"
					});
				}
				$.ajax({
					type : "POST",
					url : url,
					data : postData,
					success : function(json) {
						alert('<%=localeMessage.getString("common.saveMsg")%>');
						goNav(returnUrl);
					},
					error : function(e) {
						alert(e.responseText);
					}
				});
			});
			$("#btn_delete").click(function() {

				if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;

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
					value : "DELETEFILE"
				});
				$.ajax({
					type : "POST",
					url : url,
					data : postData,
					success : function(args) {

						for (var i=0; i<adptrSeqArrUpdate.length; i++) {
							var updateSeq = adptrSeqArrUpdate[i]-1;
							updateFileSeq(""+adptrSeqArrUpdate[i],""+updateSeq,key1);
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

			$("#btn_remote_file_search").click(function() {
				modal.style.display = "block";
				$("#modalAdapterCode").val($("input[name=adptrCd]").val());
				$("#modalDirectory").val($("input[name=ftpArchiveDir]").val());
			});


			$("#btn_regex_valid").click(function(event) {
				modal2.style.display = "block";
				$("#modalFileNamePattern").val($("input[name=ftpStoreFilePattern]").val());
			});

			$("#btn_modal_regex_valid_check").click(function(event) {
				$.ajax({
					url: url,
					data: {
						cmd: 'DETAIL_REGEX_VALID',
						regex: $("#modalFileNamePattern").val(),
						realFileName: $("#modalRealFileName").val()
					},
					dataType: "json",
					type: "POST",
					success: function (response) {
						alert(response);
					},
					error: function (e) {
						alert(e.responseText);
					}
				});
			});

			/*
            $("#btn_update_pvalue").click(function(){

                if ( confirm( "비밀번호를 일괄 변경하시겠습니까?" ) != true ) return;

                var postData = [];
                postData.push({ name: "cmd" , value:"UPDATE_ALL_FILE"});
                postData.push({ name: "adptrCd" , value:$("input[name=adptrCd]").val()});
                postData.push({ name: "rmtSevrFTPUserPwdName" , value:$("#rmtSevrFTPUserPwdName").val()});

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
            */
			/*
             $("#btn_ftp_connect").click(function(){

                var postData = [];
                postData.push({ name: "cmd" , value:"LIST_FTP_CONNECT"});
                postData.push({ name: "ftptype" , value:$("select[name=ftpType]").val()});
                postData.push({ name: "ftpip"   , value:$("input[name=ftpHostname]").val()});
                postData.push({ name: "ftpport" , value:$("input[name=rmtSevrFTPPortNoName]").val()});
                postData.push({ name: "ivalue" 	, value:$("input[name=rmtSevrFTPUID]").val()});
                postData.push({ name: "pvalue" 	, value:$("input[name=rmtSevrFTPUserPwdName]").val()});
                postData.push({ name: "ftpdir" 	, value:$("input[name=ftpArchiveDir]").val()});

                $.ajax({
                    type : "POST",
                    url:url,
                    data:postData,
                    success : function(args) {
                        if (args.message != null) {
                            if (args.message == 'SUCCESS') {
                                alert("FTP 연결에 성공하였습니다.");
                            } else {
                                alert("FTP 연결에 실패하였습니다.\r\n" + args.message);
                            }
                        }
                    },
                    error:function(e){
                        alert(e.responseText);
                    }
                });
            });
            */

			var modal = document.getElementById("modal");
			var modal2 = document.getElementById("modal2");
			window.onclick = function (event) {
				if (event.target == modal) {
					modal.style.display = "none";
				}
				if (event.target == modal2) {
					modal2.style.display = "none";
				}
			}

			var loadingModal = document.getElementById("loadingModal");

			buttonControl(isDetailParam);
			titleControl(isDetailParam);

			$(window).on('resize.jqGrid', function () {
				jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());
			});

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
		<div class="title"><%=localeMessage.getString("batInterfaceMan.step")%> (FILE)</div>
		<form id="ajaxForm">
			<table class="table_row" cellspacing="0">
				<tr>
					<th style="width:180px;"><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
					<td><input type="text" name="intfId" value="${param.intfId}" readonly="readonly" /></td>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.seq")%></th>
					<td><input type="text" name="intfIdSeq" value="${param.intfIdSeq}" readonly="readonly"></td>
				</tr>
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.stepName")%></th>
					<td><input type="text" name="ftpName" /></td>
					<th><%=localeMessage.getString("batAdapterMan.stepDesc")%></th>
					<td><input type="text" name="ftpNameDesc" /></td>
				</tr>
				<tr>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.adptCd")%></th>
					<td style="width:38%;"><input type="text" name="adptrCd" value="${param.adptrCd}" readonly="readonly"></td>
					<th style="width:180px;">File Encoding</th>
					<td style="width:38%;"><input type="text" name="fileEnc"></td>
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.dir")%></th>
					<td colspan="3"><input type="text" name="ftpArchiveDir" /></td>
				</tr>
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.backDir")%></th>
					<td colspan="3"><input type="text" name="ftpBackupDir" /></td>
				</tr>
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.chkDir")%></th>
					<td colspan="3"><input type="text" name="ftpCheckDir" /></td>
				</tr>
				<tr>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.filePattern")%></th>
					<td><input type="text" name="ftpStoreFilePattern" /></td>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.afterOption")%></th>
					<td>
						<div class="select-style">
							<select name="nextOption" >
								<option value="">N/A</option>
								<option value="1"><%=localeMessage.getString("batAdapterMan.makeChkFile")%></option>
								<option value="2"><%=localeMessage.getString("batAdapterMan.doNotMake")%></option>
							</select>
						</div>
					</td>
				</tr>
				<tr>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.recFileSep")%></th>
					<td><input type="text" name="sectionVal" /></td>
					<th style="width:180px;"><%=localeMessage.getString("batAdapterMan.chkFileExt")%></th>
					<td>
						<div class="select-style">
							<select name="checkName" ></select>
						</div>
					</td>
				</tr>
				<tr>
					<th><%=localeMessage.getString("batAdapterMan.useLayout")%></th>
					<td>
						<div class="select-style">
							<select name="layoutKey" id="layoutYn" readonly="readonly" onchange="layoutViewChange(this)" >
								<option value="0"><%=localeMessage.getString("combo.usen")%></option>
								<option value="1"><%=localeMessage.getString("combo.usey")%></option>
							</select>
						</div>
					</td>
					<th><%=localeMessage.getString("batAdapterMan.chkFileIns")%></th>
					<td>
						<div class="select-style">
							<select name="chkYn" >
								<option value="Y"><%=localeMessage.getString("combo.usey")%></option>
								<option value="N"><%=localeMessage.getString("combo.usen")%></option>
							</select>
						</div>
					</td>
				</tr>
				<!-- <tr><th style="width:180px;">전문레이아웃코드</th><td><input type="text" name="layoutKey" /></td></tr> -->
			</table>
		</form>

		<form id="formFile" hidden="hidden">
			<div style="text-align: right; margin-bottom: 15px;">
				<button style="display: none;" type="button" class="cssbtn" id="btn_pop_input" level="W" status="NEW, DETAIL"><i class="material-icons">add</i><%=localeMessage.getString("button.input")%></button>
			</div>
			<table id="grid"></table>
		</form>

	</div><!-- end content_middle -->
</div><!-- end right_box -->

<div id="modal2" class="modal">
	<div class="modal-content" style="display: block;">
		<div align="right" style="margin-bottom: 10px;">
			<table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
				<tbody>
				<tr>
					<th>파일명 패턴</th>
					<td>
						<input id="modalFileNamePattern" name="modalFileNamePattern" type="text" readonly="readonly"/>
					</td>
					<th>실제 파일명</th>
					<td>
						<input id="modalRealFileName" name="modalRealFileName" type="text"/>
					</td>
					<th>검색</th>
					<td align="center" style="width: 10%;">
						<button style="display: none;" type="button" class="cssbtn" id="btn_modal_regex_valid_check"
								level="W" status="DETAIL"><i
								class="material-icons">search</i><%=localeMessage.getString("button.search")%>
						</button>
					</td>
				</tr>
				</tbody>
			</table>
		</div>
	</div>
</div>
<div id="loadingModal" class="loadingModal">
	<div class="spinner"></div>
</div>

</body>
</html>