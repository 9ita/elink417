<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring"%>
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
var isDetail=false;

var devSvr		= <%=SystemUtil.isDevServer()%>;

function isValid(){
	if($('input[name=cronExp]').val() == ""){
		alert("<%= localeMessage.getString("scheduler.checkRequired1") %>");
		return false;
	}else if($('input[name=jobClassName]').val() == ""){
		alert("<%= localeMessage.getString("scheduler.checkRequired2") %>");
		return false;
	}else if($('input[name=adptrName]').val() == ""){
		alert("<%= localeMessage.getString("combo.checkRequiredUsed") %>");
		return false;
	}else if($("select[name=useYn]").val() != "Y"){
		if($("select[name=chkStatus]").val() == "Y"){
			$("select[name=chkStatus]").val("N");
		}
	}

   if(!$('select[name=instanceName]').val()) {
      alert("ERROR: 인스턴스명을 확인해주십시오.");
      return false;
   }
	
	var r = $("input[name^=cron]").each(function(){
		var val = $(this).val();
		
		if(val =="")
			return false;
	});
	if( r == false) return false;
	return true;
}
function isValidGrid(){
	if($('input[name=addDataKey]').val() == ""){
		alert("<%= localeMessage.getString("scheduler.checkRequired3") %>");
		return false;
	}else if($('input[name=addDataValue]').val() == ""){
		alert("<%= localeMessage.getString("scheduler.checkRequired4") %>");
		return false;
	}
	//중복체크
	var data = $("#grid").getRowData();
	for ( var i = 0; i < data.length; i++) {
		if (data[i]['DATAKEY'] == $('input[name=addDataKey]').val() ){
			alert("<%= localeMessage.getString("scheduler.checkRequired5") %>");
		    return false;
		}
	}
	
	return true;
}

function makeCronExp(){
	var sec = $("input[name=cronSec]").val();
	var min = $("input[name=cronMin]").val();
	var hour = $("input[name=cronHour]").val();
	var day = $("input[name=cronDay]").val();
	
	var cronExp = sec + " " + min+ " " +hour+ " " +day+ " * ?";
	$("input[name=cronExp]").val(cronExp);
	

}


function unformatterFunction(cellvalue, options, rowObject){
	return "";
}

function formatterFunction(cellvalue, options, rowObject){
	var rowId = options["rowId"];
	var dataKey    = options["colModel"]["DATAKEY"];
	var dataValue  = options["colModel"]["DATAVALUE"];
	return "<img id='btn_pop_delete' name='img_"+rowId+"' src='<c:url value="/images/bt/pop_delete.gif"/>' />";
}

