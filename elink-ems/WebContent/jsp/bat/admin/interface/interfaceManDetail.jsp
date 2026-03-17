<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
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

	var url      = '<c:url value="/bat/admin/interface/interfaceMan.json" />';
	var url_view = '<c:url value="/bat/admin/interface/interfaceMan.view" />';
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';
	
	var isDetail = false;
   
   /** variable for insert new interface **/
   var sourceAdapters = [];
   var targetAdapters = [];

	function unformatterFunction(cellvalue, options, rowObject) {
		var rowId = options["rowId"];
		return "";
	}
	
	function formatterFunction(cellvalue, options, rowObject) {
		var rowId = options["rowId"];
		return "<img id='btn_pop_delete' name='img_"+rowId+"' src=<c:url value='/img/btn_grid_delete.png' /> />";
	}
	
   function stepTypeFormatter(cellvalue, options, rowObject) {
      if(cellvalue == 'F') {
         return 'FILE';
      } else if (cellvalue == 'D') {
         return 'DB';
      } else {
         return 'unknown';
      }
   }
   
   function stepTypeUnformat(cellvalue, options, rowObject) {
      if(cellvalue == 'FILE') {
         return 'F';
      } else if (cellvalue == 'DB') {
         return 'D';
      }
   }
   
	function gridRendering() {
      
      $('#grid').jqGrid({
			datatype : "json",
			mtype : 'POST',
			colNames : [ 
            '<%=localeMessage.getString("batAdapterMan.stepType")%>',
            '<%=localeMessage.getString("batAdapterMan.seq")%>',
				'<%=localeMessage.getString("batAdapterMan.adptCd")%>',
            '<%=localeMessage.getString("batAdapterMan.stepName")%>',
            '<%=localeMessage.getString("batAdapterMan.stepDesc")%>',
            '<%=localeMessage.getString("batAdapterMan.connectInfo")%>',
            '<%=localeMessage.getString("batAdapterMan.serverPort")%>',
            '<%=localeMessage.getString("batAdapterMan.connectType")%>',
            '<%=localeMessage.getString("batAdapterMan.connectId")%>',
            //'<%=localeMessage.getString("batAdapterMan.del")%>'
			],
			colModel : [
            { name : 'STEP_TYPE'     , align : 'center', width : 100, formatter: stepTypeFormatter, unformat: stepTypeUnformat },
            { name : 'INTFIDSEQ'     , align : 'center', width : 60 },
            { name : 'ADPTRCD'        , align : 'center' },
            { name : 'STEP_NAME'    , align : 'left', width : 300 },
            { name : 'STEP_DESC'    , align : 'left', width : 300 },
            { name : 'CONNECT_INFO' , align : 'center', width : 300 }, 
            { name : 'SERVER_PORT'    , align : 'center' , width : 80},
            { name : 'CONNECT_TYPE' , align : 'center' , width : 100},
            { name : 'USER_ID'      , align : 'center' , width : 100},
            //{ name : 'DELETEYN'      , align : 'center', width : 100, formatter : formatterFunction, unformat : unformatterFunction }
			],
			jsonReader : {
            root : "stepList",
				repeatitems : false
			},			
			onSelectRow: function(rowId,status){
              
			},
	        onSortCol : function(){
	        	return 'stop';	//정렬 방지
	        },
			ondblClickRow: function(rowId) {
            
            let rowData = $(this).getRowData(rowId);
            
            let url2 = '';
            
            let adptrCd    = rowData['ADPTRCD'];
            let intfIdSeq = rowData['INTFIDSEQ'];
            let workGrpCd = $("select[name=workGrpCd]").val();
            let reqCmd = "${param.reqCmd}";
            let isDetailParam = "Y";
            
            if(rowData['STEP_TYPE'] == 'F') {
               url2 = '<c:url value="/bat/admin/adapter/adapterMan.view" />' + "?cmd=SUBFILE";
            } else if (rowData['STEP_TYPE'] == 'D') {
               url2 = '<c:url value="/bat/admin/adapter/adapterMan.view" />' + "?cmd=SUBDB";
            } else {
               alert("STEP_TYPE is invalid");
               return;
            }
            
				url2 = url2 + '&page='+'${param.page}';
            	url2 = url2 + '&returnUrl='+getReturnUrl();
            	url2 = url2 + '&menuId='+'${param.menuId}';
            	
            	url2 = url2 + '&adptrCd='+adptrCd;
            	url2 = url2 + '&intfIdSeq='+intfIdSeq;
            	url2 = url2 + '&workGrpCd='+workGrpCd;              	
            	url2 = url2 + '&intfId=' + "${param.intfId}";
               url2 = url2 + '&isDetailParam=' + isDetailParam;
               url2 = url2 + '&' + getSearchUrlForReturn();    
            	
				goNav(url2);
			},
			height : '200',
			autowidth : true,
			viewrecords : true
		});
		
      resizeJqGridWidth('grid', 'content_middle', '1000');  
		
		$('#gridSche').jqGrid({
			datatype : "json",
			mtype : 'POST',
			colNames : [
				'<%=localeMessage.getString("cron.schedId")%>',
			    '<%=localeMessage.getString("batSchedule.name")%>',
			    '<%=localeMessage.getString("common.startTime")%>',
			    '<%=localeMessage.getString("common.endTime")%>',
			    '<%=localeMessage.getString("batSchedule.interval")%>',
			    '<%=localeMessage.getString("batInterfaceMan.useYn")%>'
			],
			colModel : [
				{ name : 'BJOBMSGSCHEID'		, align : 'center' },
				{ name : 'THISMSGSCHEDESC'      , align : 'left'  , width : 200},
			    { name : 'SNDRCVSTARTHMS'      	, align : 'center', width : 80 },
			    { name : 'SNDRCVENDHMS' 		, align : 'center', width : 80 },
			    { name : 'DAYCYCLETIME' 		, align : 'center', width : 80 },
             { name : 'THISMSGUSEYN'       , align : 'center', width : 80, 
                formatter: (cellvalue, options, rowObject) => {
                   if (cellvalue == '1') {
                      return 'Y';
                   } else if (cellvalue == '0') {
                      return 'N';
                   } else {
                      return cellvalue;
                   }
                } 
             }
			],
			jsonReader : {
				root : "list",
				repeatitems : false
			},			
			onSelectRow: function(rowId,status){
				
			},
	        onSortCol : function() {
	        	return 'stop';	//정렬 방지
	        },
			ondblClickRow: function(rowId) {
				
			},
			height : '120',
			autowidth : true,
			viewrecords : true
		});
		
		resizeJqGridWidth('gridSche', 'content_middle', '1000');
		
	}
	
	function init(key, callback) {
		//$("input[name=intfId]").css({'background-color' : '#e5e5e5'});
		$("select[name=level4]").val("0").attr("selected","selected");  // 송신업데이트 여부 최초 사용안함
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
            new makeOptions("CODE","NAME").setObj($("select[name=workGrpCd]")).setNoValueInclude(true).setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				//$("select[name=workGrpCd]").searchable();
				setSearchable("workGrpCd");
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
         //selectAdapters();
         //setAdaptersToHTML();
			return;
      } else {
         $("#step_list").css('display', 'block');
         resizeJqGridWidth('grid', 'content_middle', '1000');
         $("#schedule_list").css('display', 'block');
         resizeJqGridWidth('gridSche', 'content_middle', '1000');
      }
		
		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				intfId : key
			},
			success : function(json) {
				var data = json;
				var detail = json.detail;

				$("select[name=workGrpCd]").val("${param.workGrpCd}".trim()).attr("selected","selected");
				$("select[name=workGrpCd]").attr("disabled", true);
				$("select[name=workGrpCd]").css({'background-color' : '#e5e5e5'});
				$("input[name=intfId]").attr("readonly", true);
				$("input[name=intfId]").css({'background-color' : '#e5e5e5'});
				$("select[name=batchType]").attr("readonly", true);
				$("select[name=batchType]").css({'background-color' : '#e5e5e5'});
				$("input,select").each(function(){
					var name = $(this).attr('name');
					if ( name != null && name != "workGrpCd") $(this).val(detail[name.toUpperCase()]);
				});
            
            $("#grid")[0].addJSONData(data);
            
            $("#btn_step_new_popup").show();
            
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
		$.ajax({
			url : url,
			type : "POST",
			dataType : "json",
			data : {
				cmd : 'DETAIL_INTF_SCHEDULE',
				intfId : key
			},
			success : function(json) {
				$("#gridSche")[0].addJSONData(json);
			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
   
   function selectAdapters() {
      
      $.ajax({
         type: "POST",
         url: url,
         dataType: "json",
         async: false,
         data: {
            cmd : 'LIST_NEW_ADAPTERS'
         },
         success: function(response) {
            
            sourceAdapters = response.sourceAdapters;
            targetAdapters = response.targetAdapters;
            
         },
         error: function(jqXHR, textStatus, errorThrown) {
            alert("ERROR: " + jqXHR.responseText);
            },
         beforeSend: function() {
            loadingModal.style.display = "flex";
         },
         complete: function() {
            loadingModal.style.display = "none";
         }
      });
   }
   
   function setAdaptersToHTML() {
      sourceAdapters.forEach(item => {
         $("#source_adapters").append($(document.createElement('option')).attr({ value: item.ADPTRCD }).text(item.OPTION_TEXT));
      });
      
      targetAdapters.forEach(item => {
         $("#target_adapters").append($(document.createElement('option')).attr({ value: item.ADPTRCD }).text(item.OPTION_TEXT));
      });
      
      $("#source_adapters").change(function() {
         let selected = sourceAdapters.filter(item => item.ADPTRCD == $(this).val())[0];
         adapterInformationSetting('s', selected);
         refreshBatchType();
      });
      
      $("#target_adapters").change(function() {
         let selected = targetAdapters.filter(item => item.ADPTRCD == $(this).val())[0];
         adapterInformationSetting('t', selected);
         refreshBatchType();
      });
      
      // initialize
      adapterInformationSetting('s', sourceAdapters[0]);
      adapterInformationSetting('t', targetAdapters[0]);
      refreshBatchType();
      
      $("#insert_new").css('display', 'block');
   }
   
   function adapterInformationSetting(where, selected) {
      $("#"+where+"_host" ).text(selected.HOST);
      $("#"+where+"_port" ).text(selected.PORT);
      $("#"+where+"_uid"    ).text(selected.CNTNID);
      $("#"+where+"_type" ).text(selected.TYPE);
      $("#"+where+"_useyn").text(selected.USEYN);
   }
   
   function refreshBatchType() {
      
      let selectedSrc = sourceAdapters.filter(item => item.ADPTRCD == $("#source_adapters").val())[0].USAGNM;
      let selectedTgt = targetAdapters.filter(item => item.ADPTRCD == $("#target_adapters").val())[0].USAGNM;
      let batchType = '';
      
      if (selectedSrc == 'AP')
         batchType += 'F';
      else if (selectedSrc == 'DB')
         batchType += 'D';
      
      if (selectedTgt == 'AP')
         batchType += 'F';
      else if (selectedTgt == 'DB')
         batchType += 'D';
      
      $("input[name=batchType]").val(batchType);
   }
   
	$(document).ready(function() {
		var reqCmd = "${param.reqCmd}";

		var returnUrl = "";
		if (reqCmd != "" && reqCmd == 'DETAIL') {
			returnUrl = '${param.returnUrl}';
			returnUrl = returnUrl + '?cmd='+reqCmd;
			returnUrl = returnUrl + '&page='+'${param.page}';
			returnUrl = returnUrl + '&menuId='+'${param.menuId}';
			//검색조건
           	returnUrl = returnUrl + '&returnUrl='+'${param.returnUrl}';
			returnUrl = returnUrl + '&workGrpCd='+'${param.workGrpCd}'; 
			returnUrl = returnUrl + '&bjobMsgScheID='+'${param.bjobMsgScheID}';
			returnUrl = returnUrl + '&' + getSearchUrlForReturn();			
		} else {
			returnUrl = getReturnUrlForReturn(); // LIST로 이동
		}

		var key = "${param.intfId}";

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
			
			if (isDetail) {
				if ( confirm( '<%=localeMessage.getString("common.checkModify")%>' ) != true ) return;
			} else {
				if ( confirm( '<%=localeMessage.getString("common.checkInsert")%>' ) != true ) return;
			}
			
			if ($("input[name=intfId]").val() == "") {
				alert("<%=localeMessage.getString("batInterfaceMan.alert1")%>");
				return;
			} else if ($("select[name=workGrpCd]").val() == "") {
				alert("<%=localeMessage.getString("batInterfaceMan.alert2")%>");
				return;
			} else if ($("input[name=intfName]").val() == "") {
				alert("<%=localeMessage.getString("batInterfaceMan.alert3")%>");
				return;
			}
			
		    var intfId = $("input[name=intfId]").val();
			var postData = $('#ajaxForm').serializeArray();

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
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(json) {
					alert("<%=localeMessage.getString("common.saveMsg")%>");
               goNav(returnUrl);
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
      
		$("#btn_delete").click(function() {
			
			if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;
			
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
					alert("<%=localeMessage.getString("common.deleteMsg")%>");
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
		
		$("#btn_pop_detail").click(function() {
			var adptrCd = $("input[name=sndAdptrCd]").val().trim();
			var adptrCdSeq = $("input[name=sndAdptrCdSeq]").val();
			var workGrpCd = $("select[name=workGrpCd]").val();
			var reqCmd = "${param.reqCmd}";
			
			if (adptrCd.length == 0 || adptrCdSeq.length == 0){
				alert("송신어댑터가 설정되지 않았습니다.");
				return;
			}
			
			var url2 = '<c:url value="/bat/admin/adapter/adapterMan.view" />';
			if ( adptrCd.substr(3,2) == 'DB'){
				url2 = url2 + "?cmd=SUBDB";
			}else{
				url2 = url2 + "?cmd=SUBFILE";
			}
			url2 = url2 + '&page='+'${param.page}';
            url2 = url2 + '&menuId='+'${param.menuId}';
			//key값
            url2 = url2 + '&adptrCd='+adptrCd;
            url2 = url2 + '&adptrCdSeq='+adptrCdSeq;
            url2 = url2 + '&workGrpCd='+workGrpCd;
            url2 = url2 + '&intfId=' + "${param.intfId}";
			url2 = url2 + '&returnUrl='+getReturnUrl();
     		url2 = url2 + '&' + getSearchUrlForReturn();
     		
    		if (reqCmd != "" && reqCmd == 'DETAIL') {
    			url2 = url2 + '&reqCmd='+reqCmd;
    			url2 = url2 + '&reqUrl='+'${param.returnUrl}';
    			url2 = url2 + '&bjobMsgScheID='+'${param.bjobMsgScheID}';
    		} 
     		
			goNav(url2);
		});
      
		$("#btn_download_sql").click(function() {
			
			let postData = {
				cmd: "LIST_DOWNLOAD_SQL",
				intfId: $("input[name=intfId]").val().trim()
			};

			$.ajax({
				type: "POST",
				url: url,
				data: postData,
				dataType: "json",
				success: function(response) {
					copyToClipBoard(response.sql);
				},
				error: function(e) {
					alert(e.responseText);
				}
			});
			
		});
		
		$("img[id=btn_clone_"+svrType+"]").click(function() {
			
			if ( confirm( "복사하시겠습니까?" ) != true ) return;
			
			var intfIdList = [];
			intfIdList.push($("input[name=intfId]").val().trim());
			
			var postData = $('#ajaxForm').serializeArray();
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
			});
			postData.push({
				name : "intfIdList",
				value : intfIdList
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
					if (args.error == "") {
	 					alert('<%=localeMessage.getString("common.croneMsg")%>');
					} else {
						if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
							alert("인터페이스가 이미 존재하여 복사되지 않었습니다.");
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
		
      $("#btn_step_new_popup").click(function() {
         
         if (sourceAdapters.length == 0) {
            selectAdapters();
         }
         
         $("#seq_pop").change(function() {
            resetPopAdaptersList();
         });
         
         resetPopAdaptersList();
         
         modal.style.display = "block"; //modal에서 기관코드 선택   
         
         $("#interfaceId_pop").val($("input[name=intfId]").val());
         $("#seq_pop").val(1);
         $("#stepType_pop").val('F');
         
      });
      
      $("#btn_step_new_create").click(function() {
         
         let url2 = '';
         
         let adptrCd = $("#adapters_pop").val();
         let intfId = $("#interfaceId_pop").val(); 
         let intfIdSeq = $("#seq_pop").val();
         
         var rows = $("#grid").jqGrid('getDataIDs');
         var allRowsData = [];
         for (var i = 0; i < rows.length; i++) {
             var rowData = $("#grid").jqGrid('getRowData', rows[i]);
             allRowsData.push(rowData);
         }
         
         if(allRowsData.filter(row => row.INTFIDSEQ == intfIdSeq).length > 0) {
            alert('이미 등록된 일련번호의 실행단계는 생성할 수 없습니다.');
            return;
         }
         
         let stepType = adptrCd.substr(4, 1);
         
         if(stepType == 'F' && intfIdSeq == '3') {
            alert('FILE 타입의 결과반영(송신업데이트)는 사용할 수 없습니다.');
            return;
         }
         
         if(stepType == 'F') {
            url2 = '<c:url value="/bat/admin/adapter/adapterMan.view" />' + "?cmd=SUBFILE";
         } else if (stepType == 'D') {
            url2 = '<c:url value="/bat/admin/adapter/adapterMan.view" />' + "?cmd=SUBDB";
         } else {
            alert("STEP_TYPE is invalid");
            return;
         }
         
         url2 = url2 + '&page='+'${param.page}';
           url2 = url2 + '&returnUrl='+getReturnUrl();
           url2 = url2 + '&menuId='+'${param.menuId}';
           
           url2 = url2 + '&adptrCd='+adptrCd;
           url2 = url2 + '&intfIdSeq='+intfIdSeq;
           url2 = url2 + '&intfId=' + intfId;
           url2 = url2 + '&' + getSearchUrlForReturn();    
           
         goNav(url2);
      });
      
      $("#btn_operate").click(function() {
         
         if ( confirm("실행 하시겠습니까?") != true ) {
            return;
         }
         
         let instanceName = prompt("전송 요청할 instance명: ");
         
         let batchType = $("select[name=batchType]").val();
         let fileName = '';
         
         if(batchType == 'FF' || batchType == 'FD') {
            fileName = prompt("전송 FILE명 : ");
         }
         
         let intfId = $('input[name=intfId]').val();
         
         let operData = {
            cmd : "LIST_REQUEST",
            intfId : intfId,
            batchType : batchType,
            fileName : fileName,
            instanceName : instanceName
         };
         
         $.ajax({
            type : "POST",
            url : url,
            data : operData,
            success : function(args) {
               if (args.message != null) {
                  alert("전송 작업을 실행 하였습니다.\r\n" + args.message);
               } else {
                  alert("전송 작업을 실행 하였습니다.");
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
      
		buttonControl(key);
		titleControl(key);
		
 		if(devSvr) {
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
		}
       
       $(window).on('resize.jqGrid', function () {
             jQuery("#grid").jqGrid( 'setGridWidth', $("#step_list").width());
          });
       
       $(window).on('resize.jqGrid', function () {
             jQuery("#gridSche").jqGrid( 'setGridWidth', $("#schedule_list").width());
          });
       
	});
   
   function resetPopAdaptersList() {
      
      $("#adapters_pop").html('');
      
      let batchType = $("select[name=batchType]").val();
      let seq = $("#seq_pop").val();
      
      let index = (parseInt(seq)+1) % 2;
      let adapterType = batchType.substr(index, index+1);
      let usagnm = adapterType == 'F' ? 'AP' : adapterType == 'D' ? 'DB' : '';
      
      let adapters = [];
      
      if (seq == 1) {
         adapters = sourceAdapters;
      } else if (seq == 2 || seq == 3) {
         adapters = targetAdapters;
      }
      
      if (seq == 1) {
         adapters
            .filter(item => item.USAGNM == usagnm && item.ADPTRCD.substr(7, 2) == 'IN')
            .forEach(item => $("#adapters_pop").append($(document.createElement('option')).attr({ value: item.ADPTRCD }).text(item.OPTION_TEXT)));
      } else if (seq == 2) {
         adapters
            .filter(item => item.USAGNM == usagnm && item.ADPTRCD.substr(7, 2) == 'OT')
            .forEach(item => $("#adapters_pop").append($(document.createElement('option')).attr({ value: item.ADPTRCD }).text(item.OPTION_TEXT)));
      } else if (seq == 3) {
         targetAdapters
            .filter(item => item.USAGNM == usagnm && item.ADPTRCD.substr(7, 2) == 'OT')
            .forEach(item => $("#adapters_pop").append($(document.createElement('option')).attr({ value: item.ADPTRCD }).text(item.OPTION_TEXT)));
      }
      
   }
   
	function popupAfter(arg) {
	    var args = null;
	    
	    if(arg == null || arg == undefined ) {//chrome
	    	args = this.dialogArguments;
	    	args.returnValue = this.returnValue;
	    } else {//ie
	    	args = arg;
	    }
	    
	    var result = args.returnValue;
		if( result.length == 2 ) {
			$("input[name=sndAdptrCd]").val(result[0]);
			$("input[name=sndAdptrCdSeq]").val(result[1]);
		}
	}
   
	function popupAfterForRcv(arg) {
	    var args = null;
	    
	    if(arg == null || arg == undefined ) {//chrome
	    	args = this.dialogArguments;
	    	args.returnValue = this.returnValue;
	    } else {//ie
	    	args = arg;
	    }
	    
	    // 수신어댑터 인터페이스ID 변경하여 인터페이스에 등록
	    var result = args.returnValue;
		var postData = $('#ajaxForm').serializeArray();
		postData.push({name:"cmd", value:"UPDATE_RCV_ADAPTER"});
		postData.push({name:"adptrKind", value:args['adptrKind']});
		postData.push({name:"rcvAdptrCd", value:result[0]});
		postData.push({name:"rcvAdptrCdSeq", value:result[1]});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert("<%=localeMessage.getString("batInterfaceMan.alert4")%>");
			},
			error : function(e) {
				alert(e.responseText);
			}
		});

 		var url2 = '<c:url value="/bat/admin/interface/interfaceMan.view" />' + "?cmd=LIST";
		url2 = url2 + '&page='+'${param.page}';
        url2 = url2 + '&menuId='+'${param.menuId}';

        goNav(url2);
	}
   
	function updateRcvAdptIntfId(rcvAdptrCd,rcvAdptrCdSeq,adptrKind,intfId) {

 		var postData = $('#ajaxForm').serializeArray();
 		postData.push({name:"cmd", value:"UPDATE_RCV_ADAPTER"});
		postData.push({name:"rcvAdptrCd", value:rcvAdptrCd});
		postData.push({name:"rcvAdptrCdSeq", value:rcvAdptrCdSeq});
		postData.push({name:"adptrKind", value:adptrKind});
 		postData = changeSerialize(postData, "intfId", intfId);
		
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert("<%=localeMessage.getString("batInterfaceMan.alert5")%>");
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
		
 		var url2 = '<c:url value="/bat/admin/interface/interfaceMan.view" />' + "?cmd=LIST";
		url2 = url2 + '&page='+'${param.page}';
        url2 = url2 + '&menuId='+'${param.menuId}';

        goNav(url2);
	}
   
	function changeSerialize(postData,name,value) {
		var found = false;
		for (i=0; i<postData.length && !found; i++) {
			if (postData[i].name == name) {
				postData[i].value = value;
				found = true;
			}
		}
		
		if (!found) {
			postData.push({
				name:name,
				value:value
			});
		}
		return postData;
	}
   
   function copyToClipBoard(text) {
      try {
         const textarea = document.createElement('textarea');
          textarea.value = text;
          document.body.appendChild(textarea);
          textarea.select();
          document.execCommand('copy');
          document.body.removeChild(textarea);
          alert('ClipBoard에 복사되었습니다.');
      } catch (err) {
         alert('ClipBoard 복사하지 못했습니다. 개발자도구 Console으로 확인하세요.');
         console.error(err);
         console.log(text);
		}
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
               <button type="button" class="cssbtn" id="btn_operate" level="W" status="DETAIL" style="display: none;" ><i class="material-icons">play_arrow</i><%=localeMessage.getString("button.operate")%></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button><!-- 수정 -->
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
            <div class="title"><%=localeMessage.getString("batInterfaceMan.title")%></div>
				
				<!-- detail -->
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
							<td style="width:35%;"><input type="text" name="intfId" style="display:inline-block; width:calc(100% - 25px);"/>
								<img id="btn_download_sql" src="<c:url value="/img/icon_download.png"/>" class="btn_img" level="W" status="DETAIL"/>
							</td>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.bzwkName")%></th>
							<td style="width:35%;">
								<div class="select-style" style="position: relative; width: 100%;">
									<select name="workGrpCd"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.ifName")%></th>
							<td><input type="text" name="intfName"></td>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.ifDesc")%></th>
							<td><input type="text" name="intfDesc"></td>
							
						</tr>
						<tr>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
							<td style="width:35%;">
								<div class="select-style">
                           <!--<input type="text" name="batchType" readonly="readonly"/>-->
									<select name="batchType">
										<option value="FF">FILE2FILE</option>										
										<option value="DD">DB2DB</option>
                              <option value="FD">FILE2DB</option>                              
                              <option value="DF">DB2FILE</option>
									</select>
								</div>		
							</td>
                     <th style="width:15%;">송신업데이트여부</th>
							<td style="width:35%;">
								<div class="select-style">
									<select name="level4">
										<option value="0"><%=localeMessage.getString("combo.usen")%></option>
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
									</select>
								</div>		
							</td>
						</tr>						
						<tr>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.eventCallYn")%></th>
							<td style="width:35%;">
								<div class="select-style">
									<select name="eventCallVal">
										<option value="0"><%=localeMessage.getString("combo.usen")%></option>
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
									</select>
								</div>		
							</td>
							<th style="width:15%;"><%=localeMessage.getString("batInterfaceMan.useYn")%></th>
							<td style="width:35%;">
								<div class="select-style">
									<select name="delYn">
										<option value="0"><%=localeMessage.getString("combo.usen")%></option>
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
									</select>
								</div>		
							</td>
						</tr>
					</table>
				</form>
				
            <!-- INSERT NEW SELECT ADAPTER -->
            <div id="insert_new" style="display: none; margin-bottom:15px; margin-top:15px;">
               <div style="margin-bottom: 15px;"><span style="font-size: 16px;">ADPT</span></div>
               <div style="display: flex; justify-content: space-between;">
                  <div style="width: 45%;">
                     <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
                        <tbody>
                           <tr>
                              <th style="width:25%;">SOURCE 어댑터</th>
                              <td colspan="4">
                                 <div class="select-style">
                                    <select id="source_adapters" name="source_adapters"></select>
                                 </div>
                              </td>
                           </tr>
                        </tbody>
                     </table>
                     <hr>
                     <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
                        <tbody>
                           <tr>
                              <td style="height: 50%;" colspan="5">
                           </tr>
                           <tr>
                              <th style="border-right: 1px solid #a3a9b1; width: 40%;">Host</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">Port</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">UserId</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">Type</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">UseYN</th>
                           </tr>
                           <tr>
                              <td id="s_host"  style="text-align: center;"></td>
                              <td id="s_port"  style="text-align: center;"></td>
                              <td id="s_uid"     style="text-align: center;"></td>
                              <td id="s_type"  style="text-align: center;"></td>
                              <td id="s_useyn" style="text-align: center;"></td>
                           </tr>
                        </tbody>
                     </table>
                  </div>
                  
                  <div style="width: 10%; display:flex; align-items: center;">
                     <div style="text-align: center;">
                        <img style="width: 90%;" src="<c:url value="/img/right_arrow.png"/>"/>
                     </div>
                  </div>
                  
                  <div style="width: 45%;">
                     <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
                        <tbody>
                           <tr>
                              <th style="width:25%;">TARGET 어댑터</th>
                              <td colspan="4">
                                 <div class="select-style">
                                    <select id="target_adapters" name="target_adapters"></select>
                                 </div>
                              </td>
                           </tr>
                        </tbody>
                     </table>
                     <hr>
                     <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
                        <tbody>
                           <tr>
                              <td style="height: 50%;" colspan="5">
                           </tr>
                           <tr>
                              <th style="border-right: 1px solid #a3a9b1; width: 40%;">Host</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">Port</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">UserId</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">Type</th>
                              <th style="border-right: 1px solid #a3a9b1; width: 15%;">UseYN</th>
                           </tr>
                           <tr>
                              <td id="t_host"  style="text-align: center;"></td>
                              <td id="t_port"  style="text-align: center;"></td>
                              <td id="t_uid"     style="text-align: center;"></td>
                              <td id="t_type"  style="text-align: center;"></td>
                              <td id="t_useyn" style="text-align: center;"></td>
                           </tr>
                        </tbody>
                     </table>
                  </div>
               </div>
               
				</div>
				
            <!-- Step List -->
            <div id="step_list" style="display: none; margin-top:15px; margin-bottom:15px;">
               <div style="display: flex; justify-content: space-between; margin-bottom:15px;">
                   <div><span style="font-size: 16px;"><%=localeMessage.getString("batInterfaceMan.stepList")%></span></div>
                  <div><button style="display: none;" type="button" class="cssbtn" id="btn_step_new_popup" level="W" status="DETAIL"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button></div>
               </div>
               <table id="grid" ></table>
				</div>
				
            <!-- Schedule(Trigger) List -->
            <div id="schedule_list" style="display: none; margin-top:15px; margin-bottom:15px;">
               <div style="display: flex; justify-content: space-between; margin-bottom:15px;">
                  <div><span style="font-size: 16px;"><%=localeMessage.getString("batSchedule.list")%></span></div>
                  <!-- <div><button style="display: none;" type="button" class="cssbtn" id="btn_sche_mapping" level="W" status="DETAIL"><i class="material-icons">add</i><%=localeMessage.getString("button.mapping")%></button></div> -->
               </div>
               <table id="gridSche"></table>
				</div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
      <div id="modal" class="modal">
      <div class="modal-content" style="margin-top: 150px;'">
         <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
            <form id="popForm">
            <tbody>
               <tr>
                  <th><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
                  <td>
                     <input id="interfaceId_pop" type="text" readonly="readonly">
                  </td>
                  <th><%=localeMessage.getString("batAdapterMan.seq")%></th>
                  <td>
                     <div class="select-style">
                        <select id="seq_pop">
                           <option value="1">1: SOURCE</option>
                           <option value="2">2: TARGET</option>
                           <option value="3">3: RESULTS_TO_SOURCE</option>
                        </select>
                     </div>
                  </td>
                  <th>어댑터</th>
                  <td>
                     <div class="select-style">
                        <select id="adapters_pop" name="adapters_pop"></select>
                     </div>
                  </td>
                  <th><%=localeMessage.getString("common.create")%></th>
                  <td align="center">
                     <button type="button" class="cssbtn" id="btn_step_new_create" level="W" status="DETAIL"><i class="material-icons">add</i><%=localeMessage.getString("common.create")%></button>
                  </td>
               </tr>
            </tbody>
            </form>
         </table>
      </div>
   </div>
   <div id="loadingModal" class="loadingModal">
      <div class="spinner"></div>
   </div>
	</body>
</html>