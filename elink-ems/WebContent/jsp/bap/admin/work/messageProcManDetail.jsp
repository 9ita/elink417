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

    var isDetail = false;
    var lastsel2;

function isValid(){
   if($('input[name=bjobBzwkDstcd]').val() == ""){
      alert("일괄타입코드를 입력하여 주십시요.");
		return false;
   }else if($('input[name=bjobBzwkName]').val() == ""){
      alert("일괄타입명를 입력하여 주십시요.");
		return false;
	}
	
	return true;
}


function gridRendering(){
	$('#grid').jqGrid({
		datatype:"local",
		loadonce: true,
		rowNum: 10000,
		editurl : "clientArray",
		colNames:['프라퍼티명',
                  '프라퍼티설명',
                  '프라퍼티값'
                  ],
		colModel:[
				{ name : 'PRPTYNAME' , align:'left' },
				{ name : 'PRPTYDESC' , align:'left' },
				{ name : 'PRPTY2VAL' , align:'left', editable : true }
				],
        jsonReader: {
             repeatitems:false
        },	   
        loadComplete : function () {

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
        onSortCol : function(){
        	return 'stop';	//정렬 방지
        },    
	    height: '300',
		autowidth: true,
		viewrecords: true
	});
	
	
	resizeJqGridWidth('grid','title','1000');	
}
function init(url,key){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
         new makeOptions("CODE","NAME").setObj($("select[name=bjobBzwkDstcd]")).setData(json.bjobBzwkDstcd).rendering();
         new makeOptions("CODE","NAME").setObj($("select[name=sysCd]")).setNoValueInclude(true).setNoValue('     ','없음').setData(json.sysCd).rendering();
         new makeOptions("CODE","NAME").setObj($("select[name=sysCd2]")).setNoValueInclude(true).setNoValue('     ','없음').setData(json.sysCd).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=uapplCd]")).setNoValueInclude(true).setNoValue('   ','없음').setData(json.uapplCd).rendering();
         //new makeOptions("CODE","NAME").setObj($("select[name=bizlevel1]")).setNoValueInclude(true).setNoValue('   ','없음').setData(json.bizlevel1).rendering();
         //new makeOptions("CODE","NAME").setObj($("select[name=bizlevel2]")).setNoValueInclude(true).setNoValue('   ','없음').setData(json.bizlevel2).rendering();
         //setSearchable('bjobBzwkDstcd');
         //setSearchable('uapplCd');
         debugger;
			if ( isDetail ){
			    detail(url, key);
			}else{
            setSearchable('bjobBzwkDstcd');
				$.ajax({
					type : "POST",
					url:url,
					dataType:"json",
					data:{ cmd: 'LIST_PROP',
                     bjobBzwkDstcd : $("select[name=bjobBzwkDstcd]").val()
		            },
		            success:function(json){
		            	$("#grid")[0].addJSONData(json);
		            	$("input[name=prptyGroupName]").val("TelegramInfo{" + detail["BJOBBZWKDSTCD"] + "_" + detail["BJOBTRANDSTCDNAME"] + "}");
						$("input[name=thisMsgChrgIDs]").val(' ');
						$("input[name=intfID]").val(' ');
						$("input[name=msgPrcssPrity]").val('999');
                  
		            },
		            error:function(e){
		                alert(e.responseText);
		            }
		         });
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}

function detail(url,key){
	if (!isDetail)return;
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{ cmd: 'DETAIL',
		       bjobMsgDstcd : key
		    },
		success:function(json){
			var data = json;
			var detail = json.detail;
			
			//adapterType
			$("select[name=bjobBzwkDstcd]").attr('disabled',true);
         $("input[name=bjobTranDstcdName]").attr('readonly',true);
			$("input,select").each(function(){
            var name = $(this).attr('name').toUpperCase();
            $(this).val(detail[name]);
			});
			
			//Prop 
			$("#grid")[0].addJSONData(data);
         setSearchable('uapplCd');
		},
		error:function(e){
			alert(e.responseText);
		}
	});

}

var submitData = {};

