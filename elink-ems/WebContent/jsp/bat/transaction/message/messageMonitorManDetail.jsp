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

<script language="javascript">

	var url      = '<c:url value="/bat/transaction/message/messageMonitorMan.json" />';
	var url_view = '<c:url value="/bat/transaction/message/messageMonitorMan.view" />';
   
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
   
   function errorMsgFormat(cellValue) {
      if(cellValue.includes("\n") || cellValue.includes("\r")) {
         return cellValue.replaceAll("\n", "").replaceAll("\r", ""); 
      } else {
         return cellValue;
      }
   }
   
   function dynamicLogColNamesByBatchType() {
		
      let arr = [];
      
      arr.push('<%=localeMessage.getString("batMonitor.status")%>'   );
      arr.push('<%=localeMessage.getString("batInterfaceMan.popSndRecvDiv")%>');
      arr.push('<%=localeMessage.getString("batAdapterMan.adptCd")%>'   );
      arr.push('<%=localeMessage.getString("batAdapterMan.seq")%>'   );
      arr.push('<%=localeMessage.getString("common.startTime")%>'     );
      arr.push('<%=localeMessage.getString("common.endTime")%>'       );
      
      if ($("[name=batchType]").val().includes('F')) {
         arr.push('<%=localeMessage.getString("batMonitor.targetFile")%>');
         arr.push('<%=localeMessage.getString("batMonitor.sendFile")%>'  );
         arr.push('<%=localeMessage.getString("batMonitor.fileSize")%>'  );
      }
      
      if ($("[name=batchType]").val().includes('D')) {
         arr.push('<%=localeMessage.getString("batMonitor.batCnt")%>'    );
         arr.push('<%=localeMessage.getString("batMonitor.compCnt")%>'   );
      }
      
      arr.push('<%=localeMessage.getString("tranManDtPop.errMsg")%>'  );
      
      return arr;
   }
   
   function dynamicLogColModelByBatchType() {
      
      let arr = [];
      
      arr.push(   { name : 'TRANSSTATUSCD'  , align : 'center', width: 80,
                  formatter: function (cellvalue) {
                     if ( cellvalue == 'S' ) {
                        return '<span style="color:green"><%=localeMessage.getString("batMonitor.sending")%></span>';
                     } else if ( cellvalue == 'C' ) {
                              return '<span style="color:blue"><%=localeMessage.getString("batMonitor.success")%></span>';
                           } else if ( cellvalue == 'F' ) {
                              return '<span style="color:red"><%=localeMessage.getString("batMonitor.error")%></span>';
                           } else {
                            return cellvalue;
                           }
                  }
               });
      arr.push(   { name : 'SNDRCVKIND'  , align : 'center', width:'60',
                    formatter: function (cellvalue) {
                           if ( cellvalue == '1' ) {
                              return '<%=localeMessage.getString("batAdapterMan.send")%>';
                           } else if ( cellvalue == '2' ) {
                              return '<%=localeMessage.getString("batAdapterMan.recv")%>';
                           } else {
                            return cellvalue;
                           }
                     }
                   });
      arr.push({ name : 'ADPTRCD'           , align : 'center', width: 80});
      arr.push({ name : 'INTFIDSEQ'           , align : 'center', width: 60});
      arr.push({ name : 'TRSMTSTARTHMS'       , align : 'center', width: 120 , formatter: timeStampFormat });
      arr.push({ name : 'TRSMTENDHMS'         , align : 'center', width: 120 , formatter: timeStampFormat });
      
      if ($("[name=batchType]").val().includes('F')) {
         arr.push({ name : 'RMTTRSMTFULLNAME'   , align : 'left'  , width: 250});
         arr.push({ name : 'EAITRSMTFULLNAME'   , align : 'left'  , width: 250});
         arr.push({ name : 'FILETRSMTSIZECTNT'   , align : 'right' , width: 50});
		}
      
      if ($("[name=batchType]").val().includes('D')) {
         arr.push({ name : 'ORGCNT'             , align : 'right' , width: 40, formatter:'integer'});
         arr.push({ name : 'INSERTCNT'          , align : 'right' , width: 40, formatter:'integer'});
      }
      
      arr.push({ name : 'ERRMSGCD'         , align : 'left'  , formatter : errorMsgFormat });
      
      return arr;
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
              return 'stop';   //정렬 방지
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
               url2 = url2 + '&intfId=' + $("input[name=intfId]").val();
               url2 = url2 + '&workGrpCd='+workGrpCd;
            	url2 = url2 + '&bjobDmndMsgID=' + "${param.bjobDmndMsgID}";
               url2 = url2 + '&isDetailParam=' + isDetailParam;
               url2 = url2 + '&'+getSearchUrl();
               url2 = url2 + '&' + getSearchUrlForReturn();    
               
				goNav(url2);
			},
			height : '100',
			autowidth : true,
			viewrecords : true
		});
      
      resizeJqGridWidth('grid', 'content_middle', '1000');
      
      let logColNames = dynamicLogColNamesByBatchType();
      let logColModel = dynamicLogColModelByBatchType();
      
      $('#gridLog').jqGrid({
			datatype : "json",
			mtype : 'POST',
         colNames : logColNames,
         colModel : logColModel,
			jsonReader : {
            root : "stepLogList",
				repeatitems : false
			},
			loadComplete : function() {
			},
			height : '100',
			autowidth : true,
			viewrecords : true
		});

      resizeJqGridWidth('gridLog', 'content_middle', '1000');
	}
   
	function init(key, callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				/* new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=workGrpCd]")).setData(json.bizList).setFormat(codeNameOptionFormat).rendering(); */
				//new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				//$("select[name=workGrpCd]").searchable();
				//setSearchable('searchEaiBzwkDstcd');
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

		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				bjobDmndMsgID : key
			},
			success : function(json) {
				var data = json;
				var detail = json.detail;
				$("input,select").each(function(){
					var name = $(this).attr('name');
					if ( name != null )
						$(this).val(detail[name.toUpperCase()]);
				});
				var batchType = $("select[name=batchType]").val();

				if (batchType == 'DD' || batchType == 'DN'){
					$("#formFile").hide();
					$("#formFilelog").hide();
				} else if (batchType == 'DF' || batchType == 'FD') {
					
				} else if (batchType == 'FF'){
					$("#formDB").hide();
					$("#formDBlog").hide();
				}
            
            gridRendering();
            
            $("#grid")[0].addJSONData(data);
            $("#gridLog")[0].addJSONData(data);

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
   
	$(document).ready(function() {
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.bjobDmndMsgID}";

		$("input[name*=Date][name!=checkBaseDate]").inputmask("9999-99-99 99:99:99.999",{'autoUnmask':false});
		$("input[name*=Cnt]").inputmask('decimal',{groupSeparator:',',digits:0,autoGroup:true,prefix:'',rightAlign:false,autoUnmask:true,removeMaskOnSubmit:true});
		$("input").each(function(){
			$(this).attr("readonly",true);
		});
		$("select").each(function(){
			$(this).attr("disabled",true);
			$(this).css({'background-color' : '#ffffff'});
		});
		
		init(key, detail);

		$("#btn_interrupt").click(function() {
			if (confirm("중지 하시겠습니까?") != true) {
				return;
			}

			var postData = $('#ajaxForm').serializeArray();
			postData.push({
				name : "cmd",
				value : "LIST_INTERRUPT"
			});
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(args) {
					if (args.message != null) {
						alert("중지 작업을 실행 하였습니다.\r\n" + args.message);
					} else {
						alert("중지 작업을 실행 하였습니다.");
					}
					goNav(returnUrl);//LIST로 이동
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});

		$("#btn_operate").click(function() {
			if ( confirm( //"* FEP 서버           : "+ serverName +"\n"+
					//"* 업무구분           : "+ processName + "\n"+
					//"* 대외기관           : "+ organName +"\n"+
					//"* FEP IP:Port        : "+ localIpPort + "\n"+
					"재전송 하시겠습니까?") != true ){
				return;
			}

			var postData = $('#ajaxForm').serializeArray();
			postData.push({
				name : "cmd",
				value : "LIST_REQUEST"
			});
			$.ajax({
				type : "POST",
				url : url,
				data : postData,
				success : function(args) {
					if (args.message != null) {
						alert("재전송 작업을 실행 하였습니다.\r\n" + args.message);
					} else {
						alert("재전송 작업을 실행 하였습니다.");
					}
					goNav(returnUrl);//LIST로 이동
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});

		$("#btn_previous").click(function() {
			returnUrl = returnUrl+"&parentReturnUrl="+'${param.parentReturnUrl}';
			goNav(returnUrl);//LIST로 이동
		});

 		buttonControl();
 		
       $(window).on('resize.jqGrid', function () {
             jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());
          });
       
       $(window).on('resize.jqGrid', function () {
             jQuery("#gridLog").jqGrid( 'setGridWidth', $("#content_middle").width());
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
					<button type="button" class="cssbtn" id="btn_interrupt" level="W" status="DETAIL" style="display: none;" ><i class="material-icons">stop</i>중지</button>
               		<button type="button" class="cssbtn" id="btn_operate" level="W" status="DETAIL" style="display: none;" ><i class="material-icons">play_arrow</i><%=localeMessage.getString("button.re_operate")%></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
            <div class="title">인터페이스 실행 로그 상세</div>
						
				<form id="ajaxForm">
					<table id="detail" class="table_row"  cellspacing="0"  >
						<tr>
						<!-- <div style="position: right; height: 50px;"> -->
						<div style="position: right;">
							<!-- <th style="width:10px;">업무구분명</th> -->
							<th><%=localeMessage.getString("eaiMsg.bizCodeName")%></th>
							<td ><input type="text" name="workGrpCd"/></td>
							<th><%=localeMessage.getString("batMonitor.mgsId")%></th>
							<td ><input type="text" name="bjobDmndMsgID"/></td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
							<td >
								<div class="select-style">
								<select name="batchType">
									<option value="FF">FILE2FILE</option>
									<option value="DD">DB2DB</option>
                           			<option value="FD">FILE2DB</option>
                           			<option value="DF">DB2FILE</option>
									<option value="DN">DB2DB-대용량</option>
								</select>								
								</div>
							</td>
							<th><%=localeMessage.getString("batMonitor.msgReqTime")%></th>
							<td ><input type="text" name="msgRegDate"/></td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batMonitor.status")%></th>
							<td >
								<div class="select-style">
								<select name="ErrYn">
									<option value="1"><%=localeMessage.getString("batMonitor.error")%></option>
									<option value="2"><%=localeMessage.getString("batMonitor.suspended")%></option>
									<option value="C"><%=localeMessage.getString("batMonitor.success")%></option>
									<option value="N"><%=localeMessage.getString("batMonitor.sending")%></option>
								</select>
								</div>
							</td>
							<th><%=localeMessage.getString("batMonitor.startType")%></th>
							<td >
								<div class="select-style">
								<select name="ScheKind">
									<option value="T">Timer</option>
									<option value="F">Polling</option>
									<option value="E">Event</option>
									<option value="U">화면조작</option>
								</select> 
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batInterfaceMan.ifId")%></th><td><input type="text" name="intfId"/></td>
							<th><%=localeMessage.getString("batInterfaceMan.ifName")%></th><td><input type="text" name="intfName"/></td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batMonitor.batCnt")%></th><td><input type="text" name="sndLineCnt"/> </td>
							<th><%=localeMessage.getString("batMonitor.compCnt")%></th><td><input type="text" name="rcvLineCnt"/> </td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batMonitor.chkCnt")%></th><td><input type="text" name="checkRowCnt"/> </td>
							<th><%=localeMessage.getString("batMonitor.paramFile")%></th><td><input type="text" name="checkParam"/> </td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batMonitor.sendingStart")%></th><td><input type="text" name="sndStartDate"/> </td>
							<th><%=localeMessage.getString("batMonitor.sendingEnd")%></th><td><input type="text" name="sndEndDate"/> </td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("batMonitor.recvingStart")%></th><td><input type="text" name="rcvStartDate"/> </td>
							<th><%=localeMessage.getString("batMonitor.recvingEnd")%></th><td><input type="text" name="rcvEndDate"/> </td>
						</tr>												
						<tr>
							<th><%=localeMessage.getString("batch.server")%></th><td colspan="3"><input type="text" name="eaiSevrInstncName"/> </td>
						</tr>												
					</table>
					</form>
               <div class="title" style="margin-top: 10px;">실행단계 목록</div>
               <table id="grid"></table>
               <div class="title" style="margin-top: 10px;">로그 목록</div>
               <table id="gridLog"></table>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>