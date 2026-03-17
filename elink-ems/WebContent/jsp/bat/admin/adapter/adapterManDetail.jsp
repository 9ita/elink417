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
<script language="javascript" src="<c:url value="/js/jexcel.js"/>"></script>
<link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/jexcel.css"/>"></link>

<style>
	/** Simple Modal **/
	.modal {
		display: none;
		position: fixed;
		z-index: 9;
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
		z-index: 10;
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
	var url_excel = '<c:url value="/bat/admin/adapter/adapterMan.excel" />';
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';

	var isDetail = false;

	var gridArray = [];
	var columns;
	var columnNames;
	var dataType;
	var toolbarHtml;

	var isPasswordChanged = false;

	function passwordChangeEvent(){
		const adapterType = $("select[name=USAGNM]").val();
		const ftpType = $("select[name=FTPTYPE]").val();
		const passwordType = $("input[name=CNTNPW]");

		if (adapterType == "DB" || (adapterType == "AP" && (ftpType == "SFTP" || ftpType == "SFTP_BANDWIDTH"))
		) {
			passwordType.attr("type", "password");
		} else {
			passwordType.attr("type", "text");
		}
	}

	function envChangeEvent() {
		$("select[name=USAGNM]").change(function() {
			var envVal = $(this).val();
			if(envVal == "AP") {
				$("select[name=DBTYPE]").val("");
				$("select[name=DBTYPE]").attr("disabled", "disabled");
				$("input[name=DBPORT]").attr("readonly",true);
				$("input[name=DBSID]").attr("readonly",true);
				$("input[name=DBJNDI]").attr("readonly",true);
				//$("input[name=FTPTYPE]").val("SFTP_KEY");
				$("select[name=FTPTYPE]").attr("disabled",false);
				$("input[name=APPORT]").attr("readonly",false);

			} else {
				$("select[name=DBTYPE]").attr("disabled",false);
				$("input[name=DBPORT]").attr("readonly",false);
				$("input[name=DBSID]").attr("readonly",false);
				$("input[name=DBJNDI]").attr("readonly",false);
				$("select[name=FTPTYPE]").val("");
				$("select[name=FTPTYPE]").attr("disabled", "disabled");
				$("input[name=APPORT]").attr("readonly",true);

			} 
			
				
		});
	}

	function bandwidthEditableCheck() {
		let adapterType = $("#USAGNM").val();
		let inOutType = $("#ADAPTERTSNDRCVTYPE").val();

		if (adapterType == "AP" && inOutType == "OT") {
			$("#BANDWIDTH").removeAttr("disabled");
		} else {
			$("#BANDWIDTH").attr("disabled", "disabled");
		}
	}

	function gridRendering() {
		$('#gridDB').jqGrid({
			datatype : "json",
			mtype : 'POST',
			colNames : [ 
						'<%= localeMessage.getString("batInterfaceMan.ifId")%>',
						'<%= localeMessage.getString("batAdapterMan.seq")%>',
						'<%= localeMessage.getString("batAdapterMan.adptCd")%>',
						'<%= localeMessage.getString("batAdapterMan.adptName")%>',
						'<%= localeMessage.getString("batAdapterMan.adptDesc")%>',
						'<%= localeMessage.getString("batAdapterMan.svrIp")%>',
						'<%= localeMessage.getString("batAdapterMan.svrPort")%>',
						'<%= localeMessage.getString("batAdapterMan.userId")%>',
						'<%= localeMessage.getString("batAdapterMan.procUnit")%>',
						'<%= localeMessage.getString("batAdapterMan.useYn")%>'
						],
			colModel : [ { name : 'INTFID'  	  , align : 'center'},
						 { name : 'INTFIDSEQ'     , align : 'center', width : 60},
					 	 { name : 'ADPTRCD'       , align : 'center', width : 120},
			             { name : 'SQLNAME'       , align : 'left'  , width : 300},
			             { name : 'SQLNAMEDESC'   , align : 'left'  , width : 300},
			             { name : 'SVRIP' 		  , align : 'center', width : 100},
			             { name : 'SVRPORT' 	  , align : 'center', width : 100},
			             { name : 'IVALUE' 		  , align : 'center', width : 100},
			             { name : 'SELECTUNITCNT' , align : 'center', width : 100},
						 { name : 'DELYN'         , align : 'center', width : 100,
						   formatter: function (cellvalue) {
			                 if ( cellvalue == '1' ) {
			                 	return '<%=localeMessage.getString("combo.usey")%>';
                                } else {
                                 	return '<span style="color:red"><%=localeMessage.getString("combo.usen")%></span>';
                                }
                             }
						 }],
			jsonReader : {
				root : "listDB",
				repeatitems : false
			},
			loadComplete : function() {
			},
			ondblClickRow: function(rowId) {
				/**
				var data = $(this).getRowData();
         		var adptrSeqArr = [];
         		for (var i=0; i<data.length; i++) {
         			adptrSeqArr.push(data[i]['ADPTRCDSEQ']);
        		}
				var rowData = $(this).getRowData(rowId); 
            	var adptrCd    = rowData['ADPTRCD'];
				var adptrCdSeq = rowData['ADPTRCDSEQ'];
				var workGrpCd = $("select[name=workGrpCd]").val();
				var intfId = rowData['INTFID'];
				var url2 = url_view + "?cmd=SUBDB";
				url2 = url2 + '&page='+'${param.page}';
            	url2 = url2 + '&returnUrl='+getReturnUrl();
            	url2 = url2 + '&menuId='+'${param.menuId}';
				//key값
            	url2 = url2 + '&adptrCd='+adptrCd;
            	url2 = url2 + '&adptrCdSeq='+adptrCdSeq;
            	url2 = url2 + '&workGrpCd='+workGrpCd;
            	url2 = url2 + '&intfId='+intfId;
            	url2 = url2 + '&parentReturnUrl='+getReturnUrl();
            	url2 = url2 + '&sndRcvKind='+$("select[name=sndRcvKind]").val();
            	url2 = url2 + '&adptrSeqArr='+adptrSeqArr;
         		url2 = url2 + '&' + getSearchUrlForReturn();
         		
				goNav(url2);
				**/
			},
			
			height : '300',
			autowidth : true,
			viewrecords : true
		});

		$('#gridFile').jqGrid({
			datatype : "json",
			mtype : 'POST',
			colNames : [ '<%= localeMessage.getString("batInterfaceMan.ifId")%>',
						 '<%= localeMessage.getString("batAdapterMan.seq")%>',
			             '<%= localeMessage.getString("batAdapterMan.adptCd")%>',
						 '<%= localeMessage.getString("batAdapterMan.fileAdptName")%>',
						 '<%= localeMessage.getString("batAdapterMan.fileAdptDesc")%>',
						 '<%= localeMessage.getString("batAdapterMan.svrIp")%>',
						 '<%= localeMessage.getString("batAdapterMan.svrPort")%>',
						 '<%= localeMessage.getString("batAdapterMan.userId")%>',
						 '<%= localeMessage.getString("batInterfaceMan.useYn")%>'						 
			             ],
			colModel : [ { name : 'INTFID'  	  , align : 'center'},
						 { name : 'INTFIDSEQ'     , align : 'center', width : 50},  						 
						 { name : 'ADPTRCD'       , align : 'center', width : 100},
			             { name : 'FTPNAME'       , align : 'left'  , width : 200},
			             { name : 'FTPNAMEDESC'   , align : 'left'},
			             { name : 'FTPHOSTNAME'   , align : 'center', width : 100},
			             { name : 'RMTSEVRFTPPORTNONAME' , align : 'center', width : 80},
			             { name : 'RMTSEVRFTPUID' , align : 'center', width : 100},
						 { name : 'DELYN'         , align : 'center', width : 100,
						   formatter: function (cellvalue) {
			                 if ( cellvalue == '1' ) {
			                 	return '<%=localeMessage.getString("combo.usey")%>';
                                } else {
                                 	return '<span style="color:red"><%=localeMessage.getString("combo.usen")%></span>';
                                }
                             }
						 }],
			jsonReader : {
				root : "listFile",
				repeatitems : false
			},
			loadComplete : function() {
			},
			ondblClickRow: function(rowId) {
				/**
				var data = $(this).getRowData();
         		var adptrSeqArr = [];
         		for (var i=0; i<data.length; i++) {
         			adptrSeqArr.push(data[i]['ADPTRCDSEQ']);
        		}				
				var rowData = $(this).getRowData(rowId); 
            	var adptrCd    = rowData['ADPTRCD'];
				var adptrCdSeq = rowData['ADPTRCDSEQ'];
				var workGrpCd = $("select[name=workGrpCd]").val();			
				var intfId = rowData['INTFID'];
				var url2 = url_view + "?cmd=SUBFILE";
				url2 = url2 + '&page='+'${param.page}';
            	url2 = url2 + '&returnUrl='+getReturnUrl();
            	url2 = url2 + '&menuId='+'${param.menuId}';
				//key값
            	url2 = url2 + '&adptrCd='+adptrCd;
            	url2 = url2 + '&adptrCdSeq='+adptrCdSeq;
            	url2 = url2 + '&adptrSeqArr='+adptrSeqArr;
            	url2 = url2 + '&workGrpCd='+workGrpCd;
            	url2 = url2 + '&intfId='+intfId;
         		url2 = url2 + '&' + getSearchUrlForReturn();
            	
				goNav(url2);
				**/
			},
			height : '300',
			autowidth : true,
			viewrecords : true
		});

      jQuery("#gridDB").jqGrid( 'setGridWidth', $("#content_middle").width());
         jQuery("#gridFile").jqGrid( 'setGridWidth', $("#content_middle").width());
	}
	
	function init(key, callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("PRPTYID", "PRPTYDETAIL").setObj($("select[name=SYSDVSNCD]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=FTPTYPE]")).setData(json.listFtpType).setFormat(codeOptionFormat).rendering();
				new makeOptions("CODE","NAME").setObj($("select[name=DBTYPE]")).setData(json.listDBType).setFormat(codeOptionFormat).rendering();
				setSearchable('SYSDVSNCD');
				if (typeof callback === 'function') {
					callback(key);
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	}

	function detail(key) {

		if (!isDetail) {
			envChangeEvent();
			$("select[name=USAGNM]").change();
				return;
		}
		
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				envRdvs : key
			},
			success : function(json) {
				
				var data = json;
				var detail = json.detail;
				$("select[name=ENVRDVSNCD]").val(detail["ENVRDVSNCD"]);
				$("select[name=SYSDVSNCD]").val(detail["SYSDVSNCD"]);
				$("input[name=ADPTRCD]").val(detail["ADPTRCD"]);
				$("input[name=ENVRDVSNNM]").val(detail["ENVRDVSNNM"]);
				$("input[name=CNTNDNS]").val(detail["CNTNDNS"]);
				$("input[name=BANDWIDTH]").val(detail["BANDWIDTH"]);
				var usagnm = detail["USAGNM"];
				$("select[name=USAGNM]").val(usagnm);
				if(usagnm == "AP") {
					$("select[name=FTPTYPE]").val(detail["FTPTYPE"]);
					$("input[name=APPORT]").val(detail["APPORT"]);
					$("input[name=FIXPATH]").val(detail["FIXPATH"]);
				} else if(usagnm == "DB") {
					$("select[name=DBTYPE]").val(detail["DBTYPE"]);
					$("input[name=DBPORT]").val(detail["DBPORT"]);
					$("input[name=DBSID]").val(detail["DBSID"]);					
					$("input[name=DBJNDI]").val(detail["DBJNDI"]);
				}
				
				$("input[name=CNTNID]").val(detail["CNTNID"]);
				$("input[name=CNTNPW]").val(detail["CNTNPW"]);
				$("input[name=CNTNIP]").val(detail["CNTNIP"]);
				$("select[name=USEYN]").val(detail["USEYN"]);
				$("select[name=ADAPTERTSNDRCVYPE]").val(detail["ADAPTERTSNDRCVTYPE"]);
						
				$("select[name=ENVRDVSNCD]").attr("disabled",true);
				$("select[name=SYSDVSNCD]").attr("disabled",true);				
				$("select[name=USAGNM]").attr("disabled",true);
				$("select[name=ADAPTERTSNDRCVYPE]").attr("disabled",true);
				
				envChangeEvent();
				$("select[name=USAGNM]").change(); 
				
				$("#gridDB")[0].addJSONData(data);
				$("#gridFile")[0].addJSONData(data);
				
				var adptrKind = detail["ADPTRKIND"];
				
				if ( adptrKind == '1' ){
					$("#formDB").show();
					$("#formFile").hide();
				}else{
					$("#formDB").hide();
					$("#formFile").show();
				}

				bandwidthEditableCheck();
				passwordChangeEvent();

				if (detail["PROP"]) {
					gridArray['PROP'].setData(detail["PROP"]);
				}

				if ("AP" == detail["USAGNM"]) {
					$("#btn_remote_file_search").show();
					buttonControl();
				}

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}

	function s3Download(objectKey) {

		let bucketName = $("input[name=CNTNDNS]").val();
		let url_FileDownload = '<c:url value="/bat/admin/adapter/adapterMan.json" />?cmd=DETAIL_S3_DOWNLOAD&bucketName='+bucketName+'&objectKey='+objectKey+'&serviceType='+sessionStorage["serviceType"];

		/* jQuery 1.12.1 버전에서는 responseType 을 blob으로 사용할 수 없어 fetch로 대체하였습니다. 2023. 08. 23. sunwook */
		fetch(url_FileDownload)
			.then(response => {
				const contentDisposition = response.headers.get('Content-Disposition');
				let filename = 'noname.txt';
				if (contentDisposition) {
					const filenameMatch = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/.exec(contentDisposition);
					if (filenameMatch && filenameMatch[1]) {
						filename = filenameMatch[1].replace(/['"]/g, '');
					}
				}

				return response.blob().then(blob => {
					return { blob, filename };
				});
			})
			.then(({ blob, filename }) => {
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.href = url;
				a.download = filename;
				document.body.append(a);
				a.click();
				a.remove();
				window.URL.revokeObjectURL(url);
			})
			.catch(error => console.error('Download error:', error));

	}

	function s3RetrieveAcl(objectKey) {
		let bucketName = $("input[name=CNTNDNS]").val();
		let url_retrieve_acl = '<c:url value="/bat/admin/adapter/adapterMan.json" />?cmd=DETAIL_S3_ACL&bucketName=' + bucketName + '&objectKey=' + objectKey + '&serviceType=' + sessionStorage["serviceType"];

		fetch(url_retrieve_acl)
				.then(response => response.text())
				.then(text => {
					alert(text);
				})
				.catch(error => console.error('Retrieve error:', error));
	}
	
	function adapterCodeGenerate() {
		
		let sysCode = $("#SYSDVSNCD option:selected").val();
      let usagNm = $("#USAGNM option:selected").val() == 'AP' ? 'FN' : $("#USAGNM option:selected").val();
		let sndRcvType = $("#ADAPTERTSNDRCVTYPE option:selected").val();
		
      let paramAdapterCode = sysCode+"_"+usagNm+"_"+sndRcvType+"_";
		
		$.ajax({
			url: url,
			type: "POST",
			data: {
				cmd: "GEN_ADAPTER_CODE", 
				paramAdapterCode: paramAdapterCode 
			},
			dataType: "json",
			success: function(response) {
				$("input[name=ADPTRCD]").val(response["adapterCode"]);
			},
			error: function(e) {
				alert(e.responseText);
			},
			async: false
		});
	}

	function propValidation(array) {
		if (!array) {
			return true;
		}
		if (array.length === 0) {
			return true;
		}

		let isInvalid = array.some(item => item.propGroup.trim() === "" || item.key.trim() === "" || item.value.trim() === "" || item.option.trim() === "")
		if (isInvalid) {
			console.warn('설정그룹, Key, Value, Option 은 필수값 입니다.');
			alert('설정그룹, Key, Value, Option 은 필수값 입니다.');
			return false;
		}

		const uniqueSet = new Set(array.map(item => item.propGroup + "-" + item.key));
		if (uniqueSet.size !== array.length) {
			console.warn('Key 값 중 중복값이 있습니다.');
			alert('Key 값 중 중복값이 있습니다.');
			return false;
		}

		return true;
	}
	
	$(document).ready(function() {
		
		$("input[name=ADPTRCD]").attr("readonly",true);
		
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.adptrCd}";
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

		const PROP = initializeEditGrid('PROP');
		
		gridRendering();

		init(key, detail);

		$("#btn_modify").click(function() {
			
			if (isDetail) {
				if ( confirm( '<%=localeMessage.getString("common.checkModify")%>' ) != true ) return;
			} else {
				if ( confirm( '<%=localeMessage.getString("common.checkInsert")%>' ) != true ) return;
			}
			
			if ($("#SYSDVSNCD option:selected").val() == "") {
            alert("<%= localeMessage.getString("batAdapterMan.alert2")%>");
				return;
			}
			if ($("#USAGNM option:selected").val() == "") {
            alert("<%= localeMessage.getString("batAdapterMan.alert2")%>");
				return;
			}
			if ($("#ADAPTERTSNDRCVTYPE option:selected").val() == "") {
				alert("<%= localeMessage.getString("batAdapterMan.alert2")%>");
				return;
			}
			
			if(!isDetail) {
				adapterCodeGenerate();
			}
			
			var postData = $('#ajaxForm').serializeArray();
			
			var envNms =  document.getElementById("ENVRDVSNCD");
			var envnm = envNms.options[envNms.selectedIndex].text;
			
			$("input[name=ENVRDVSNNM]").val(envnm);
			
			var dvsnnms = document.getElementById("SYSDVSNCD");
			var dvsnnm = dvsnnms.options[dvsnnms.selectedIndex].text;
			
			postData.push({
				name : "ENVRDVSNCD",
				value : envNms.options[envNms.selectedIndex].value
			});
			
			postData.push({
				name : "SYSDVSNCD",
				value : dvsnnms.options[dvsnnms.selectedIndex].value
			});
			
			postData.push({
				name : "SYSDVSNNM",
				value : dvsnnm
			});
			
			var usagnms = document.getElementById("USAGNM");
			var usagnm = usagnms.options[usagnms.selectedIndex].value;
			postData.push({
				name : "USAGNM",
				value : usagnm
			});

			postData.push({
				name : "isPasswordChanged",
				value : isPasswordChanged
			});
			
			if (isDetail) {
				postData.push({
					name : "cmd",
					value : "UPDATE"
				});
			} else {
				postData.push({
					name : "cmd",
					value : "INSERT"
				});
				
			}

			/* jexcel */
			if (gridArray['PROP'].getJson().length === 1 &&
				gridArray['PROP'].getJson()[0].propGroup.trim() === "" && gridArray['PROP'].getJson()[0].key.trim() === "" && gridArray['PROP'].getJson()[0].value.trim() === "" && gridArray['PROP'].getJson()[0].option.trim() === "") {
				postData.push({name: "PROP", value: ""});
			} else if(gridArray['PROP'].getJson().length === 0) {
				postData.push({name: "PROP", value: ""});
			} else {
				const temp = JSON.stringify(gridArray['PROP'].getJson()).replaceAll('\\u0000', '');
				gridArray['PROP'].setData(JSON.parse(temp));
				postData.push({name: "PROP", value: JSON.stringify(gridArray['PROP'].getJson())});

				if (!propValidation(gridArray['PROP'].getJson())) {
					return;
				}
			}

			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(json) {
					alert(json.message);
					goNav(returnUrl);
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
			
		});
		$("#btn_delete").click(function() {
			
			if ( confirm( '<%=localeMessage.getString("common.checkDelete")%>' ) != true ) return;
			
			var postData = $('#ajaxForm').serializeArray();
			postData.push({
				name : "adptrKind",
				value : $("select[name=adptrKind]").val()
			});
			postData.push({
				name : "cmd",
				value : "DELETE"
			});
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(args) {
					alert("<%= localeMessage.getString("common.deleteMsg")%>");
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
			var url2 = url_view;
			
			var adptrKind = $("select[name=adptrKind]").val();
			if ( adptrKind == '1' ){
				url2 = url2 + "?cmd=SUBDB";
			}else{
				url2 = url2 + "?cmd=SUBFILE";
			}
			url2 = url2 + '&page='+'${param.page}';
            url2 = url2 + '&returnUrl='+getReturnUrl();
            url2 = url2 + '&menuId='+'${param.menuId}';
			//검색값
            url2 = url2 + '&'+getSearchUrl();
            //key값
            url2 = url2 + '&adptrCd='+$("input[name=adptrCd]").val();
            url2 = url2 + '&workGrpCd='+$("select[name=workGrpCd]").val();

			goNav(url2);
			//showModal(url2,args,800,600,detail,'scroll:yes;resizable:yes;');
		});
		$("#btn_download_sql").click(function() {
			
			if ( confirm( "입력쿼리를 다운로드하시겠습니까?" ) != true ) return;
			
			var adptrCdList = [];
			adptrCdList.push($("input[name=adptrCd]").val());
			var postData = $('#ajaxForm').serializeArray();
			var fileName = "BAT_ADPTR_INPUT_QUERY.sql";
			
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
			});
 			postData.push({
 				name : "adptrCdList",
 				value : adptrCdList
 			});
			postData.push({
				name : "fileName",
				value : fileName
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
				    url2 = url2 + '&fileName='+fileName;
				    
					goNav(url2);
							
 					alert("어댑터 입력 SQL문이 다운로드되었습니다.");
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
		$("input[name=CNTNPW]").keyup(function () {
			isPasswordChanged = true;
		});
		$("img[id=btn_clone_"+svrType+"]").click(function() {
			
			if ( confirm( "복사하시겠습니까?" ) != true ) return;
			
			var adptrCdList = [];
			adptrCdList.push($("input[name=adptrCd]").val().trim());
			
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
	 					alert('<%=localeMessage.getString("common.croneMsg")%>');
					} else if (args.error != "") {
						if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
							alert("어댑터가 이미 존재하여 복사되지 않었습니다.");
						} else {
							alert("오류가 발생하여 복사되지 않았습니다. 오류 : "+args.error);
						}
					}
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
			
		});
		
		$("#btn_conn_check").click(function(event) {
			
			if ( confirm( "어댑터에 대한 연결검증을 수행합니다.\n해당 작업은 수 분가량 소요될 수 있습니다." ) != true ) return;
			
			$.ajax({
				url: url,
				data: {
					cmd: 'LIST_BAT_CONN',
					adapterCode: $("input[name=ADPTRCD]").val()
				},
				dataType: "json",
				type: "POST",
				success: function(response) {
					var result = "";
					response.rows.forEach(item => {
						result += "Host: "+item.hostName;
						result += "\nDestination: "+item.destination;
						result += "\nValid: "+item.valid;
						result += "\nMsg: "+item.message+"\n";
					});
					alert(result);
				},
				error: function (e) {
					alert("ERROR:" + e.responseText);
				},
			});
			
		});

		let popPostBucket = {
			cmd: 'LIST_BUCKET',
			bucketName: $("input[name=CNTNDNS]").val(),
			prefix: $("input[name=prefix]").val()
		};

		$('#grid_pop_bucket').jqGrid({
			datatype : "local",
			mtype : "POST",
			// url: url,
			postData: popPostBucket,
			colNames:[
				'eTag',
				'key',
				'size',
				'storageClassAsString',
				'lastModified',
				'download',
				'ACL auth'
			],
			colModel:[
				{ name : 'eTag'             , align:'left'    , width:100 },
				{ name : 'key'                , align:'left'    , width:200 },
				{ name : 'size'               , align:'center', width:30 },
				{ name : 'storageClassAsString' , align:'center', width:50 },
				{ name : 'lastModifiedLong'    , align:'center', width:80,
					formatter : (longTime) => {
						let date = new Date(longTime);
						date.setHours(date.getHours()+9);
						return date.toISOString().replace('T', ' ').substring(0, 19);
					}
				},
				{
					name: 'fileDownloadBtn',
					align: 'center',
					width: 80,
					formatter: function(cellvalue, options, rowObject) {
						return "<img class='btn_pop_download' src='<c:url value='/images/bt/pop_download.gif' />' style='cursor: pointer; z-index: 10;' />";
					}
				},
				{
					name: 'aclAuthBtn',
					align: 'center',
					width: 80,
					formatter: function(cellvalue, options, rowObject) {
						return "<img class='btn_acl_retrieve' src='<c:url value='/images/bt/pop_detail.gif' />' style='cursor: pointer; z-index: 10;' />";
					}
				},
			],
			jsonReader: {
				repeatitems:false
			},
			rowNum : 1000,
			autoheight: true,
			height: 450,
			autowidth: true,
			viewrecords: true,
			gridComplete: function() {
				var $grid = $(this);
				var colModel = $grid.getGridParam("colModel");
				for (var i = 0; i < colModel.length; i++) {
					$grid.setColProp(colModel[i].name, { sortable: false }); // 그리드 헤더 화살표 삭제(정렬X)
				}

				// 다운로드 버튼 클릭 이벤트
				$grid.off('click', '.btn_pop_download').on('click', '.btn_pop_download', function() {
					var rowId = $(this).closest('tr.jqgrow').attr('id');
					var objectKey = $grid.jqGrid('getCell', rowId, 'key');
					s3Download(objectKey);
				});

				// ACL 조회 버튼 클릭 이벤트
				$grid.off('click', '.btn_acl_retrieve').on('click', '.btn_acl_retrieve', function() {
					var rowId = $(this).closest('tr.jqgrow').attr('id');
					var objectKey = $grid.jqGrid('getCell', rowId, 'key');
					s3RetrieveAcl(objectKey);
				});
			},
			loadError: function (jqXHR, textStatus, errorThrown) {
				var location ='<%=request.getContextPath()%>/';
				comloadError(jqXHR, textStatus, errorThrown ,location);
			},
			onSelectRow: function(rowid,status) {

			}
		});

		$("#btn_remote_file_search").click(function() {
			if ($("[name=FTPTYPE]").val() == "AWS_S3") {
				modal_bucket.style.display = "block";
				$("#content_modal_flag").hide();
				$("#content_modal_bucket").show();
				jQuery("#grid_pop_bucket").jqGrid('setGridWidth', $("#content_modal_bucket").width());
			} else {
				modal_sftp.style.display = "block";
				$("#modalAdapterCode").val($("input[name=ADPTRCD]").val());
				$("#modalDirectory").val("/your-directory");
			}
		});

		$("#btn_bucket_pop_search").click(function() {

			let popBucketPost = {
				cmd: 'LIST_BUCKET',
				bucketName: $("input[name=CNTNDNS]").val(),
				prefix: $("input[name=prefix]").val()
			}

			$("#grid_pop_bucket").setGridParam({ postData: popBucketPost, page : "1", url : url, datatype:'json' }).trigger("reloadGrid");
		});

		$("#btn_modal_search").click(function() {

			$.ajax({
				url: url,
				type: "POST",
				data: {
					cmd: "LIST_REMOTE_FILES",
					modalAdapterCode: $("#modalAdapterCode").val(),
					modalDirectory: $("#modalDirectory").val()
				},
				success: function(response) {
					$("#modalResultArea").text(response);
				},
				error: function(e) {
					alert(e.responseText);
				},
				beforeSend: function() {
					loadingModal.style.display = "flex";
				},
				complete: function() {
					loadingModal.style.display = "none";
				}
			});

		});

		$("[name^=pop]").keydown(function(key){
			if (key.keyCode == 13){
				$("#btn_search_pop").click();
			}
		});

		var modal_sftp = document.getElementById("modal_sftp");
		var modal_bucket = document.getElementById("modal_bucket");
		var loadingModal = document.getElementById("loadingModal");
		window.onclick = function (event) {
			if (event.target == modal_sftp) {
				modal_sftp.style.display = "none";
			}
			if (event.target == modal_bucket) {
				modal_bucket.style.display = "none";
			}
		}

		$(window).on('resize.jqGrid', function () {
			jQuery("#gridDB").jqGrid('setGridWidth', $("#content_middle").width());
			jQuery("#gridFile").jqGrid('setGridWidth', $("#content_middle").width());
		});

		buttonControl(key);
		titleControl(key);

		if (devSvr) {
			setBtnHide(roleString, " ", "btn_clone_dev");
			setBtnHide(roleString, " ", "btn_clone_prod");
			setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_stg");
		} else if (stgSvr) {
			setBtnHide(roleString, " ", "btn_clone_dev");
			setBtnHide(roleString, " ", "btn_clone_stg");
			setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_prod");
		} else if (prdSvr) {
			setBtnHide(roleString, " ", "btn_clone_stg");
			setBtnHide(roleString, " ", "btn_clone_prod");
			setBtnHide(roleString, " ", "btn_clone_dev");
		} else {
			setBtnHide(roleString, " ", "btn_clone_stg");
			setBtnHide(roleString, " ", "btn_clone_prod");
			setBtnHide(roleString, isDetail ? "admin" : " ", "btn_clone_dev");
		}
       
	});

	function initializeEditGrid(gridId) {
		const itemTypes = ['Field'];
		const propGroupTypes = [
			{id: 'GenericConfig', 			name: 'GenericConfig'},
			{id: 'JschConnectionConfig', 	name: 'JschConnectionConfig'},
			{id: 'JschSessionPoolConfig', 	name: 'JschSessionPoolConfig'},
			{id: 'S3BucketConfig', 			name: 'S3BucketConfig'},
		]
		const optionTypes = [
			{id: 'APPEND', name: 'APPEND'},
			{id: 'REPLACE', name: 'REPLACE'},
		]
		columns = [ // for columnData prop
			{
				title: '설정 그룹',
				name: 'propGroup',
				type: 'autocomplete',
				source: propGroupTypes,
				width: 150,
			},
			{
				title: 'key',
				name: 'key',
				type: 'text',
				width: 150,
			},
			{
				title: 'value',
				name: 'value',
				type: 'text',
				width: 300,
			},
			{
				title: 'description',
				name: 'description',
				type: 'text',
				width: 500,
			},
			{
				title: 'option',
				name: 'option',
				type: 'autocomplete',
				source: optionTypes,
				width: 150,
			},
		];
		columnNames = [];
		for (let i = 0; i < columns.length; i++) {
			columnNames[i] = columns[i].name;
		}
		var grid = jexcel(document.getElementById(gridId), {
			data: [[]],
			columns: columns,
			rowResize: false,
			rowDrag: true,
			columnResize: false,
			columnDrag: false,
			columnSorting: false,
			autoIncrement: false,
			allowInsertColumn: false,
			allowInsertOnTab: true,
			tableOverflow: true,
			allowManualInsertRow: false,
			tableHeight: 2500,
			tableWidth: '100%;',
			onchange: {},
			allowDeletingAllRows: true,
			onbeforepaste: beforePaste,
			updateTable: customUpdateTable,
			contextMenu: function (obj, x, y, e) {
				var items = [];

				if (y == null) {
					// Insert a new column
					if (obj.options.allowInsertColumn == true) {
						items.push({
							title: obj.options.text.insertANewColumnBefore,
							onclick: function () {
								obj.insertColumn(1, parseInt(x), 1);
							}
						});
					}

					if (obj.options.allowInsertColumn == true) {
						items.push({
							title: obj.options.text.insertANewColumnAfter,
							onclick: function () {
								obj.insertColumn(1, parseInt(x), 0);
							}
						});
					}

					// Delete a column
					if (obj.options.allowDeleteColumn == true) {
						items.push({
							title: obj.options.text.deleteSelectedColumns,
							onclick: function () {
								obj.deleteColumn(obj.getSelectedColumns().length ? undefined : parseInt(x));
							}
						});
					}

					// Rename column
					if (obj.options.allowRenameColumn == true) {
						items.push({
							title: obj.options.text.renameThisColumn,
							onclick: function () {
								obj.setHeader(x);
							}
						});
					}

					// Sorting
					if (obj.options.columnSorting == true) {
						// Line
						items.push({type: 'line'});

						items.push({
							title: obj.options.text.orderAscending,
							onclick: function () {
								obj.orderBy(x, 0);
							}
						});
						items.push({
							title: obj.options.text.orderDescending,
							onclick: function () {
								obj.orderBy(x, 1);
							}
						});
					}
				} else {
					// Insert new row
					if (obj.options.allowInsertRow == true) {
						items.push({
							title: '행 삽입',
							onclick: function () {
								const selectedCell = obj.selectedCell;
								if (selectedCell == null) {
									obj.insertRow(1, parseInt(y), 1);
								} else {
									const y1 = Number(selectedCell[1]);
									const y2 = Number(selectedCell[3]);
									const top = y1 < y2 ? y1 : y2;
									const gap = (y1 < y2 ? y2 - y1 : y1 - y2) + 1;
									obj.insertRow(gap, top, 1);
								}
							}
						});

						items.push({
							title: '행 추가',
							onclick: function () {
								const selectedCell = obj.selectedCell;
								if (selectedCell == null) {
									obj.insertRow(1, parseInt(y), 1);
								} else {
									const y1 = Number(selectedCell[1]);
									const y2 = Number(selectedCell[3]);
									const bottom = y1 > y2 ? y1 : y2;
									const gap = (y1 < y2 ? y2 - y1 : y1 - y2) + 1;
									obj.insertRow(gap, bottom);
								}
							}
						});
					}

					if (obj.options.allowDeleteRow == true) {
						items.push({
							title: '행 삭제',
							onclick: function () {
								obj.deleteRow(obj.getSelectedRows().length ? undefined : parseInt(y));
							}
						});
					}
				}

				// Line
				items.push({type: 'line'});
				items.push({
					title: '행 이동',
					submenu: [
						{
							title: '위로이동',
							shortcut: 'Alt + ↑',
							onclick: function () {
								moveSelectionRow(gridId, true);
							}
						},
						{
							title: '아래로이동',
							shortcut: 'Alt + ↓',
							onclick: function () {
								moveSelectionRow(gridId, false);
							}
						},
					]
				});

				return items;
			}
		});

		$('#' + gridId).on("keydown", function (e) {
			if (e.altKey) {
				if (e.keyCode == 39) {
					updateSelectedDepth(gridId, true);
					return false;
				}
				if (e.keyCode == 37) {
					updateSelectedDepth(gridId, false);
					return false;
				}
				if (e.keyCode == 38) {
					moveSelectionRow(gridId, true);
					return false;
				}
				if (e.keyCode == 40) {
					moveSelectionRow(gridId, false);
					return false;
				}
			}
			if (!e.shiftKey && e.keyCode == 9) {
				onTabKey(gridId, e);
			}
		});

		toolbarHtml = '<button type="button" class="cssbtn smallBtn" id="btn_item_add" onClick="itemAdd(\'' + gridId + '\')" style="margin-right:5px; vertical-align:middle; font-weight:bold;"><i class="material-icons">add</i><%= localeMessage.getString("common.itemAdd") %></button>'
				+ '<button type="button" class="cssbtn smallBtn" id="btn_item_delete" onClick="itemDel(\'' + gridId + '\')" style="margin-right:5px; vertical-align:middle; font-weight:bold;"><i class="material-icons">delete</i><%= localeMessage.getString("common.itemRemove") %></button>'
				+ '<br/>';
		$('#' + gridId).children().first().before(toolbarHtml);

		/* resize */
		var screenWidth = $(window).width() - 113;
		var columnWidth = 0;
		columns.forEach(function (element) {
			columnWidth += element.width;
		});
		var gap = screenWidth - columnWidth;
		var halfGap = gap / 2;
		grid.setWidth(0, Number(columns[0].width) + halfGap);
		grid.setWidth(1, Number(columns[1].width) + halfGap);

		initDialog();

		gridArray[gridId] = '';
		gridArray[gridId] = grid;

		return grid;
	}

	var customUpdateTable = function (instance, cell, col, row, val, label, cellName) {
		if (gridArray != undefined) {
			var gridId = $(instance).prop("id");
			var customUpdateTableGrid = gridArray[gridId];
			if (col == 0 && val != null && val != '') {
				//cell.style.backgroundColor = '#f46e42';
				cell.style.textAlign = 'left';
				var rowData = customUpdateTableGrid.getRowData(Number(row));
				if (rowData.length > 1) {
					const itemLenIndex = columnNames.indexOf('LOUTITEMDEPTH');
					console.log(itemLenIndex);
					const depth = Number(rowData[itemLenIndex]);
					cell.style.textAlign = 'left';
					const padding = depth == 1 ? 5 : (depth * 10);
					cell.style.paddingLeft = padding + 'px';
				}
			}
		}
	}

	const beforePaste = function (instance, data) {

		var gridId = $(instance).prop("id");
		var beforePasteleGrid = gridArray[gridId];

		const selectedCell = beforePasteleGrid.selectedCell;
		const obj = beforePasteleGrid;


		var ax = Number(selectedCell[0]),
				ay = Number(selectedCell[1]),
				bx = Number(selectedCell[2]),
				by = Number(selectedCell[3]);

		// Paste filter
		var x = ax,
				y = ay,
				w = bx - x + 1,
				h = by - y + 1;

		// change paste range if select is from right to left
		if (bx < ax) {
			x = bx;
			w = ax - x + 1;
		}
		// change paste range if select is from down to up
		if (by < ay) {
			y = by;
			h = ay - y + 1;
		}

		// Controls
		var hash = obj.hash(data);
		var style = (hash == obj.hashString) ? obj.style : null;

		// Depending on the behavior
		if (obj.options.copyCompatibility == true && hash == obj.hashString) {
			var data = obj.data;
		}

		// Split new line
		var data = obj.parseCSV(data, "\t");

		//modify data to allow wor extending paste range in multiples of input range
		if (w > 1 & Number.isInteger(w / data[0].length)) {
			style = null;
			repeats = w / data[0].length;

			var arrayB = data.map(function (row, i) {
				var arrayC = Array.apply(null, {length: repeats * row.length})
						.map(function (e, i) {
							return row[i % row.length]
						});
				return arrayC
			});
			data = arrayB;

		}
		if (h > 1 & Number.isInteger(h / data.length)) {
			style = null;
			var repeats = h / data.length;
			var arrayB = Array.apply(null, {length: repeats * data.length})
					.map(function (e, i) {
						return data[i % data.length]
					});
			data = arrayB;
		}

		if (x != null && y != null && data) {
			// Records
			var i = 0;
			var j = 0;
			var records = [];
			var newStyle = {};
			var oldStyle = {};
			var styleIndex = 0;

			// Index
			var colIndex = parseInt(x);
			var rowIndex = parseInt(y);
			var row = null;

			// Go through the columns to get the data
			while (row = data[j]) {
				i = 0;
				var colIndex = parseInt(x);

				while (row[i] != null) {
					// Update and keep history
					var record = obj.updateCell(colIndex, rowIndex, row[i]);
					// Keep history
					records.push(record);
					// Style
					if (style) {
						var columnName = jexcel.getColumnNameFromId([colIndex, rowIndex]);
						newStyle[columnName] = style[styleIndex];
						oldStyle[columnName] = obj.getStyle(columnName);
						obj.records[rowIndex][colIndex].setAttribute('style', style[styleIndex]);
						styleIndex++
					}
					i++;
					if (row[i] != null) {
						if (colIndex >= obj.headers.length - 1) {
							obj.insertColumn();
						}
						colIndex = obj.right.get(colIndex, rowIndex);
					}
				}

				j++;
				if (data[j]) {
					if (rowIndex >= obj.rows.length - 1) {
						obj.insertRow();
					}
					var rowIndex = obj.down.get(x, rowIndex);
				}
			}

			// Select the new cells
			obj.updateSelectionFromCoords(x, y, colIndex, rowIndex);

			// Update history
			obj.setHistory({
				action: 'setValue',
				records: records,
				selection: obj.selectedCell,
				newStyle: newStyle,
				oldStyle: oldStyle,
			});

			// Update table
			obj.updateTable();
		}
		return false;
	};

	function moveSelectionRow(gridId, up) {

		var moveSelectionRowGrid = gridArray[gridId];

		const selectedCell = moveSelectionRowGrid.selectedCell;

		const correction = up ? -1 : 1;
		const selectionCorrection = up ? 0 : 2;

		if (selectedCell != null) {
			const x1 = Number(selectedCell[0]);
			const y1 = Number(selectedCell[1]);
			const x2 = Number(selectedCell[2]);
			const y2 = Number(selectedCell[3]);
			if (up) {
				if (y1 === 0)
					return;
				moveSelectionRowGrid.moveRow(y1 + correction, y2);
			} else {
				const rowSize = moveSelectionRowGrid.getData().length;
				if (y2 + 1 === rowSize)
					return;
				moveSelectionRowGrid.moveRow(y2 + correction, y1);
			}

			const CODE_A = 65;
			const x1Code = String.fromCharCode(CODE_A + x1);
			const x2Code = String.fromCharCode(CODE_A + x2);
			const startCellCode = x1Code + (y1 + selectionCorrection);
			const endCellCode = x2Code + (y2 + selectionCorrection);

			moveSelectionRowGrid.updateSelection(moveSelectionRowGrid.getCell(startCellCode), moveSelectionRowGrid.getCell(endCellCode));
		}
	}

	function updateSelectedDepth(gridId, increse) {

		var updateSelectedDepthGrid = gridArray[gridId];

		const selectedCell = updateSelectedDepthGrid.selectedCell;
		const depthColumn = 2;

		if (selectedCell != null) {
			const y1 = Number(selectedCell[1]);
			const y2 = Number(selectedCell[3]);
			const top = y1 < y2 ? y1 : y2;
			const gap = (y1 < y2 ? y2 - y1 : y1 - y2) + 1;

			const values = [];
			for (let i = 0; i < gap; i++) {
				const cellNum = 'C' + (top + i + 1);
				let value = Number(updateSelectedDepthGrid.getValue(cellNum));
				value = increse ? value + 1 : (value === 1 ? 1 : value - 1);
				values[i] = String(value);
			}
			updateValues(gridId, top, depthColumn, values);
		}
	}

	function updateValues(gridId, x, y, values) {

		var updateSelectedDepthGrid = gridArray[gridId];

		var records = [];
		for (let i = 0; i < values.length; i++) {
			const rowIndex = x + i;
			// Update and keep history
			var record = updateSelectedDepthGrid.updateCell(y, rowIndex, values[i]);
			// Keep history
			records.push(record);
		}

		// Update history
		updateSelectedDepthGrid.setHistory({
			action: 'setValue',
			records: records,
			selection: updateSelectedDepthGrid.selectedCell,
		});

		// Update table
		updateSelectedDepthGrid.updateTable();
	}

	function itemDel(gridId) {

		var itemDelGrid = gridArray[gridId];

		const selectionRows = itemDelGrid.getSelectedRows();
		if (selectionRows.length != 0) {
			const idx = selectionRows[0].rowIndex - 1;
			const len = selectionRows.length;
			itemDelGrid.deleteRow(idx, len);
		}
	}

	function onTabKey(gridId, event) {

		var onTabKeyGrid = gridArray[gridId];

		const selectedCell = onTabKeyGrid.selectedCell;
		const x = Number(selectedCell[0]) + 1;
		const y = Number(selectedCell[1]) + 1;
		const rowSize = onTabKeyGrid.getData().length;
		const colSize = columnNames.length;

		if (x === colSize) {
			if (y === rowSize) {
				onTabKeyGrid.insertRow();
			}
			const cellNum = 'A' + (y + 1);
			onTabKeyGrid.updateSelection(onTabKeyGrid.getCell(cellNum));
			event.preventDefault();
			event.stopPropagation();
		}
		console.log(x + ',' + y + ',' + rowSize + ',' + colSize);
	}

	function closeAddRowDialog() {
		$('#add_row_dialog').dialog("close");
	}

	function addNewRow() {

		var gridId = $("#dialogGridId").val();
		var addNewRowGrid = gridArray[gridId];
		var cnt = $("input[name=add_row_count]").val();
		if (cnt == "" || cnt == undefined) return;
		const ncnt = Number(cnt);

		if (addNewRowGrid.getJson().length == 0) {
			const ncnt = Number(cnt) - 1;
			addNewRowGrid.setData([{}]);
			if (ncnt != 0) {
				addNewRowGrid.insertRow(ncnt);
			}
		} else {
			const ncnt = Number(cnt);
			addNewRowGrid.insertRow(ncnt);
		}

		$('#add_row_dialog').dialog("close");
		closeAddRowDialog();
	}

	function initDialog() {
		$('#add_row_dialog').dialog({
			resizable: false,
			autoOpen: false,
			height: "auto",
			width: 400,
			modal: true,
			buttons: [{
				text: "Add"
				, click: function () {
					addNewRow();
				}
			},
				{
					text: "Cancel"
					, click: function () {
						closeAddRowDialog();
					}
				}
			]
		});

		$("input[name=add_row_count]").keydown(function (key) {
			if (key.keyCode == 13) {
				addNewRow();
			}
		});
	}

	function itemAdd(gridId) {

		var itemAddGrid = gridArray[gridId];

		itemAddGrid.resetSelection();
		$("input[name=add_row_count]").val("");
		$("#dialogGridId").val(gridId);
		$('#add_row_dialog').dialog("open");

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
			<div class="content_middle" id="content_middle">

				<div class="search_wrap">
					<button type="button" class="cssbtn" id="btn_remote_file_search" level="W" status="DETAIL" style="display: none;" ><i class="material-icons">search</i><%=localeMessage.getString("batInterfaceMan.remoteFileSearch")%></button>
               		<button type="button" class="cssbtn" id="btn_conn_check" level="W" status="DETAIL" delFlg="true"><i class="material-icons">published_with_changes</i><%= localeMessage.getString("button.verifyConn") %></button><!-- 수정 -->
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button><!-- 수정 -->
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" ><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button><!-- 삭제 -->
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button><!-- 이전화면 -->
				</div>
					
				<div class="title"><%= localeMessage.getString("batAdapterMan.title")%><span class="tooltip" ><%= localeMessage.getString("batAdapterMan.tooltip2")%></span></div>				
				
				<!-- detail -->
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th><%=localeMessage.getString("dashMain.ser")%> <font color="red"> *</font></th>
							<td style="width:30%;">
								<div class="select-style">
									<select name="ENVRDVSNCD" id="ENVRDVSNCD">
										<option value="D">Dev</option>
										<option value="T">Test</option>
										<option value="O">Prod</option>
									</select>
									<input type="hidden" name="ENVRDVSNNM"/>
								</div><!-- end.select-style -->			
							</td>
							<th><%=localeMessage.getString("batAdapterMan.adptCd")%></th>
							<td style="width:30%;"><input type="text" name="ADPTRCD"></td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batAdapterMan.useYn")%></th>
							<td style="width:30%;">
								<div class="select-style">
									<select name="USEYN" >
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
                              <option value="0"><%=localeMessage.getString("combo.usen")%></option>
									</select>
								</div><!-- end.select-style -->			
							</td>
                     <th><%=localeMessage.getString("batAdapterMan.systemCd")%><font color="red"> *</font></th>
							<td style="width:30%;">
								<div class="select-style" style="position: relative; width: 100%;">
									<select name="SYSDVSNCD" id="SYSDVSNCD"></select>
								</div>
							</td>
						</tr>
                  <tr><th><%=localeMessage.getString("batAdapterMan.adapterType")%><font color="red"> *</font></th>
							<td style="width:30%;">
								<div class="select-style">
									<select name="USAGNM" id="USAGNM" onchange="bandwidthEditableCheck()" >
										<option value="AP">FILE</option>										
										<option value="DB">DB</option>										
									</select>
								</div><!-- end.select-style -->			
							</td>
							<th><%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%></th>
							<td>
								<div class="select-style">
									<select name="ADAPTERTSNDRCVYPE" id="ADAPTERTSNDRCVTYPE" onchange="bandwidthEditableCheck()" >
										<option value="IN">IN</option>										
										<option value="OT">OUT</option>										
									</select>
								</div>
							</td>
						</tr>
						<tr>
                     <th><%=localeMessage.getString("batAdapterMan.host")%></th><td><input type="text" name="CNTNDNS"></td>
					 <th>Bandwidth (KB/sec)</th><td><input type="text" name="BANDWIDTH" id="BANDWIDTH" disabled="disabled"></td>
<%--                     <th><%=localeMessage.getString("batAdapterMan.ipAdress")%></th><td><input type="text" name="CNTNIP"></td>--%>
                     <input type="hidden" name="CNTNIP">
						</tr>
						<tr>
                     <th>USER ID</th><td><input type="text" name="CNTNID" autocomplete="off"></td>
							<th><%=localeMessage.getString("batAdapterMan.dbType")%></th><td><div class="select-style"><select type="text" name="DBTYPE"></select></div></td>
						</tr>
						<tr>
                     <th>USER PASSWORD</th><td><input type="text" name="CNTNPW" autocomplete="off"></td>
                     <th>DB PORT</th><td><input type="text" name="DBPORT"></td>
						</tr>
						<tr>
							<th>FTP TYPE <font color="red"> *</font></th><td style="width:30%;"><div class="select-style"><select type="text" name="FTPTYPE"></select></div></td>
							<th><%=localeMessage.getString("batAdapterMan.dbName")%></th><td><input type="text" name="DBSID"></td>
						</tr>
						<tr>
                     <th><%= localeMessage.getString("batAdapterMan.svrPort")%></th><td><input type="text" name="APPORT"></td>
							<th>DB JNDI<font color="red"> *</font></th><td><input type="text" name="DBJNDI"></td>
						</tr>
					</table>
				</form>

				<div style="margin-top: 15px; margin-bottom: 15px; font-size: 16px;"><span>Adapter Property</span></div>
				<div id="PROP" style="width: 100%;"></div>
				
				<div style="margin-top: 15px; margin-bottom: 15px; font-size: 16px;"><span><%=localeMessage.getString("batInterfaceMan.iflist")%></span></div>
            <div style="display: none;" id="formDB">
					<table id="gridDB" ></table>
				</div>
            <div style="display: none;" id="formFile">
					<table id="gridFile"></table>
				</div>
			</div><!-- end content_middle -->

			<div id="add_row_dialog" title="항목 추가">
				<input type="hidden" id="dialogGridId"/>
				추가 행 : <input type="text" name="add_row_count" style="width:30px"/>갯수
			</div>

			<div id="modal_bucket" class="modal">
				<div id="modal-content" class="modal-content">
					<div id="content_modal_bucket" class="content_middle" style="width: 100%; margin-top: 0px; padding: 20px;">
						<div class="title">
							<span>AWS S3 Bucket</span>
						</div>
						<div class="search_wrap">
							<button type="button" class="cssbtn" id="btn_bucket_pop_search" level="W" status="DETAIL"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
						</div>
						<table class="table_row" cellspacing="0">
							<tr>
								<th style="width:20%;">Prefix </th>
								<td><input type="text" name="prefix"/></td>
							</tr>
						</table>
						<table id="grid_pop_bucket" width="100%"></table>
						<div id="pager"></div>
					</div>
				</div>
			</div>

			<div id="modal_sftp" class="modal">
				<div class="modal-content" style="display: block;">
					<div align="right" style="margin-bottom: 10px;">
						<table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
							<tbody>
							<tr>
								<th>어댑터 코드</th>
								<td>
									<input id="modalAdapterCode" name="modalAdapterCode" type="text" readonly="readonly"/>
								</td>
								<th>원격지 디렉토리</th>
								<td>
									<input id="modalDirectory" name="modalDirectory" type="text"/>
								</td>
								<th>검색</th>
								<td align="center" style="width: 10%;">
									<button style="display: none;" type="button" class="cssbtn" id="btn_modal_search"
											level="W" status="DETAIL"><i
											class="material-icons">search</i><%=localeMessage.getString("button.search")%>
									</button>
								</td>
							</tr>
							</tbody>
						</table>
					</div>
					<div>
						<textarea id="modalResultArea" rows="" cols="" style="height: 550px; width: 100%;"></textarea>
					</div>
				</div>
			</div>

			<div id="loadingModal" class="loadingModal">
				<div class="spinner"></div>
			</div>

		</div><!-- end right_box -->
	</body>
</html>