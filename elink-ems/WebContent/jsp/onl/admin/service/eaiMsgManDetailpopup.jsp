<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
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
var url      = '<c:url value="/onl/admin/service/eaiMsgMan.json"/>';
var url_view = '<c:url value="/onl/admin/service/eaiMsgMan.view"/>';
var isDetail = false;

function init(key,callback){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=eaiBzwkDstcd]"              )).setData(json.bizRows            ).setFormat(codeName3OptionFormat).rendering();//업무구분코드             		
			new makeOptions("CODE","NAME").setObj($("select[name=svcHmsEonot]"               )).setData(json.svcTimeExistRows   ).setFormat(codeName3OptionFormat).rendering();//업무운영 시간여부        		
			new makeOptions("CODE","NAME").setObj($("select[name=svcMotivUseDstcd]"          )).setData(json.svcSameTimeTypeRows).rendering();//인터페이스 사용유형      		
			new makeOptions("CODE","NAME").setObj($("select[name=svcPrcesDsticName]"         )).setData(json.svcProcessTypeRows ).rendering();//서비스 처리유형          		
			new makeOptions("CODE","NAME").setObj($("select[name=flowCtrlRoutName]"          )).setData(json.flowControlRows    ).rendering();//Flow Control 라우팅명    		
			new makeOptions("CODE","NAME").setObj($("select[name=intgraDsticName]"           )).setData(json.unitTypeRows       ).rendering();//거래유형                 		
			//new makeOptions("CODE","NAME").setObj($("select[name=svcBfClmnLogYn]"            )).setData(json.svcWholeColLogRows ).setFormat(codeName3OptionFormat).rendering();//보조 로그 사용여부       		
			new makeOptions("CODE","NAME").setObj($("select[name=internalExternalDvcd]"      )).setData(json.internalExternalDvcdRows ).setFormat(codeName3OptionFormat).rendering();//내외부구분코드
			new makeOptions("ADPTRBZWKGROUPNAME","ADPTRBZWKGROUPDESC").setObj($("select[name=gstatSysAdptrBzwkGroupName]")).setData(json.inAdapterRows).setFormat(codeName3OptionFormat).rendering();//기동 인터페이스 유형     		
			new makeOptions("CODE","NAME").setObj($("select[name=sevrLogLvelNo]"             )).setData(json.serverLogLevelRows ).setFormat(codeName3OptionFormat).rendering();//서버로그 레벨            		
			new makeOptions("CODE","NAME").setObj($("select[name=svcLogLvelNo]"              )).setData(json.svcLogLevelRows    ).rendering();//서비스 로그레벨          		
			//EAI서버구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=eaiSevrDstCd]"               )).setData(json.inoutTypeRows).setFormat(codeName3OptionFormat).rendering();
			//EAI그룹회사코드
			new makeOptions("CODE","NAME").setObj($("select[name=eaiGroupCoCd]"               )).setData(json.groupCoCdRows).setFormat(codeName3OptionFormat).rendering();
			//거래처리구분
			new makeOptions("CODE","NAME").setObj($("select[name=tranType]"                   )).setData(json.tranTypeRows).setFormat(codeName3OptionFormat).rendering();
			new makeOptions("CODE","NAME").setObj($("select[name=useYn]"                   )).setData(json.useYnRows).setFormat(codeName3OptionFormat).rendering();
			
			//HE02
			new makeOptions("CODE","NAME").setObj($("select[name=psvIntfacDsticName]")).setData(json.psvItfTypeRows).setFormat(codeName3OptionFormat).rendering();	//수동인터페이스유형
			new makeOptions("ADPTRBZWKGROUPNAME","ADPTRBZWKGROUPDESC").setObj($("select[name=psvSysAdptrBzwkGroupName]")).setData(json.ouAdapterRows).setFormat(codeName3OptionFormat).rendering();	//수동시스템인터페이스유형
			new makeOptions("CODE","NAME").setObj($("select[name=psvSysBzwkDstcd]")).setData(json.bizRows).setFormat(codeName3OptionFormat).rendering();	//수동업무구분
			new makeOptions("CODE","NAME").setObj($("select[name=chngEonot]")).setData(json.cnvExistNotRows).setFormat(codeName3OptionFormat).rendering();	//변환유무
			new makeOptions("CODE","NAME").setObj($("select[name=bascRspnsChngEonot]")).setData(json.bsRspCnvExistNotRows).setFormat(codeName3OptionFormat).rendering();	//기본응답변환유무
			new makeOptions("CODE","NAME").setObj($("select[name=errRspnsChngEonot]")).setData(json.errRspCnvExistNotRows).setFormat(codeName3OptionFormat).rendering();	//오류응답변환유무
			new makeOptions("CODE","NAME").setObj($("select[name=outbndRoutName]")).setData(json.outBoundRoutingRows).setFormat(codeName3OptionFormat).rendering();	//아웃바운드라우팅명
			new makeOptions("CODE","NAME").setObj($("select[name=supplDelYn]")).setData(json.addDelYnRows).setFormat(codeName3OptionFormat).rendering();	//추가삭제여부
			new makeOptions("CODE","NAME").setObj($("select[name=hdrCtrlDstcd]")).setData(json.hdrCtlCdRows).setFormat(codeName3OptionFormat).rendering();	//헤더제어구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=flovrYn]")).setData(json.failOverClsRows).setFormat(codeName3OptionFormat).rendering();	//FailOver 여부
			
			//A-S 일때 
			new makeOptions("CODE","NAME").setObj($("select[name=psvIntfacDsticName2]")).setData(json.psvItfTypeRows).setFormat(codeName3OptionFormat).rendering();	//수동인터페이스유형
			new makeOptions("ADPTRBZWKGROUPNAME","ADPTRBZWKGROUPDESC").setObj($("select[name=psvSysAdptrBzwkGroupName2]")).setData(json.ouAdapterRows).setFormat(codeName3OptionFormat).rendering();	//수동시스템인터페이스유형
			new makeOptions("CODE","NAME").setObj($("select[name=psvSysBzwkDstcd2]")).setData(json.bizRows).setFormat(codeName3OptionFormat).rendering();	//수동업무구분
			new makeOptions("CODE","NAME").setObj($("select[name=chngEonot2]")).setData(json.cnvExistNotRows).setFormat(codeName3OptionFormat).rendering();	//변환유무
			new makeOptions("CODE","NAME").setObj($("select[name=bascRspnsChngEonot2]")).setData(json.bsRspCnvExistNotRows).setFormat(codeName3OptionFormat).rendering();	//기본응답변환유무
			new makeOptions("CODE","NAME").setObj($("select[name=errRspnsChngEonot2]")).setData(json.errRspCnvExistNotRows).setFormat(codeName3OptionFormat).rendering();	//오류응답변환유무
			new makeOptions("CODE","NAME").setObj($("select[name=outbndRoutName2]")).setData(json.outBoundRoutingRows).setFormat(codeName3OptionFormat).rendering();	//아웃바운드라우팅명
			new makeOptions("CODE","NAME").setObj($("select[name=supplDelYn2]")).setData(json.addDelYnRows).setFormat(codeName3OptionFormat).rendering();	//추가삭제여부
			new makeOptions("CODE","NAME").setObj($("select[name=hdrCtrlDstcd2]")).setData(json.hdrCtlCdRows).setFormat(codeName3OptionFormat).rendering();	//헤더제어구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=flovrYn2]")).setData(json.failOverClsRows).setFormat(codeName3OptionFormat).rendering();	//FailOver 여부
			
			if(typeof callback === 'function') {
				callback(key);
    		}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function detail(key){
	if (!isDetail)return;
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL_SVC_ALL', eaiSvcName : key},
		success:function(json){
			var data = json;
			$("input[name=eaiSvcName]").attr('readonly',true);
			$("#ajaxForm input[type!=radio],#ajaxForm select,#ajaxForm textarea").each(function(){
				var name = $(this).attr("name");
				var tag  = $(this).prop("tagName").toLowerCase();
				$(tag+"[name="+name+"]").val(data[name.toUpperCase()]);
			});
			var svcData = json.svcAll;
			var j=2;
			for(var i=0; i<svcData.length; i++){
				$("#ajaxForm"+j+" input[type!=radio],#ajaxForm"+j+" select,#ajaxForm"+j+" textarea").each(function(){
					var name = $(this).attr("name");
					var tag  = $(this).prop("tagName").toLowerCase();
					var cntStr = name.substr(0,name.length-1);
					if(i==0){					
						$(tag+"[name="+name+"]").val(svcData[i][name.toUpperCase()]);
					}else{
						$(tag+"[name="+name+"]").val(svcData[i][cntStr.toUpperCase()]);
					}
					$("#psvIntfacName"+(i+1)).html(svcData[i]['PSVSYSADPTRBZWKGROUPNAME']);
					$("#ajaxForm"+j+" select").attr('disabled',true);
					$("#ajaxForm"+j+" input").attr('readonly',true);
				});
				if(svcData.length>1){
					$("#psvIntfacName2").parent().show();	
					j++;
				}
			}
			$("input[name=chngMsgIdName],input[name=bascRspnsChngMsgIdName],input[name=errRspnsChngMsgIdName]").each(function(){
				var name = $(this).attr("name");
				if($("input[name="+name+"]").val().trim() != ""){
					$("#"+name).show();
					$("input[name="+name+"]").css("width","80%");
				}
			});
			$("#svcCnt").html(" - "+svcData.length+" 개");
		},
		error:function(e){
			alert(e.responseText);
		}
	});
}
function fnModalClose(){
	var opener = window.dialogArguments['self'];
	var url = opener.document.location.href;
	
	if(url.indexOf("pop=true")>0){
		opener.fnModalClose();
		top.opener = null;
		top.window.close();
	}else{
		opener.document.location.href=opener.document.URL;
		top.opener = null;
		top.window.close();
		}
}