function gridRendering(){
	$('#grid').jqGrid({
		datatype:"local",
		loadonce: true,
		rowNum: 1000,
		colNames:['<%= localeMessage.getString("scheduler.job") %>',
                  'DATA KEY',
                  'DATA VALUE',
                  'DELETE YN'
                  ],
		colModel:[
				{ name : 'JOBNAME'   , align:'left' ,width:'30%' },
				{ name : 'DATAKEY'   , align:'left' ,width:'30%' },
				{ name : 'DATAVALUE' , align:'left' ,width:'30%' },
				{ name : 'DELETEYN'  , align:'left' ,width:'10%' ,unformat: unformatterFunction, formatter: formatterFunction}
				],
        jsonReader: {
             repeatitems:false
        },	   
        loadComplete : function () {

        },
        onSortCol : function(){
        	return 'stop';	//정렬 방지
        },
        loadError: function (jqXHR, textStatus, errorThrown) {
        	
        	var location ='<%=request.getContextPath()%>/';
        	comloadError(jqXHR, textStatus, errorThrown ,location);
        	
    	},        
	    height: '200',
		autowidth: true,
		viewrecords: true
	});
	
	
	resizeJqGridWidth('grid','title','1000');	
}
function init(url,key,callback){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=useYn]")).setData(json.useYnTypeRows).setFormat(codeName3OptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=instanceName]")).setData(json.instanceList).rendering();
			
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
	if (!isDetail){
		return;
	} else {
		$("#btn_operate").show();
	}
	
	//if (devSvr){
	//	$("#btn_clone").show();
	//}
	$("#btn_clone").hide();
	
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL'
		    , jobName : key
		    },
		success:function(json){
			var data = json;
			var detail = json;
			//adapterType
			$("input[name=jobName]").attr('readonly',true);
			$("input[name=jobName]").val(detail['JOBNAME']);
			$("input[name=jobDesc]").val(detail['JOBDESC']);
			$("input[name=cronExp]").val(detail['CRONEXP']);
			$("input[name=jobClassName]").val(detail['JOBCLASSNAME']);
			$("select[name=useYn]").val(detail['USEYN']);
			$("select[name=instanceName]").val(detail['INSTANCENAME']);
			$("select[name=chkStatus]").val(detail['CHKSTATUS']);
			if($("input[name=cronExp]").val() != ""){
				var val = $("input[name=cronExp]").val();
				var cron = val.split(" ");
				
				$("input[name=cronSec]").val(cron[0]);
				$("input[name=cronMin]").val(cron[1]);
				$("input[name=cronHour]").val(cron[2]);
				$("input[name=cronDay]").val(cron[3]);
				$("input[name=cronMon]").val(cron[4]);
				
			}

         if(json.DEFAULT) {
            if(json.DEFAULT.ONMEMORY == 'false') {
               $("#deft_onMemory").text(json.DEFAULT.ONMEMORY);
            } else if(json.DEFAULT.ONMEMORY == 'true') {
               $("#deft_onMemory").text(json.DEFAULT.ONMEMORY);
               $("#deft_previous").text(json.DEFAULT.PREVIOUSFIRETIME);
               $("#deft_next").text(json.DEFAULT.NEXTFIRETIME);
               $("#deft_concurruntExecution").text(json.DEFAULT.ISCONCURRENTEXCEPTIONDISALLOWED);
               $("#deft_persistJobData").text(json.DEFAULT.ISPERSISTJOBDATAAFTEREXECUTION);
               $("#deft_durable").text(json.DEFAULT.ISDURABLE);
            }
         }

         if(json.CLUSTERED) {
            if(json.CLUSTERED.ONMEMORY == 'false') {
               $("#clus_onMemory").text(json.CLUSTERED.ONMEMORY);
            } else if(json.CLUSTERED.ONMEMORY == 'true') {
               $("#clus_onMemory").text(json.CLUSTERED.ONMEMORY);
               $("#clus_previous").text(json.CLUSTERED.PREVIOUSFIRETIME);
               $("#clus_next").text(json.CLUSTERED.NEXTFIRETIME);
               $("#clus_concurruntExecution").text(json.CLUSTERED.ISCONCURRENTEXCEPTIONDISALLOWED);
               $("#clus_persistJobData").text(json.CLUSTERED.ISPERSISTJOBDATAAFTEREXECUTION);
               $("#clus_durable").text(json.CLUSTERED.ISDURABLE);
            }
         }
			
			//jobItem 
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
$(document).ready(function() {	
	
	var returnUrl = getReturnUrlForReturn();
	var url ='<c:url value="/common/scheduler/schedulerMan.json" />';
	var key ="${param.jobName}";
	
	if (key != "" && key !="null"){
		isDetail = true;
	}	
	
	gridRendering();

	init(url,key,detail);
	

	$("#btn_modify").click(function(){
		
		if (confirm("<%= localeMessage.getString("common.checkModify")%>") != true)
			return;
		
		if (!isValid())return;
	
	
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
				alert("<%= localeMessage.getString("common.saveMsg") %>");
				goNav(returnUrl);//LIST로 이동
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	$("#btn_delete").click(function(){
		if(confirm("<%= localeMessage.getString("common.confirmMsg")%>")){  
			var postData = $('#ajaxForm').serializeArray();
			postData.push({ name: "cmd" , value:"DELETE"});
			$.ajax({
				type : "POST",
				url:url,
				data:postData,
				success:function(args){
					alert("<%= localeMessage.getString("common.deleteMsg") %>");
					goNav(returnUrl);//LIST로 이동
	
				},
				error:function(e){
					alert(e.responseText);
				}
			});
		 }else{
			return false;
		 }
	});	
	$("#btn_previous").click(function(){
		goNav(returnUrl);//LIST로 이동
	});
	$("#btn_pop_input").click(function(){
		if (!isValidGrid()){
			return;
		}
	
		var data = new Object();
		data["JOBNAME"]=$("input[name=jobName]").val(); 
		data["DATAKEY"]=$("input[name=addDataKey]").val(); 
		data["DATAVALUE"]=$("input[name=addDataValue]").val(); 
	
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
	
	$("input[name^=cron]").keyup(function(){
		var name = $(this).attr('name');
		if(name == "cronExp")	return;
		
		makeCronExp();
		
	
	});
	$("select[name=useYn]").change(function(){
		var val = $(this).val();
		if(val == "N"){
			$("select[name=chkStatus]").val("N");
		}
	});
	
	
	//스테이징 복사
	$("#btn_clone").click(function(){
		
		var postData = $('#ajaxForm').serializeArray();
		
		if(confirm("스테이징으로 복사 하시겠습니까?")){  
			
			var data     = $("#grid").getRowData();
			var gridData = new Array();
			for (var i = 0; i <data.length; i++) {
				gridData.push(data[i]);
			}
			
			postData.push({ name: "cmd" , value:"CLONETOSTG"});
			postData.push({ name: "gridData" , value:JSON.stringify(gridData)});
			$.ajax({
				type : "POST",
				url : url,
				dataType : "json",
				data : postData,
				success : function(json) {
					alert(json.message);
				},
				error : function(e) {
					alert(JSON.parse(e.responseText).errorMsg);
				}
			});
		}else{
			return false;
		}
	});

	$("#btn_operate").click(function() {
		if(!confirm('지금 즉시실행 하시겠습니까?')) {
			return;
		}

		$.ajax({

			url : url,
			type : "POST",
			data : {
				cmd : 'TRANSACTION_RUN',
				jobName : key
			},
			dataType : "json",
			success : function (response)  {
				console.log(response);
			},
			error : function (e) {
				alert(e.responseText);
			}
		});
	});

	buttonControl(isDetail);
	titleControl(isDetail);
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
					<button type="button" class="cssbtn" id="btn_operate" level="W" status="DETAIL" style="display: none;"><i class="material-icons">play_arrow</i> 실행</button>
					<button type="button" class="cssbtn" id="btn_clone" level="W"><i class="material-icons">file_copy</i> <%= localeMessage.getString("button.clone") %></button>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i> <%= localeMessage.getString("button.delete") %></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i> <%= localeMessage.getString("button.modify") %></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %></button>
<%-- 					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone"  level="W" style="display: none;height:32px;"/> --%>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/> --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/>	 --%>
				</div>
				<div class="title"><%= localeMessage.getString("schedulerDetail.title") %></div>	
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<!-- 공통-->
						<tr>
							<th style="width:12%; min-width:120px;"><%= localeMessage.getString("scheduler.job") %></th>
							<td><input type="text" name="jobName" /> </td>
							<th style="width:12%; min-width:120px;"><%= localeMessage.getString("scheduler.desc") %></th>
							<td><input type="text" name="jobDesc" /> </td>
						</tr>		
						<tr>
							<th rowspan="2"><%= localeMessage.getString("scheduler.cron") %></th>
							<td style="border-bottom:1px solid #ebebec;"><input type="text" name="cronExp" /> </td>
							<th><%= localeMessage.getString("combo.useYn") %></th>
							<td ><div class="select-style"><select name="useYn" /></div></td>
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
							<th><%= localeMessage.getString("scheduler.status") %></th>
							<td>
								<div class="select-style">
									<select name="chkStatus">
									<option value="N">[N] <%= localeMessage.getString("combo.usen") %></option>
                           <option value="Y">[Y] <%= localeMessage.getString("combo.usey") %></option>
									<option value="E">[E] <%= localeMessage.getString("scheduler.error") %></option>				
									</select>
								</div>	
							</td>
						</tr>		
						<tr>
							<th><%= localeMessage.getString("scheduler.class") %></th><td ><input type="text" name="jobClassName" /> </td>
							<th><%= localeMessage.getString("scheduler.instance") %></th>
							<td><div class="select-style"><select name="instanceName"></div></td>
						</tr>
					</table>
				</form>

            <table class="table_row" cellspacing="0">
               <tr>
                  <th style="width:180px;">Default Scheduler</th>
                  <td>On Memory: <span id="deft_onMemory"></span></td>
                  <td style="width: 260px;">Previous Fired: <span id="deft_previous"></span></td>
                  <td style="width: 260px;">Next Fire Time: <span id="deft_next"></span></td>
                  <td style="width: 220px;">isConcurrentExectionDisallowed: <span id="deft_concurruntExecution"></span></td>
                  <td style="width: 200px;">PersistJobData: <span id="deft_persistJobData"></span></td>
                  <td style="width: 200px;">Durable: <span id="deft_durable"></span></td>
               </tr>
               <tr>
                  <th style="width:180px;">Clustered Scheduler</th>
                  <td>On Memory: <span id="clus_onMemory"></span></td>
                  <td style="width: 260px;">Previous Fired: <span id="clus_previous"></span></td>
                  <td style="width: 260px;">Next Fire Time: <span id="clus_next"></span></td>
                  <td style="width: 220px;">isConcurrentExectionDisallowed: <span id="clus_concurruntExecution"></span></td>
                  <td style="width: 200px;">PersistJobData: <span id="clus_persistJobData"></span></td>
                  <td style="width: 200px;">Durable: <span id="clus_durable"></span></td>
               </tr>
            </table>
					
				<table class="table_row" cellspacing="0">
					<tr>
						<th style="width:12%; min-width:120px;"><%= localeMessage.getString("scheduler.key") %></th>
						<td>
							<input type="text"  name="addDataKey" /> 
<%-- 							<img id="btn_pop_input" src="<c:url value="/img/btn_pop_input.png"/>" class="btn_img" /> --%>
						</td>
						<th style="width:12%; min-width:120px;"><%= localeMessage.getString("scheduler.value") %></th>
						<td>
							<input type="text" name="addDataValue" style="width:calc(100% - 70px);" />
							<button type="button" class="cssbtn smallBtn2" id="btn_pop_input" style="vertical-align:middle; font-weight:bold;"><i class="material-icons">input</i><%= localeMessage.getString("button.input") %></button>
						</td>
					</tr>
				</table>
				<!-- grid -->
				<table id="grid" ></table>
					
	
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