$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();
	var url ='<c:url value="/bap/admin/work/messageProcMan.json" />';
	var key ="${param.bjobMsgDstcd}";
	$("input[name*=Size]").inputmask('decimal',{groupSeparator:',',digits:0,autoGroup:true,prefix:'',rightAlign:false,autoUnmask:true,removeMaskOnSubmit:true});
	if (key != "" && key !="null"){
		isDetail = true;
	}	
	
	gridRendering();

	init(url,key);
   

	$("#btn_modify").click(function(){
      debugger;
		if (!isValid())return;
		if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
			$("#grid").saveRow(lastsel2,false,"clientArray");
		}
	
   
		var data     = $("#grid").getRowData();
		var gridData = new Array();
		for (var i = 0; i <data.length; i++) {
			gridData.push(data[i]);
		}
	
		//공통부만 form으로 구성
		var postData = $('#ajaxForm').serializeArray();
		postData.push({ name: "gridData" , value:JSON.stringify(gridData)});
		postData.push({ name: "bjobBzwkDstcd" , value: $("select[name=bjobBzwkDstcd]").val()});
		postData.push({ name: "prptyGroupName" , value:"TelegramInfo{" + $("select[name=bjobBzwkDstcd]").val() + "_" + $("input[name=bjobTranDstcdName]").val() + "}"});
		postData.push({ name: "prptyGroupDesc" , value:$("select[name=bjobBzwkDstcd]").val()+"배치 작업의 [" +$("input[name=bjobTranDstcdName]").val() +  "]메시지의  송수신 전문용 프로퍼티 정의"});
        		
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
            alert("저장 되었습니다.");
            goNav(returnUrl);//LIST로 이동
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	$("#btn_delete").click(function(){
		var postData = $('#ajaxForm').serializeArray();
		postData.push({ name: "cmd" , value:"DELETE"});
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("삭제 되었습니다.");
				goNav(returnUrl);//LIST로 이동

			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});	
	$("#btn_previous").click(function(){
		goNav(returnUrl);//LIST로 이동
	});

   $("select[name=bjobBzwkDstcd]").change(function(){
		$.ajax({  
		    type : "POST",
		    url:url,
		    dataType:"json",
		    data:{ cmd: 'LIST_PROP',
                 bjobBzwkDstcd : $(this).val()
		         },
		    success:function(json){
		        $("#grid")[0].addJSONData(json);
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
					<!-- 삭제 -->
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" ><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button>
					<!-- 수정 -->
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button>
					<!-- 이전 -->
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style=""><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
				</div>
				<div class="title">송수신 파일</div>						
				
				<form id="ajaxForm">
					<table class="table_row" cellspacing="0">
						<!-- 공통-->
						<tr>
                     <th style="width:180px;">일괄타입구분코드</th>
                     <td><div class="select-style"><select name="bjobBzwkDstcd">
                        </select></div>
							</td>
						</tr>
						<tr>
                     <th>BATCH작업메시지구분코드</th><td><input type="text" maxlength="40" name="bjobTranDstcdName" /> </td>
						</tr>
                  <tr>
                     <th>BATCH작업메시지구분명</th><td><input type="text" name="bjobMsgDsticName" /> </td>
						</tr>
						<tr>
                     <th>BATCH작업전문헤더크기</th><td><input type="text" name="bjobTelgmHdrSize" /> </td>
						</tr>
						<tr>
							<th>BATCH작업전문데이터크기</th><td><input type="text" name="bjobTelgmRecSize" /> </td>
                  </tr>
                  <tr>
							<th>BATCH작업전문트레일러크기</th><td><input type="text" name="bjobTelgmTrailSize" /> </td>
						</tr>
						<tr>
							<th>파일송신사용여부</th>
							<td><div class="select-style"><select name="fileSendUseYn">
								<option value="1">사용</option>
								<option value="0">사용안함</option>
								</select></div>
							</td>
                  </tr>
                  <tr>
							<th>파일수신사용여부</th>
							<td><div class="select-style"><select name="fileRecvUseYn">
								<option value="1">사용</option>
								<option value="0">사용안함</option>
								</select></div>
							</td>
						</tr>
						<tr>
							<th>작업처리 우선순위</th><td><input type="text" name="msgPrcssPrity" /> </td>
						</tr>
						<tr>
                     <th>연계시스템 CODE(송신)</th>
							<td><div class="select-style"><select name="sysCd"></select></div>
							</td>
						</tr>
						<tr>
                     <th>연계시스템 CODE(수신)</th>
                     <td><div class="select-style"><select name="sysCd2"></select></div>
							</td>
						</tr>
						<tr>
                     <th>APPLICATION CODE</th>
                     <td><div class="select-style"><select name="uapplCd"></select></div>
							</td>
						</tr>
                  <!-- 
                  <tr>
                     <th>업무레벨Lv1</th>
                     <td><div class="select-style"><select name="bizlevel1"></select></div>
                     </td>
                  </tr>
                  <tr>
                     <th>업무레벨Lv2</th>
                     <td><div class="select-style"><select name="bizlevel2"></select></div>
                     </td>
                  </tr>
                   -->
						<tr hidden="hidden">
							<th>파일명 패턴</th>
							<td><div class="select-style"><select name="sndrcvFileName">
								<option value=" ">사용안함</option>
								<option value="yyyy">YYYY</option>
								<option value="yyyyMM">YYYYMM</option>
								<option value="MMdd">MMDD</option>
								<option value="yyyyMMdd">YYYYMMDD</option>
								<option value="001">일련번호</option>
								<option value="yyyy_001">YYYY_일련번호</option>
								<option value="yyyyMM_001">YYYYMM_일련번호</option>
								<option value="MMdd_001">MMDD_일련번호</option>
								<option value="yyyyMMdd_001">YYYYMMDD_일련번호</option>
								</select></div>
							</td>
						</tr>
                  <tr> <!-- hidden="hidden" -->
							<th>파일담당자</th><td><input type="text" name="thisMsgChrgIDs" /> </td>
						</tr>
						<tr>
                     <th>수신시 알림여부</th>
							<td>
                        <div class="select-style"><select name="recvNotiUseYn">
									<option value="1">사용</option>
									<option value="0">사용안함</option>
								</select></div>
							</td>
						</tr>
						<tr>
                     <th>당메시지 사용여부 *</th>
							<td>
                        <div class="select-style"><select name="thisMsgUseYn">
                           <option value="1">사용</option>
                           <option value="0">사용안함</option>
                        </select></div>
							</td>
						</tr>
                  <!-- 
						<tr>
                     <th>prptyGroupName</th><td><input name="prptyGroupName" /> </td>
						</tr>
                   -->
						<tr>
                     <th>jFlow Job ID</th><td><input type="text" name="infID" /> </td>
						</tr>
                  <tr hidden="hidden">
                     <th>bjobMsgDstcd</th><td><input type="text" name="bjobMsgDstcd" /> </td>
						</tr>
                  
					</table>
				</form>

				
				<div class="table_row_title">프라퍼티 정보</div>					
				<!-- grid -->
				<table id="grid" ></table>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>