$(document).ready(function() {	

	var returnUrl = getReturnUrlForReturn();
	var key ="${param.eaiSvcName}";
	if (key != "" && key !="null"){
		isDetail = true;
	}

    $(".layout_btn").hide();
    $(".tab_content").hide();
    $(".tab_content:first").show();
    $("ul.tabs li").click(function () {
        $("ul.tabs li").removeClass("active");
        $(this).addClass("active");
        $(".tab_content").hide();
        var activeTab = $(this).attr("rel");
        $("#" + activeTab).show();
    });	
	
	init(key,detail);
	
	
	resizeJqGridWidth('grid','title','1000');

	buttonControl(isDetail);
	titleControl(isDetail);
	
	$("#chngMsgIdName, #bascRspnsChngMsgIdName ,#errRspnsChngMsgIdName").click(function(){
		var name = $(this).attr('id');
		
		if($("input[name="+name+"]").val().trim() == ""){
			alert("데이터  없음");
			return false;
		}
		
		if($.trim(name) =="") return;
		var args = new Object();
    	
   		var eaiSvcName 	= $("input[name=eaiSvcName]").val();
		var cnvsnName 	= $("input[name="+name+"]").val();
		//args['cnvsnDesc'] = $("input[name=cnvsnName_"+gbn+"]").val();
        var url='<c:url value="/onl/transaction/tracking/trackingMan.view"/>';
        url += '?cmd=TRANSFORMPOPUP2';
   
         //key값
        url += '&cnvsnName='+cnvsnName;
        url += '&eaiSvcName='+eaiSvcName;
		url += '&pop=true';
		
	    showModal2(url,args,1800,820,'','',false);
	    
	});
	
	$("#btn_close").click(function(){
		window.close();
	});
	
});
 
