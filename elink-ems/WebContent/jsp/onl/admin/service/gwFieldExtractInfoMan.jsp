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
		var url      = '<c:url value="/onl/admin/service/gwFieldExtractInfoMan.json" />';
		var url_view = '<c:url value="/onl/admin/service/gwFieldExtractInfoMan.view" />';
		var url_excel = '<c:url value="/onl/admin/service/gwFieldExtractInfoMan.excel" />';

		var select_ETRACTDSTCD     = new Array();

		function init(callback){
			/* 	$.ajax({
                    type : "POST",
                    url:url,
                    dataType:"json",
                    data:{cmd: 'LIST_INIT_COMBO'},
                    success:function(json){
                        select_ETRACTDSTCD['value'] = getGridSelectText("CODE","NAME",json.exrClassTypeList);
                        if(typeof callback === 'function') {
                            callback();
                        }
                    },
                    error:function(e){
                        alert(e.responseText);
                    }
                }); */
			callback();

		}
		function detail(){
			var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
			$("#grid").setGridParam({ url:url,postData: postData, page:1 }).trigger("reloadGrid");
		}
		$(document).ready(function() {
			var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로

			$('#grid').jqGrid({
				datatype:"json",
				mtype: 'POST',
				url: url,
				postData : gridPostData,
				colNames:[
					'업무구분코드',
					'<%= localeMessage.getString("fieldExtract.etractDstCd")%>',
					'<%= localeMessage.getString("fieldExtract.etractDstCd")%>',
					'<%= localeMessage.getString("fieldExtract.fldPrcssNo")%>',
					'<%= localeMessage.getString("fieldExtract.msgDstCd")%>',
					'<%= localeMessage.getString("fieldExtract.bzwkFldName")%>'
				],
				colModel:[
					{ name : 'EAISVCNAME'  , align:'left'	,width:70 , sortable:false },
					{ name : 'ETRACTDSTCD' , align:'center' ,width:70 , hidden:true },
					{ name : 'ETRACTDSTCD_TMP', hidden:true },
					{ name : 'FLDPRCSSNO'  , align:'center' ,width:30 },
					{ name : 'MSGDSTCD'    , align:'center' ,width:40 },
					{ name : 'BZWKFLDNAME' , align:'left' }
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
				gridview: true,
				multiselect: true,
				multiboxonly: false,
				rowList : eval('[${rmsDefaultRowList}]'),
				loadComplete:function (d){
					var colModel = $(this).getGridParam("colModel");
					for(var i = 0 ; i< colModel.length; i++){
						$(this).setColProp(colModel[i].name, {sortable : false});
					}

				},
				loadError: function (jqXHR, textStatus, errorThrown) {

					var location ='<%=request.getContextPath()%>/';
					comloadError(jqXHR, textStatus, errorThrown ,location);

				},
				ondblClickRow: function(rowId) {
					var rowData = $(this).getRowData(rowId);
					var key = rowData['EAISVCNAME'];
					var key2 = rowData['ETRACTDSTCD_TMP'];
					var url2 = url_view;
					url2 += '?cmd=DETAIL';
					url2 += '&page='+$(this).getGridParam("page");
					url2 += '&returnUrl='+getReturnUrl();
					url2 += '&menuId='+'${param.menuId}';
					//검색값
					url2 += '&'+getSearchUrl();
					//key값
					url2 += '&eaiSvcName='+key;
					url2 += '&etractDstcd='+key2;
					goNav(url2);
				}
			});

			$("#btn_excel").click(function(event) {
				event.stopPropagation(); // Do not propagate the event.
				// Create an object that will manage to download the file.
				var target = "excelDown" ; // iframe의 name
				//(url,cmd,gridObj,formObject,fileName,merge)
				gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%= localeMessage.getString("fieldExtract.title")%>');
				return false;
			});
			$("#btn_search").click(function(){
				var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
				console.log(postData);
				$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
			});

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
			$("#btn_initialize").click(function(){
				$.ajax({
					type : "POST",
					url:url,
					dataType:"json",
					data:{cmd: 'INITIALIZES'},
					success:function(json){
						alert(json.message);
					},
					error:function(e){
						alert(e.responseText);
					}
				});
			});

			$('#btn_clone').click(onclickBtnClone);

			$("#btn_delete").click(function(){
				var id = "grid";
				var eaiSvcNameArr = new Array();
				var etractDstcdArr = new Array();
				var ids = $("#grid").jqGrid('getDataIDs');
				var chkcnt = 0;

				for(var i=0;i<ids.length;i++){
					if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
						var rowObject = $("#grid").getRowData(ids[i]);
						eaiSvcNameArr.push(rowObject['EAISVCNAME']);
						etractDstcdArr.push(rowObject['ETRACTDSTCD_TMP']);
						chkcnt++;
					}
				}

				if(chkcnt == 0){
					alert("로그조회키를 선택해 주세요");
					return false;
				}

				if(confirm("<%= localeMessage.getString("common.confirmMsg")%>")){
					var postData = [];
					postData.push({ name: "cmd" , value:"DELETE_LIST"});
					postData.push({ name: "eaiSvcName" , value:eaiSvcNameArr});
					postData.push({ name: "etractDstcd" , value:etractDstcdArr});

					$.ajax({
						type : "POST",
						url : url,
						dataType : "json",
						data : postData,
						success : function(json) {
							alert(json.message);
							$("#btn_search").click();
						},
						error : function(e) {
							alert("error"+e.responseText);
						}
					});
				}else{
					return false;
				}


			});

			buttonControl();


			init(detail);
		});

		function onclickBtnClone() {
			var sel = $('#grid').jqGrid('getGridParam', 'selarrrow');
			if (sel.length == 0) {
				alert('먼저 복제할 데이터를 선택해주세요.');
				return;
			}
			var args = new Object();
			var url2 = '<c:url value="/onl/admin/service/comm.view" />'
			url2 += '?cmd=MAN POPUP CALENDAR';
			showModal(url2, args, 540, 150, function(arg){
				var args = null;
				if(arg == null || arg == undefined ) {
					//chrome
					args = this.dialogArguments;
					args.returnValue = this.returnValue;
				} else {
					//ie
					args = arg;
				}
				if( !args || !args.returnValue ) return;
				cloneToProd(args.returnValue, sel);
			});
		}

		function cloneToProd(ret, sel) {
			var params = ret;
			params['cmd'] = 'CLONETOPROD';
			var selectedSvcNames = [];
			$(sel).each(function(index, i) {
				var svcName = $('#grid').getCell(i, 'EAISVCNAME');
				var etractDstCd = $('#grid').getCell(i, 'ETRACTDSTCD');
				selectedSvcNames.push(svcName +':'+ etractDstCd);
			});
			params['listSvcName'] = selectedSvcNames.join('&');
			$.ajax({
				type : "POST",
				url:url,
				dataType:"json",
				data:params,
				success:function(json){
					alert(json.message);
					$("#btn_search").trigger('click');
				},
				error:function(xhr,status,error){
					if (xhr.responseText != null) {
						try {
							alert(JSON.parse(xhr.responseText).errorMsg);
						} catch (e) {
							alert(error);
						}
					}
				}
			});
		}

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
			<button type="button" class="cssbtn" id="btn_excel" level="W"><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
			<button type="button" class="cssbtn" id="btn_initialize" level="W"><i class="material-icons">restart_alt</i> <%= localeMessage.getString("button.reset") %></button>
			<button type="button" class="cssbtn" id="btn_new" level="W"><i class="material-icons">add</i> <%= localeMessage.getString("button.new") %></button>
			<button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
			<%-- <img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone"  level="W" style="height:32px;"/> --%>
			<%-- 					<img src="<c:url value="/img/btn_excel.png"/>" id="btn_excel" level="W"/> --%>
			<%-- 					<img src="<c:url value="/img/btn_initialize.png"/>" alt="" id="btn_initialize" level="W" /> --%>
			<%-- 					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" /> --%>
			<%-- 					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	 --%>
			<%-- <img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL,NEW"/> --%>
		</div>
		<div class="title">추적키 관리</div>
		<form id="ajaxForm"  onsubmit="return false;">
			<table class="search_condition" cellspacing=0;>
				<tbody>
				<tr>
					<th style="width:180px;">업무구분코드</th>
					<td>
						<input type="text" name="searchEaiSvcName" value="${param.searchEaiSvcName}">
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

