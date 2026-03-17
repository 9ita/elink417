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

    var url      = '<c:url value="/bat/admin/schedule/scheduleMan.json" />';
    var url_view = '<c:url value="/bat/admin/schedule/scheduleMan.view" />';
    
	var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
	var devSvr		= <%=SystemUtil.isDevServer()%>;
	var prdSvr		= <%=SystemUtil.isProdServer()%>;
	var stgSvr		= <%=SystemUtil.isStagingServer()%>;
	var svrType		= '';
    
	var isDetail = false;

	function unformatterFunction(cellvalue, options, rowObject) {
		return "";
	}

	function formatterFunction(cellvalue, options, rowObject) {
		var rowId = options["rowId"];
		return "<img id='btn_pop_delete' name='img_"+rowId+"' src=<c:url value='/img/btn_grid_delete.png' /> />";
	}
   
   function makeCronExp(){
      var sec = $("input[name=cronSec]").val();
      var min = $("input[name=cronMin]").val();
      var hour = $("input[name=cronHour]").val();
      var day = $("input[name=cronDay]").val();
      
      var cronExp = sec + " " + min+ " " +hour+ " " +day+ " * ?";
      $("input[name=cronexp]").val(cronExp);
   }

	function gridRendering() {
		$('#grid').jqGrid({
			datatype : "json",
			mtype : 'POST',
			colNames : [ '<%=localeMessage.getString("batAdapterMan.ifId")%>',
			             '<%=localeMessage.getString("batInterfaceMan.ifName")%>',
			             '삭제'],
			colModel : [ { name : 'INTFID'     , align : 'center'},
			             { name : 'INTFNAME'   , align : 'left'},
			             { name : 'DELETEYN'    , align : 'center', unformat : unformatterFunction, formatter : formatterFunction }],
			jsonReader : {
				repeatitems : false
			},
			loadComplete : function() {
			},
			ondblClickRow: function(rowId) {
				var rowData = $(this).getRowData(rowId); 
            	var intfId    = rowData['INTFID'];
				var workGrpCd = $("select[name=workGrpCd]").val();     
			
				var bjobMsgScheID = $("input[name=bjobMsgScheID]").val();            	
				var url2 = '<c:url value="/bat/admin/interface/interfaceMan.view" />' + "?cmd=DETAIL";
				url2 = url2 + '&reqCmd=DETAIL';
				url2 = url2 + '&page='+'${param.page}';
            	url2 = url2 + '&returnUrl='+getReturnUrl();
            	url2 = url2 + '&menuId='+'${param.menuId}';
				//key값
            	url2 = url2 + '&intfId='+intfId;
            	url2 = url2 + '&workGrpCd='+workGrpCd;
            	url2 = url2 + '&bjobMsgScheID='+bjobMsgScheID;
         		url2 = url2 + '&' + getSearchUrlForReturn();            	
				goNav(url2);
			},
			
			height : '200',
			autowidth : true,
			//autoheight : true,
			viewrecords : true
		});


		resizeJqGridWidth('grid', 'title', '1000');
	}
	function init(key, callback) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=workGrpCd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				//$("select[name=workGrpCd]").searchable();
				setSearchable('workGrpCd');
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
         scheKindChange($("select[name=scheKind]").val());
			return;
      }

		$.ajax({
			type : "POST",
			url : url,
			dataType : "json",
			data : {
				cmd : 'DETAIL',
				bjobMsgScheID : key
			},
			success : function(json) {
				var data = json;
				var detail = json.detail;
            
				$("select[name=workGrpCd]").val("${param.workGrpCd}".trim()).attr("selected","selected");
				$("select[name=workGrpCd]").attr("disabled",true);
				$("select[name=workGrpCd]").css({'background-color' : '#e5e5e5'});
				$("select[name=batchType]").attr("disabled",true);
				$("select[name=batchType]").css({'background-color' : '#e5e5e5'});
				$("select[name=scheKind]").attr("disabled",true);
				$("select[name=scheKind]").css({'background-color' : '#e5e5e5'});
				$("input[name=intfId]").css({'background-color' : '#e5e5e5'});
				$("select[name=adptrKind]").css({'background-color' : '#e5e5e5'});
				$("input,select").each(function(){
					var name = $(this).attr('name');
					//.toUpperCase();
					if ( name != null && name != "workGrpCd" )
						$(this).val(detail[name.toUpperCase()]);
				});
				$("#grid")[0].addJSONData(data);
				$("img[name*=img]").click(function() {
					var name = $(this).attr("name");
					var rowId = name.split("_")[1];
					$('#grid').jqGrid('delRowData', rowId);
				});
				
            scheKindChange(document.getElementById('scheKind'));
            
            var val = detail?.CRONEXP;
            
            if (val) {
               var cron = val.split(" ");
               
               $("input[name=cronSec]").val(cron[0]);
               $("input[name=cronMin]").val(cron[1]);
               $("input[name=cronHour]").val(cron[2]);
               $("input[name=cronDay]").val(cron[3]);
               $("input[name=cronMon]").val(cron[4]);
            }
            
            $("input[name=bjobMsgScheID]").attr("readonly",true);

			},
			error : function(e) {
				alert(e.responseText);
			}
		});

	}
	$(document).ready(function() {
		var returnUrl = getReturnUrlForReturn();
		var key = "${param.bjobMsgScheID}";

		$("input[name=sndrcvStartHMS]").val("0000");
		$("input[name=sndrcvEndHMS]").val("2359");
		$("input[name=dayCycleTime]").val("0001");
		$("input[name=sndrcvStartHMS]").inputmask("99:99",{'autoUnmask':true});
		$("input[name=sndrcvEndHMS]").inputmask("99:99",{'autoUnmask':true});
		$("input[name=dayCycleTime]").inputmask("99:99",{'autoUnmask':true});
		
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
			
			if ($("select[name=workGrpCd]").val() == "") {
				alert("업무구분명을 선택하세요");
				return;
			} else  if ($("input[name=thisMsgScheDesc]").val() == "") {
				alert("스케쥴명을 입력하세요");
				return;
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
               alert("저장 되었습니다.");
					goNav(returnUrl);//LIST로 이동
					//isDetail = true;
					//var key = json.adptrCd;
					//detail(key);
					//buttonControl(key);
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
					alert('<%=localeMessage.getString("common.deleteMsg")%>');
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
		    var workGrpCd = $("select[name=workGrpCd]").val();
			var batchType = $("select[name=batchType]").val();
			var url2 = url_view;
			url2 = url2 + "?cmd=SELECTINTERFACE";
			var args = new Object();
		    args['workGrpCd']  = workGrpCd;
		    args['batchType']  = batchType;

         var ret = showModal(url2,args,1050,800, function(arg){
				var args = null;
			    if(arg == null || arg == undefined ) {//chrome
			        args = this.dialogArguments;
			        args.returnValue = this.returnValue;
			    } else {//ie
			        args = arg;
			    }
			    
			    if( !args || !args.returnValue ) return;
			    
			    var ret = args.returnValue;
			    
				if(ret == undefined) return;
				$("select[name=workGrpCd]").val(ret[0]);
				$("select[name=batchType]").val(ret[1]);
				batchType = $("select[name=batchType]").val();
				for ( var i=2; i<ret.length;i++){
					var data = new Object();
					data["INTFID"]   = ret[i++];
					data["INTFNAME"] = ret[i];
					
					var exist = false;
					var griddata = $("#grid").getRowData();
					for ( var j = 0; j < griddata.length; j++) {
						if (griddata[j]['INTFID'] == data["INTFID"]) {
							exist = true;
							break;
						}
					}
					
					if ( exist )
						continue;
					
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
					$("img[name=img_" + rowid + "]").click(function() {
						var name = $(this).attr("name");
						var rowId = name.split("_")[1];
						$('#grid').jqGrid('delRowData', rowId);
					});
				}
			});
			
		});

		$("#btn_download_sql").click(function() {
			
			if ( confirm( "입력쿼리를 다운로드하시겠습니까?" ) != true ) return;
			
			var postData = $('#ajaxForm').serializeArray();
			var fileName = "SCHEDULE_INPUT_QUERY.sql";			

			var bjobMsgScheIDList = [];
			bjobMsgScheIDList.push($("input[name=bjobMsgScheID]").val().trim());
			
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
			});
			postData.push({
				name : "bjobMsgScheIDList",
				value : bjobMsgScheIDList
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
					
					alert("스케쥴 입력 SQL문이 다운로드되었습니다.")
				},
				error : function(e) {
					alert(e.responseText);
				}
			});
		});
      
      $("#btn_cron_validation").click(function() {
         
         $.ajax({
            type : "POST",
            url : url,
            data : {
               cmd: 'DETAIL_CRON_VALIDATION',
               cronexp: $('[name=cronexp]').val()
            },
            success : function(args) {
               
               alert(args.message);
               
            },
            error : function(e) {
               alert(e.responseText);
            }
         });
         
      });
      
      $("input[name^=cron]").keyup(function(){
         var name = $(this).attr('name');
         if(name == "cronExp")   return;
         
         makeCronExp();
      });
      
		$("img[id=btn_clone_"+svrType+"]").click(function() {
			
			if ( confirm( "복사하시겠습니까?" ) != true ) return;
			
			var bjobMsgScheIDList = [];
			bjobMsgScheIDList.push($("input[name=bjobMsgScheID]").val().trim());
			
			var postData = $('#ajaxForm').serializeArray();
			postData.push({
				name : "cmd",
				value : "LIST_DOWNLOAD_SQL"
			});
			postData.push({
				name : "bjobMsgScheIDList",
				value : bjobMsgScheIDList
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
							alert("스케쥴이 이미 존재하여 복사되지 않었습니다.");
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
	});
   
   function scheKindChange(select) {
      
      if($(select).val() == 'C') {
         $("#cronInputRows").show();
         $("#dailyInputRows").hide();
      } else {
         $("#dailyInputRows").show();
         $("#cronInputRows").hide();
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
			<div class="content_middle" id="title">
				<div class="search_wrap">
<%-- 					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" status="DETAIL"/>				 --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i><%=localeMessage.getString("button.modify")%></button>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
				<div class="title"><%=localeMessage.getString("batSchedule.title")%></div>						
				<!-- detail -->
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<tr>
							<th><%=localeMessage.getString("cron.schedId")%></th>
                     <td style="width:30%;">
                        <input type="text" name="bjobMsgScheID" style="display:inline-block; width:calc(100% - 25px);"/>
                        <!-- <img id="btn_download_sql" src="<c:url value="/img/icon_download.png"/>" class="btn_img" level="W" status="DETAIL"/> -->
							</td>
                     <th><%=localeMessage.getString("batSchedule.name")%></th><td><input type="text" name="thisMsgScheDesc"></td>
<%--                      <th><%=localeMessage.getString("eaiMsg.bizCode")%></th>
							<td style="width:30%;">
								<div class="select-style" style="position: relative; width: 100%;">
									<select name="workGrpCd" ></select>
								</div>
                     </td> --%>
						</tr>
                  <tr>
							<th><%=localeMessage.getString("batSchedule.type")%></th>
							<td style="width:30%;">
								<div class="select-style">
                           <select id="scheKind" name="scheKind" onchange="scheKindChange(this)">
                              <option value="D">Daily</option>
                              <option value="C">CRON</option>
									</select>
								</div><!-- end.select-style -->			
							</td>
							<th><%=localeMessage.getString("batInterfaceMan.useYn")%></th>
							<td style="width:30%;">
								<div class="select-style">
                           <select name="thisMsgUseYn">
										<option value="1"><%=localeMessage.getString("combo.usey")%></option>
										<option value="0"><%=localeMessage.getString("combo.usen")%></option>
									</select>
								</div><!-- end.select-style -->		
							</td>
						</tr>
                  <%--<tr>
                      <th><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
                     <td style="width:30%;">
                        <div class="select-style">
                           <select name="batchType" >
                              <option value="FF">FILE2FILE</option>                              
                              <option value="DD">DB2DB</option>                              
                           </select>
                        </div><!-- end.select-style -->         
                     </td> 
                  </tr>--%>
               </table>
               
               <table class="table_row" cellspacing="0">
                  <tr id="dailyInputRows" style="display: none;">
                     <th><%=localeMessage.getString("common.startTime")%></th><td><input type="text" name="sndrcvStartHMS"></td>
                     <th><%=localeMessage.getString("common.endTime")%></th><td><input type="text" name="sndrcvEndHMS"></td>
                     <th><%=localeMessage.getString("batSchedule.interval")%></th><td><input type="text" name="dayCycleTime"></td>
                  </tr>
                  <!-- 
                  <tr id="cronInputRows" style="display: none;">
                     <th>CRON</th><td colspan="4"><input type="text" name="cronexp"></td>
                     <td style="width: 15%;"><button type="button" class="cssbtn" id="btn_cron_validation" level="W" status="DETAIL,NEW"><i class="material-icons">save</i> CRON VALIDATION</button></td>
                  </tr>
                   -->
               </table>
               
               <table class="table_row" cellspacing="0" id="cronInputRows" style="display: none;">
                  <tr>
                     <th rowspan="2"><%= localeMessage.getString("scheduler.cron") %></th>
                     <td style="border-bottom:1px solid #ebebec;"><input style="display:inline-block; width:calc(100% - 150px);" type="text" name="cronexp" /><button type="button" class="cssbtn" id="btn_cron_validation" level="W" status="DETAIL,NEW"><i class="material-icons">save</i> CRON VALIDATION</button></td>
                  </tr>
                  <tr>
                     <td>   
                        <input type="text" name="cronMon" style="width:25px" /> <%= localeMessage.getString("common.month") %>, 
                        <input type="text" name="cronDay" style="width:25px" /> <%= localeMessage.getString("common.day") %>, 
                        <input type="text" name="cronHour" style="width:25px"/> <%= localeMessage.getString("common.time") %>, 
                        <input type="text" name="cronMin" style="width:25px" /> <%= localeMessage.getString("common.min") %>, 
                        <input type="text" name="cronSec" style="width:25px" /> <%= localeMessage.getString("common.sec") %>
                        <span style="display:inline-block; margin-left:20px; color:red;"><%= localeMessage.getString("scheduler.cronDesc") %></span>
                     </td>
                  </tr>
					</table>
               
				</form>
				
				<div style="margin-bottom:15px; text-align:right;">
					<%-- <img id="btn_pop_input"	src="<c:url value="/img/btn_pop_input.png"/>" level="W" status="DETAIL,NEW"  class="btn_img" /> --%> 
               <button type="button" class="cssbtn" id="btn_pop_input" level="W" status="DETAIL,NEW"><i class="material-icons">add</i> 입력</button>
				</div>
				
				<table id="grid" ></table>
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>