</script>
</head>
	<body>
		<div class="popup_scrollbox">
		<div class="search_wrap">
<%-- 			<img id="btn_close" src="<c:url value="/img/btn_close.png"/>" level="R" status="DETAIL,NEW"/> --%>
			<button type="button" class="cssbtn" id="btn_close" level="R" status="DETAIL,NEW"><i class="material-icons">cancel</i> <%= localeMessage.getString("button.close") %></button>
		</div>					
				<form id="ajaxForm">
					<div class="table_row_title"><%= localeMessage.getString("eaiMessage.detailTitle2")%></div>
					<table id="detail" class="table_row"  cellspacing="0" >
						<tr>
							<th style="width:20%;"><%= localeMessage.getString("eaiMessage.eaiSvcName")%></th>
							<td style="width:30%;"><input type="text" name="eaiSvcName"> </td>
							<th style="width:20%;"><%= localeMessage.getString("eaiMessage.searchBzwkDstCd")%> </th>
							<td style="width:30%;">
								<div style="position:relative;">
									<div class="select-style">
										<select name="eaiBzwkDstcd" disabled>											
										</select>
									</div>
								</div>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.svcHmsEonot")%> </th>
							<td >
								<div class="select-style">
									<select name="svcHmsEonot" disabled></select>
								</div>
							</td>
							<th><%= localeMessage.getString("eaiMessage.svcMotivUsedStcd")%> </th>
							<td >
								<div class="select-style">
									<select name="svcMotivUseDstcd" disabled></select>
								</div>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.svcPrcesDsticName")%> </th>
							<td >
								<div class="select-style">
									<select name="svcPrcesDsticName" disabled></select>
								</div>
							</td>
							<th><%= localeMessage.getString("eaiMessage.flowCtrlRoutName")%> </th>
							<td >
								<div style="position:relative;">
									<div class="select-style">
										<select name="flowCtrlRoutName" disabled>									
									</select>
									</div>
								</div>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.intgraDsticName")%> </th>
							<td >
								<div class="select-style">
									<select name="intgraDsticName" disabled></select>
								</div>
							</td>
							<th><%= localeMessage.getString("eaiMessage.internalExternalDvcd")%> </th>
							<td >
								<div class="select-style">
									<select name="internalExternalDvcd" disabled></select>
								</div>
								<input type="hidden" name="svcBfClmnLogYn" value="0">
							</td>
							<!-- 
							<th>< %= localeMessage.getString("eaiMessage.svcBfClmnLogYn")%> </th>
							<td >
								<div class="select-style">
									<select name="svcBfClmnLogYn" disabled></select>
								</div>
							</td>
							-->
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.gstaSysAdptBzwkGroupName")%> </th>
							<td >
								<div style="position:relative;">
									<div class="select-style" >
										<select name="gstatSysAdptrBzwkGroupName" disabled>
									</select>
									</div>
								</div>	
							</td>
							<th><%= localeMessage.getString("eaiMessage.sevrLogLvelNo")%> </th>
							<td >
								<div class="select-style">
									<select name="sevrLogLvelNo" disabled></select>
								</div>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.svcLogLvelNo")%> </th>
							<td >
								<div class="select-style">
									<select name="svcLogLvelNo" disabled></select>
								</div>
							</td>
							<th><%= localeMessage.getString("eaiMessage.errEaiSvcName")%> </th>
							<td >
								<input type="text" name="errEAISvcName" readonly >
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.dmndErrChngIdName")%> </th>
							<td>
								<input type="text" name="dmndErrChngIdName" readonly>
							</td>
							<th><%= localeMessage.getString("eaiMessage.dmndErrFldName")%> </th>
							<td >
								<input type="text" name="dmndErrFldName" readonly>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.rspnErrChngIdName")%> </th>
							<td >
								<input type="text" name="rspnsErrChngIdName" readonly>
							</td>
							<th><%= localeMessage.getString("eaiMessage.rspnErrFldName")%> </th>
							<td>
								<input type="text" name="rspnsErrFldName" readonly>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.eaiSvcDesc")%> </th>
							<td colspan="3">
								<textarea name="eaiSvcDesc" style="width:100%;height:50px" readonly></textarea>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.eaiSevrDstcd")%> </th>
							<td >
								<div class="select-style">
									<select name="eaiSevrDstCd" disabled></select>
								</div>
							</td>
							<th><%= localeMessage.getString("eaiMessage.eaiGroupCoCd")%> </th>
							<td >
								<div class="select-style">
									<select name="eaiGroupCoCd" disabled></select>
								</div>
							</td>
						</tr>
						<tr>
							<th><%= localeMessage.getString("eaiMessage.tranType")%> </th>
							<td>
								<div class="select-style">
									<select name="tranType" disabled></select>
								</div>
							</td>	
							<th><%= localeMessage.getString("combo.useYn")%> </th>
							<td>
								<div class="select-style">
									<select name="useYn" disabled></select>
								</div>
							</td>							
						</tr>
					</table>
					</form>
					<div class="table_row_title"><%= localeMessage.getString("eaiMessage.title5")%><span id="svcCnt"></span></div>
					<div id="container-1">
					<ul class="tabs">
						<li class="active" rel="tab1"><span id="psvIntfacName1"></span></li>
						<li rel="tab2"  style="display:none;"><span id="psvIntfacName2"></span></li>
					</ul>
					<div class="tab_container">
						<div id="tab1" class="tab_content" >
							<form id="ajaxForm2">
							<table class="table_row"  cellspacing="0"  >
								<tr>
									<th style="width:20%;"><%= localeMessage.getString("eaiMessage.svcPrcOrd")%></th>
									<td style="width:30%;"><input type="text" name="svcPrcssNo" /> </td>
									<th style="width:20%;"><%= localeMessage.getString("eaiMessage.manIfTp")%></th>
									<td style="width:30%;"><div class="select-style"><select name="psvIntfacDsticName" /></div> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.manWkCla")%></th><td><div class="select-style"><select name="psvSysBzwkDstcd" /></div> </td>
									<!-- <th>수동시스템ID</th><td><div class="select-style"><select name="psvSysIdName" /></div> </td> -->
									<th><%= localeMessage.getString("eaiMessage.manSysSvcCd")%></th><td><input type="text" name="psvSysSvcDsticName" /> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.manSysIfTp")%></th><td><div class="select-style"><select name="psvSysAdptrBzwkGroupName" /></div> </td>
									<th><%= localeMessage.getString("eaiMessage.failSts")%></th><td><div class="select-style"><select name="flovrYn" /></div> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.conSts")%></th><td><div class="select-style"><select name="chngEonot" /></div> </td>
									<th><%= localeMessage.getString("eaiMessage.conMsgId")%></th><td><input type="text" name="chngMsgIdName"/>
									<img src="<c:url value="/images/bt/pop_detail.gif"/>" alt="" id="chngMsgIdName" class="layout_btn" style="cursor:pointer;"/> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.defResConSts")%></th><td><div class="select-style"><select name="bascRspnsChngEonot" /></div> </td>
									<th><%= localeMessage.getString("eaiMessage.defResConMsgId")%></th><td><input type="text" name="bascRspnsChngMsgIdName"/>
									<img src="<c:url value="/images/bt/pop_detail.gif"/>" alt="" id="bascRspnsChngMsgIdName" class="layout_btn" style="cursor:pointer;" /> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.errResConSts")%></th><td><div class="select-style"><select name="errRspnsChngEonot" /></div> </td>
									<th><%= localeMessage.getString("eaiMessage.errResConMsgId")%></th><td><input type="text" name="errRspnsChngMsgIdName"/>
									<img src="<c:url value="/images/bt/pop_detail.gif"/>" alt="" id="errRspnsChngMsgIdName" class="layout_btn" style="cursor:pointer;"/>  </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.defResMsgComVal")%></th><td><input type="text" name="bascRspnsMsgCmprCtnt" /> </td>
									<th><%= localeMessage.getString("eaiMessage.errResMsgComVal")%></th><td><input type="text" name="errRspnsMsgCmprCtnt" /> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.nextSvcPrcOrd")%></th><td><input type="text" name="nextSvcPrcssNo" /> </td>
									<th><%= localeMessage.getString("eaiMessage.outRoutNm")%></th><td><div class="select-style"><select name="outbndRoutName" /></div> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.timeVal")%></th><td><input type="text" name="toutVal" /> </td>
									<th><%= localeMessage.getString("eaiMessage.comSvcPrcCd")%></th><td><input type="text" name="cmpenSvcPrcssDsticName" /> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.addDelSts")%></th><td><div class="select-style"><select name="supplDelYn" /></div> </td>
									<th><%= localeMessage.getString("eaiMessage.hdrConClaCd")%></th><td><div class="select-style"><select name="hdrCtrlDstcd" /></div> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.refClsNm")%></th><td colspan="3"><input type="text" name="hdrRefClsName" /> </td>
								</tr>
								<tr>
									<th><%= localeMessage.getString("eaiMessage.rstAddCt")%></th><td colspan="3"><input type="text" name="restOption" /> </td>
								</tr>
							</table>
						</form>
						
						</div><!-- end#tab1 -->
						<div id="tab2" class="tab_content">
							<form id="ajaxForm3">
							<table class="table_row"  cellspacing="0"  >
								<tr>
									<th style="width:20%;">서비스처리 순서</th>
									<td style="width:30%;"><input type="text" name="svcPrcssNo2" /> </td>
									<th style="width:20%;">수동인터페이스유형</th>
									<td style="width:30%;"><div class="select-style"><select name="psvIntfacDsticName2" /></div> </td>
								</tr>
								<tr>
									<th>수동업무구분</th><td><div class="select-style"><select name="psvSysBzwkDstcd2" /></div> </td>
									<!-- <th>수동시스템ID</th><td><div class="select-style"><select name="psvSysIdName" /></div> </td> -->
									<th>수동시스템서비스코드</th><td><input type="text" name="psvSysSvcDsticName2" /> </td>
								</tr>
								<tr>
									<th>수동시스템인터페이스유형</th><td><div class="select-style"><select name="psvSysAdptrBzwkGroupName2" /></div> </td>
									<th>FailOver여부</th><td><div class="select-style"><select name="flovrYn2" /></div> </td>
								</tr>
								<tr>
									<th>변환유무</th><td><div class="select-style"><select name="chngEonot2" /></div> </td>
									<th>변환메시지ID</th><td><input type="text" name="chngMsgIdName2" style="width:80%" />
									<img src="<c:url value="/images/bt/pop_detail.gif"/>" alt="" id="chngMsgIdName" class="layout_btn" style="cursor:pointer;"/> </td>
								</tr>
								<tr>
									<th>기본응답변환유무</th><td><div class="select-style"><select name="bascRspnsChngEonot2" /></div> </td>
									<th>기본응답변환메시지ID</th><td><input type="text" name="bascRspnsChngMsgIdName2" style="width:80%" />
									<img src="<c:url value="/images/bt/pop_detail.gif"/>" alt="" id="bascRspnsChngMsgIdName" class="layout_btn" style="cursor:pointer;" /> </td>
								</tr>
								<tr>
									<th>오류응답변환유무</th><td><div class="select-style"><select name="errRspnsChngEonot2" /></div> </td>
									<th>오류응답변환메시지ID</th><td><input type="text" name="errRspnsChngMsgIdName2" style="width:80%" />
									<img src="<c:url value="/images/bt/pop_detail.gif"/>" alt="" id="errRspnsChngMsgIdName" class="layout_btn" style="cursor:pointer;"/>  </td>
								</tr>
								<tr>
									<th>기본응답메시지비교값</th><td><input type="text" name="bascRspnsMsgCmprCtnt2" /> </td>
									<th>오류응답메시지비교값</th><td><input type="text" name="errRspnsMsgCmprCtnt2" /> </td>
								</tr>
								<tr>
									<th>다음서비스처리순서</th><td><input type="text" name="nextSvcPrcssNo2" /> </td>
									<th>Outbound라우팅명</th><td><div class="select-style"><select name="outbndRoutName2" /></div> </td>
								</tr>
								<tr>
									<th>타임아웃값</th><td><input type="text" name="toutVal2" /> </td>
									<th>보상서비스처리코드</th><td><input type="text" name="cmpenSvcPrcssDsticName2" /> </td>
								</tr>
								<tr>
									<th>추가삭제여부</th><td><div class="select-style"><select name="supplDelYn2" /></div> </td>
									<th>헤더제어구분코드</th><td><div class="select-style"><select name="hdrCtrlDstcd2" /></div> </td>
								</tr>
								<tr>
									<th>참고클래스명</th><td colspan="3"><input type="text" name="hdrRefClsName2" /> </td>
								</tr>
								<tr>
									<th>REST추가내용</th><td colspan="3"><input type="text" name="restOption2" /> </td>
								</tr>
							</table>
						</form>
					
						</div><!-- end#tab2 -->
																			
					</div><!-- end.tab_container -->
				</div><!-- end.container-1 -->
				
					
						
					
			</div><!-- end content_middle -->
	</body>
</html>

