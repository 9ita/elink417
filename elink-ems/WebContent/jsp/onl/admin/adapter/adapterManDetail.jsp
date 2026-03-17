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
var url      ='<c:url value="/onl/admin/adapter/adapterMan.json" />';
var url_view ='<c:url value="/onl/admin/adapter/adapterMan.view" />';

var selectName = "EAIBZWKDSTCD";	// selectBox Name
var prptyDomain =[];		//도메인 정보를 전역변수로 선언함
var isDetail = false;
var lastRadioVal = {};		//라디오박스의 최종값 저장(네임:값)

var checkError = 0;
var validateNameResult = -1;

//어댑터 갯수
var adaptersCnt = 0;
var linkedAdapterGroup = "linkedAdapterGroup"; // 연관어댑터그룹명


function isValid(){
	if($('input[name=ADPTRBZWKGROUPNAME]').val() == ""){
		alert("<%=localeMessage.getString("adapterDetail.checkRequierd1")%>");
		$('input[name=ADPTRBZWKGROUPNAME]').focus();
		return false;
	}
	
	// 기존등록된 어댑터는 표준에 맞지 않을 수 있으므로, 검증로직을 SKIP한다.
	if(!isDetail) {
		if(validateNameResult < 0) {
			validateName();
		}
		if(validateNameResult > 0) {
			var r = confirm("어댑터 그룹명이 표준에 맞지 않습니다.\n그래도 저장하시겠습니까 ?");
			if (r == false) {
				validateNameResult = -1;
				$('input[name=ADPTRBZWKGROUPNAME]').focus();
				return;		
			}
		}
	}
	
	if($('select[name=ADPTRCD]').val() == ""){
		alert("<%=localeMessage.getString("adapterDetail.checkRequierd2")%>");
		$('select[name=ADPTRCD]').focus();
		return false;
	}

	// [수정 2026-01-11] 	if($("input[name=INPUTDSTCD]").val() == "EXT" && $("input[name=OSIDINSTINO]").val() == ""){
	// [수정 2026-01-11] 		alert("대외기관코드를 입력해주세요");
	// [수정 2026-01-11] 		return false;
	// [수정 2026-01-11] 	}
	
	if($('input[name=ADPTRNICKNAME]').val() == ""){
		alert("<%=localeMessage.getString("adapterDetail.checkRequierd5")%>");
		$('input[name=ADPTRNICKNAME]').focus();
		return false;
	}
	
	if($('input[name=ADPTRBZWKNAME]').val() == ""){
		alert("<%=localeMessage.getString("adapterDetail.checkRequierd7")%>");
		$('input[name=ADPTRBZWKNAME]').focus();
		return false;
	}
	
	
	return true;
}

function extractNickNamePrefix() {
	var adapterName = $('input[name=ADPTRBZWKGROUPNAME]').val();
	var eaiBzwkDstCd = $('select[name=EAIBZWKDSTCD]').val().trim();
	//var adapterIoCode = $('select[name=ADPTRIODSTCD]').val();
	var adapterIoCode =adapterName.substring(5,7);
	
		
	
	var nickPrefix = "";
	
	if(adapterName.length > 0)  {
		adapterName = adapterName.trim();
	}
	
	if(adapterName.length == 0 ) {
		return "";	
	}
	
	if(adapterName.substring(0, 1) == "_" ) {
		adapterName = adapterName.substring(1);
	}
	
	if(eaiBzwkDstCd.length == 4){
		eaiBzwkDstCd = eaiBzwkDstCd.substring(1);
	}
	
	if(adapterIoCode == "IN"){
		adapterIoCode ="I";
	}else if(adapterIoCode == "OU"){
		adapterIoCode ="O";
	}else if(adapterIoCode == "IO"){
		adapterIoCode ="B";
	}	
	
	var names = adapterName.split("_");
	if(names.length > 3) {
		nickPrefix = eaiBzwkDstCd + adapterIoCode + names[3].substring(0,1) 
	}
	return nickPrefix;
}

function validateName(){
	checkError = 0;
	var adapterName = $('input[name=ADPTRBZWKGROUPNAME]').val();
	var eaiBzwkDstCd = $('select[name=EAIBZWKDSTCD]').val().trim();
	var adapterIoCode = $('select[name=ADPTRIODSTCD]').val();
	var adapterCode = $('select[name=ADPTRCD]').val();
	
	
/* 	var alertMessage = 
*	1) 대외기관:  [EX : 대내외구분2]_[기관코드4]_[대외업무코드4]_[C/S : 클라이언트/서버 구분1]_[포트번호]_[시퀀스2] 
*   2) 내부 백엔드시스템:  [IN : 대내외구분2]_[시스템코드3]_[프로토콜종류3]_[C/S : 클라이언트/서버 구분1]_[포트번호]_[시퀀스2]
*/
	var alertMessage = "";
	if(adapterName.length > 0)  {
		adapterName = adapterName.trim();
	}
	
	if(adapterName.length == 0 ) {
		alert("어댑터 명을 입력해주세요.");
		return;
	}
	var names = adapterName.split("_");
	if(names.length > 18) {
		alert("어댑터명 길이는 최대 23자리 입니다.");
		return;
	}
	else {
		if(!(names[0] == "EX" || names[0] == "IN")) {
		
			alertMessage += "대내외 구분코드 EX/IN으로 입력부탁드립니다. (입력 값 :" + names[0] +")";
		
		}else if(names[0] == "EX") {
			if(names[1] == null){
				alertMessage += "\n 대외 코드 길이를 입력해주세요";
				checkError++;
			}else if(names[1].length != 4){
				alertMessage +="\n 대외 코드 길이는 4자리입니다.(입력한 대내외 구분 코드 : "+ names[0] +"입력한 대외코드 : " + names[1]+" )";
				checkError++;
			}
			if(names[2] == null){
				alertMessage += "\n 기관코드 입력해주세요 (4자리)";
				checkError++;
				
			}else if(names[2].length != 4){
				alertMessage += "\n 기관코드 길이를 확인해주세요 입력된 기관코드 길이 : "+ names[2].length+")";
				checkError++;
			}
			alertMessage = adapterGroupNameVaild(names, alertMessage);
			
		}else{
			if(names[1] == null){
				alertMessage += "\n 시스템 코드 길이를 입력해주세요";
				checkError++;
			}else if(names[1].length != 3){
				alertMessage += "\n 시스템 코드길이는 3자리입니다.(입력한 대내외 구분 코드 : "+ names[0] +"입력한 대외코드 : " + names[1] +")";
				checkError++;
			}
		    if(names[2] == null){
				alertMessage += "\n 프로토콜 종류를 입력해주세요[HTT/NET/RST/WBT]";
				checkError++;
			}else if(names[2].length != 3 && !(names[2] == 'HTT' || names[2] == 'NET' || names[2] == 'RST' || names[2] == 'WBT')){
				alertMessage += "\n [HTT/NET/RST/WBT] 프로토콜 명칭을 확인 후 올바르게 입력해주세요 (입력코드 : " + names[3-i] +")";
				checkError++;
			}
		    
			alertMessage = adapterGroupNameVaild(names, alertMessage);
		}
	
	}
	if(checkError == 0 ){
		alert("어댑터그룹명이 표준에 맞게 입력되었습니다.");
	}else {
		validateNameResult = checkError;
		alert(alertMessage);
	}
	return validateNameResult;
}
function adapterGroupNameVaild(names, alertMessage){
	if(names[3] == null){
		alertMessage += "\n C:클라이언트/S:서버 구분코드 1자리 입력해주세요";
		checkError++;
	}else if(names[3].length != 1 && !(names[3] == 'S' || names[3] == 'C')){
		alertMessage += "\n C:클라이언트/S:서버 구분코드 올바르게 입력해주세요 (입력코드 : " + names[3]+")";
		checkError++;
	}
	/* if(names[5] == null){
		alertMessage += "I:inbound/O:outbound IN/OUT 구분 코드 1자리 입력해주세요";
		checkError++;
	}else if(names[5].length != 1 && !(names[5] == 'I' || names[5] == 'O')){
		alertMessage += "I:inbound/O:outbound IN/OUT 구분 코드 올바르게 입력해주세요 (입력코드 : " + names[5]+")";
		checkError++;
	}
	if(names[6] == null){
		alertMessage += "\n S:Sync(동기)/A:Async(비동기) 구분 코드 1자리 입력해주세요";
		checkError++;
	}else if(names[6].length == 1 && !(names[6] == 'A' || names[6] == 'S')){
		alertMessage += "\n S:Sync(동기)/A:Async(비동기) 구분 코드 1자리 입력해주세요 올바르게 입력하세요 (입력코드 : " + names[6]+")";
		checkError++;
	} */
	if(names[4] == null || !/^\d+$/.test(names[4]) || Number(names[4]) < 0 || Number(names[4]) > 65535){
		alertMessage += "\n 포트번호를 입력해주세요 (입력코드 : " + names[4] +" ) 포트 범위 : (0 ~ 65535)";
		checkError++;
	}
	if(names[5] == null){
		alertMessage += "\n 시퀀스번호를 2자리 입력해주세요 (01 ~ 99)";
		checkError++;
	}else if(names[5].length != 2 || !/^\d+$/.test(names[5]) || Number(names[5]) < 0 || Number(names[5]) > 99){
		alertMessage += "\n 시퀀스 번호는 최대 99까지 입니다. (입력코드 : " + names[5] +" )";
		checkError++;
	}
	return alertMessage;
}

function osidinstiSet(ret){
    companyCode = ret['key'];
    companyName = ret['companyName'];
    bzwkdstcode = ret['bzwkdstcode'];
    companyItContactName = ret['companyItContactName'];
    companyItContactTelno = ret['companyItContactTelno'];

	$("input[name=OSIDINSTINO]").val(companyCode);
	$("input[name=OSIDINSTINO2]").val(companyCode);
	$("input[name=ADPTRINSTICODE]").val(companyName);
	
	$("input[name=OSIDINSTIBZWKRSEMPNAME]").val(companyItContactName);
	$("input[name=OSIDINSTITELNO]").val(companyItContactTelno);
	
	$("select[name=EAIBZWKDSTCD]").val(bzwkdstcode);
	$("select[name=OSIDINSTIYN]").val('Y');
}

function localSave(){
	var key =$("input[name=ADPTRBZWKNAME]").val();
	//객체 생성
	var save ={};
	var adapterPropGroup={}
	$("#adapter input,#adapter select").not('select[name=ADAPTERLIST]').each(function(){
		var name = $(this).attr('name').toUpperCase();
		save[name] = $(this).val();
	});
	var fullData = $("#grid").getRowData();
	//getRowData 하면 select html 그대로 들어가기 때문에 추가함
	for(var i=0;i<fullData.length;i++){
		var keyName = fullData[i].PRPTYGROUPNAME+"_"+fullData[i].PRPTYNAME;
		keyName = keyName.replace(/[.\:\{\}\+]/g,'');								//Name은 . 또는 {} 포함안되므로 치환
		var domainType = fullData[i].DOMAINTYPE;
		if(fullData[i].DOMAINTYPE != null && fullData[i].DOMAINTYPE != "" ){
			if(domainType.toUpperCase() == "SELECT"){
				fullData[i]["PRPTY2VAL"]= $("select[name="+keyName+"] option:selected").val();
			}else if(domainType.toUpperCase() == "RADIO"){
				fullData[i]["PRPTY2VAL"]= $("input:radio[name="+keyName+"]:checked").val();
			} else if(domainType.toUpperCase() == "CHECK"){
				fullData[i]["PRPTY2VAL"]= $("input:checkbox[name="+keyName+"]:checked").val();
			}
			
		}else{
				fullData[i]["PRPTY2VAL"]=fullData[i]["PRPTY2VAL"].replace(/&nbsp;/g,' ');
		}
		fullData[i]["PRPTYGROUPNAME"]=$("input[name=PRPTYGROUPNAME]").val();
		
		//추가 2019.03.13 SWCHOI
		fullData[i]["LSTNERCLSNAME"]=$("input[name=LSTNERCLSNAME]").val();
		fullData[i]["TESTCLSNAME"]=$("input[name=TESTCLSNAME]").val();
		fullData[i]["ADPTRDESC"]=$("input[name=ADPTRDESC]").val();
		fullData[i]["PRPTYGROUPDESC"]=$("input[name=PRPTYGROUPDESC]").val();
	}
	
	adapterPropGroup['adapterProps'] = fullData;
	adapterPropGroup['PRPTYGROUPNAME']=$("input[name=PRPTYGROUPNAME]").val();
	
	if ($("input[name=PRPTYGROUPDESC]").val() == "") {
		adapterPropGroup['PRPTYGROUPDESC']= "어댑터 프러퍼티 : " + $("input[name=PRPTYGROUPNAME]").val();
	} else {
		adapterPropGroup['PRPTYGROUPDESC']=$("input[name=PRPTYGROUPDESC]").val();
	}
	
	save['ADPTRBZWKGROUPNAME'] = $("input[name=ADPTRBZWKGROUPNAME]").val();
	save["adapterPropGroup"]= adapterPropGroup;
	save["adapterProps"] = fullData;
	submitData[key]=save;
	
	alert("<%=localeMessage.getString("adapterDetail.saveAlertMsg1")%>");
	
}

//어댑터 갯수 체크
function chkAdapterCnt(type){
	
	if(type == 'add'){
		adaptersCnt = (adaptersCnt > 0?adaptersCnt += 1:1)
	}else{
		adaptersCnt = (adaptersCnt > 0?adaptersCnt -= 1:0)
	}
	
	$("#adaptersCnt").text("- "+adaptersCnt+" 개");
	
}

function init(key,callback){
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_INIT_COMBO'},
		success:function(json){
			new makeOptions("CODE","NAME").setObj($("select[name=EAIBZWKDSTCD]")).setFormat(codeName3OptionFormat).setData(json.bizRows).rendering();				// 업무구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=ADPTRCD]")).setFormat(codeName3OptionFormat).setNoValueInclude(true).setData(json.adapterTypeRows).rendering();	// 어댑터 유형
			new makeOptions("CODE","NAME").setObj($("select[name=ADPTRMSGDSTCD]")).setFormat(codeName3OptionFormat).setData(json.msgTypeRows).rendering();			// 메시지타입
			new makeOptions("CODE","NAME").setObj($("select[name=MSGENCODE]")).setFormat(codeName3OptionFormat).setNoValueInclude(true).setData(json.msgEncodeRows).rendering();    // 메시지문자셋
			new makeOptions("CODE","NAME").setObj($("select[name=EAISEVRINSTNCNAME]")).setData(json.instanceRows).rendering();										// 서버인스턴스명

			new makeOptions("CODE","NAME").setObj($("select[name=SYSCD]")).setFormat(codeName3OptionFormat).setNoValueInclude(true).setData(json.systemCodeRows).rendering();		// 시스템코드
			
			new makeOptions("CODE","NAME").setObj($("select[name=ADPTRIODSTCD]")).setData(json.adptrIoDstcdRows).setFormat(codeName3OptionFormat).rendering();		// IN/OUT 구분
			new makeOptions("CODE","NAME").setObj($("select[name=ADPTRMSGPTRNCD]")).setData(json.adptrMsgPtrnCdRows).setFormat(codeName3OptionFormat).rendering();	// 표준/비표준 구분
			new makeOptions("CODE","NAME").setObj($("select[name=ADPTRUSEYN]")).setData(json.ynNumRows).setFormat(codeName3OptionFormat).rendering();				// 어댑터 사용구분
			new makeOptions("CODE","NAME").setObj($("select[name=SNDRCVHMSLOGYN]")).setData(json.ynNumRows).setFormat(codeName3OptionFormat).rendering();			// 송수신 로그여부
			new makeOptions("CODE","NAME").setObj($("select[name=SPCFCLUUSEYN]")).setData(json.ynNumRows).setFormat(codeName3OptionFormat).rendering();				// 특정LU 사용여부
			
			new makeOptions("CODE","NAME").setObj($("select[name=OSIDINSTIYN]")).setData(json.ynTypeRows).setFormat(codeName3OptionFormat).rendering();				// 대외기관 여부
			new makeOptions("CODE","NAME").setObj($("select[name=MONIUSEYN]")).setData(json.ynRows).setFormat(codeName3OptionFormat).rendering();				// 모니터링 사용 여부
			new makeOptions("CODE","NAME").setObj($("select[name=MONIOPTION]")).setData(json.monicondiSetRows).setFormat(codeName3OptionFormat).rendering();				// 모니터링 조건설정여부	
			new makeOptions("CODE","NAME").setObj($("select[name=TESTMASTERYN]")).setData(json.testMasterYnRows).setFormat(codeName3OptionFormat).rendering();			//TAS참조대표어댑터여부
			
			//EAI서버구분코드
			new makeOptions("CODE","NAME").setObj($("select[name=EAISEVRDSTCD]")).setData(json.inoutTypeRows).setFormat(codeName3OptionFormat).rendering();
			//DR대상 어댑터여부
			new makeOptions("CODE","NAME").setObj($("select[name=DRADPTRYN]")).setData(json.useYnRows).setFormat(codeName3OptionFormat).rendering();	
			
			// 동일 세션 사용여부(Socket IOBOUND)
			new makeOptions("CODE","NAME").setObj($("select[name=sameSessionYn]")).setData(json.useYnRows).setFormat(codeName3OptionFormat).rendering();
			// IN/OUT pair Adapter 사용 여부
			new makeOptions("CODE","NAME").setObj($("select[name=pairAdapterYn]")).setData(json.useYnRows).setFormat(codeName3OptionFormat).rendering();
			// 연관 어댑터 그룹명
			new makeOptions("CODE","NAME").setObj($("select[name=linkedAdapterGroup]")).setFormat(codeName3OptionFormat).setNoValueInclude(true).setNoValue("","없음").setData(json.adapterRows).rendering();

			if(key == "")
			{
				$("input[name=REFCLSNAME]").val(json.refClsName);	// 어댑터 신규 입력할 때 참조 클래스명 default setting.
				setSearchable(selectName);	// 콤보에 searchable 설정
				// 신규 입력 시 기본적으로 대외기관코드 필드 표시
				$(".osidinstinoCell").show();
				$("#syscdRow").show();
				// [추가 2026-01-13] 신규 입력 시 비동기 여부 기본값 '사용안함(0)' 설정
				$("select[name=pairAdapterYn]").val("0");
			}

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
	if (!isDetail) return ;
	
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'DETAIL'
		    , ADPTRBZWKGROUPNAME : key
		    },
		success:function(json){
			debugger;
			var detail = json;
			var adapters = json.adapters;
			var prop = json.adapters[0].adapterProps;
			
			//어댑터 리스트 카운트
			adaptersCnt = adapters.length;
			if(adaptersCnt > 0){
				$("#adaptersCnt").text("- "+adaptersCnt+" 개");
			}
			
			prptyDomain = json.dInfo;
						//도메인 정보
		
			//adapterGroup
			$("input[name=ADPTRBZWKGROUPNAME]").attr('readonly',true);
			
			var moniTmp = "";
			var org_adptNickNm = "";
			var osidinstiYn = "N";
			
			$("#detail input,#detail select").each(function(){
				var name = $(this).attr('name').toUpperCase();

				if (name == 'MONICONDIYN') {
					return;
				}
				
				$(this).val(detail[name]);
				
				//컬럼TYPE CHAR 빈값일경우 trim 처리 ( 대외기관번호,OSIDINSTITELNO 대외기관전화번호)
				if(name == 'OSIDINSTINO' || name == 'OSIDINSTITELNO'){
					if (detail[name]) {
						$(this).val(detail[name].trim());
					}
				}
				
				if(name == 'OSIDINSTINO2'){
					$('input[name=OSIDINSTINO2]').val($('input[name=OSIDINSTINO]').val());
				}
				
				//모니터링 조건설정
				if(name == 'MONICNDNCTNT'){
					moniTmp = detail[name];
				}
				
				//어댑터별칭
				if(name == 'ADPTRNICKNAME'){
					org_adptNickNm = detail[name];
				}
				
				//대외기관여부
				if(name == 'OSIDINSTIYN'){
					osidinstiYn = detail[name];
				}
				
			});
			
			//어댑터별칭
			$("input[name=ORGADPTRNICKNAME]").val(org_adptNickNm);
			
			inputdstcdChk($("input[name=INPUTDSTCD]").val());
			//모니터링 조건설정 set
/* 			if(moniTmp != ""){
				moniTmp = moniTmp.split(",");
				if(moniTmp[0]=="N"){
					$("input:radio[name=MONICONDIYN]").eq(0).attr("checked",true);
				}else{
					$("input:radio[name=MONICONDIYN]").eq(1).attr("checked",true);
				}
				
				$("select[name=MONIOPTION]").val(moniTmp[1]);
				$("input[name=STARTHHMM]").val(moniTmp[2]);
				$("input[name=ENDHHMM]").val(moniTmp[3]);
			}
			
			//모니터링 조건설정
			if($("select[name=MONIUSEYN]").val() == "N"){
				//$("select[name=MONICNDNCTNT]").val("EVERY");
				//$(".conditionYn").attr("disabled",true);
			} */
			
			//대외기관 여부
			/* if(osidinstiYn =="Y"){
				$("input[name=OSIDINSTITELNO]").attr("readonly",false);
				$("input[name=OSIDINSTIBZWKRSEMPNAME]").attr("readonly",false);
			}else{
				$("input[name=OSIDINSTITELNO]").attr("readonly",true);
				$("input[name=OSIDINSTIBZWKRSEMPNAME]").attr("readonly",true);
			} */

			// 대외기관 여부에 따라 대외기관코드/시스템코드 필드 표시 설정
			// 대외기관코드와 시스템코드 모두 항상 표시
			$("input[name=OSIDINSTINO]").closest('tr').show();
			$("#syscdRow").show();

			//adapter
			if (adapters.length > 0){
				$("#adapter input,#adapter select").not('select[name=ADAPTERLIST]').each(function(){
					var name = $(this).attr('name').toUpperCase();
					$(this).val(adapters[0][name]);
				});
				//addoption
				new makeOptions("PRPTYGROUPNAME","PRPTYGROUPNAME").setObj($("select[name=ADAPTERLIST]")).setData(adapters).rendering();
				for(var i=0;i<adapters.length;i++){
					submitData[adapters[i]["PRPTYGROUPNAME"]]=adapters[i];
				}
			}
			//prop 
			$("#grid")[0].addJSONData(prop);
			
			setSearchable(selectName);	// 콤보에 searchable 설정
			setSearchable(linkedAdapterGroup);
		},
		error:function(e){
			alert(e.responseText);
		}
	});


}

function mltplFormatter (cellvalue, options,rowObject){


 	if(rowObject.DMNKND != null && rowObject.DMNKND != "" && rowObject.DOMAINTYPE != null){	
 		if(rowObject.DOMAINTYPE.toUpperCase() == "SELECT"){
			return setSelectCombo(rowObject);
		}else if(rowObject.DOMAINTYPE.toUpperCase() == "RADIO"){
			var val= setRadio(rowObject);
			return val;
		}else if(rowObject.DOMAINTYPE.toUpperCase() == "CHECK"){
			return setCheckbox(rowObject);
		}else{
			return cellvalue;
		}
	}else{ 
		if(cellvalue === undefined || cellvalue == null){
			return '';	 
		}
		cellvalue = cellvalue.replace(/[ ]/g,'&nbsp;');
		return cellvalue;
	}
	//return '<pre>'+cellvalue + '</pre>';
}

function mltplUnFormatter (cellvalue, options,rowObject){
	var name = (rowObject.PRPTYGROUPNAME==null?"":rowObject.PRPTYGROUPNAME)+"_"+rowObject.PRPTYNAME;
	name = name.replace(/[.\:\{\}\+]/g,'');		
	//name 에는 . {} 못들어가서 제거
	if(rowObject.DMNKND != null && rowObject.DMNKND != "" && rowObject.DOMAINTYPE != null){
 		if(rowObject.DOMAINTYPE.toUpperCase() == "SELECT"){
			return $("select[name="+name+"] option:selected").val();
		}else if(rowObject.DOMAINTYPE.toUpperCase() == "RADIO"){
			//return setRadio(rowObject);
		}else if(rowObject.DOMAINTYPE.toUpperCase() == "CHECK"){
			//return setCheckbox(rowObject);
		}else{
			return cellvalue;
		}	
		
	}
	else{
		return cellvalue.replace(/&nbsp;/g,' ');
	}	
}

function setSelectCombo(rows){
	var domainName = rows.DMNKND;
	var value = rows.PRPTY2VAL;
	var result="";

	var data = prptyDomain[domainName].data;
	if(data == null || data.length == 0){  
		console.log("도메인명 : "+domainName +" 코드 조회 안됨"); 
				
	} 
	var name = (rows.PRPTYGROUPNAME==null?"":rows.PRPTYGROUPNAME)+"_"+rows.PRPTYNAME;
	name = name.replace(/[.\:\{\}\+]/g,'');
	result='<select name="'+name+'" style="width:100%">';
	//result += '<option value=""></option>';
	for(var idx=0;idx < data.length; idx++){
		if(data[idx].CODE == value)
			result += '<option value="'+ data[idx].CODE+'" selected>'+data[idx].NAME +'</option>';
		else
			result += '<option value="'+ data[idx].CODE+'">'+data[idx].NAME +'</option>';
	}

	result +='</select>';	

	return result;
}
function setRadio(rows){
	var domainName = rows.DMNKND;
	var value = rows.PRPTY2VAL;
	var result="";

	var data = prptyDomain[domainName].data;
	if(data == null || data.length == 0){  
		console.log("도메인명 : "+domainName +" 코드 조회 안됨"); 
	} 
	var name = (rows.PRPTYGROUPNAME==null?"":rows.PRPTYGROUPNAME)+"_"+rows.PRPTYNAME;
	name = name.replace(/[.\:\{\}\+]/g,'');

	for(var idx=0;idx < data.length; idx++){
		if(data[idx].CODE == value){
			result += '<input type="radio" name="'+name+'" value="'+ data[idx].CODE+'"  checked>'+data[idx].NAME+" ";
			lastRadioVal[name] = value;
		}else{
			result += '<input type="radio" name="'+name+'" value="'+ data[idx].CODE+'" >'+data[idx].NAME+" ";
		}
	}

	return result;
}

function setCheckbox(rows){

	var domainName = rows.DMNKND;
	var value = rows.PRPTY2VAL;
	var result="";
	
	var data = prptyDomain[domainName].data;
	if(data == null || data.length == 0){  
		console.log("도메인명 : "+domainName +" 코드 조회 안됨"); 
	} 
	var name = (rows.PRPTYGROUPNAME==null?"":rows.PRPTYGROUPNAME)+"_"+rows.PRPTYNAME;
	name = name.replace(/[.\:\{\}\+]/g,'');

	
	for(var idx=0;idx < data.length; idx++){
		if(data[idx].CODE == value)
			result += '<input type="checkbox" name="'+name+'" value="'+ data[idx].CODE+'" checked>'+data[idx].NAME+" ";
		else
			result += '<input type="checkbox" name="'+name+'" value="'+ data[idx].CODE+'">'+data[idx].NAME+" ";
	}

	return result;
}
//도메인 타입이 null이면 조건체크 중에 에러 발생해서 공백으로 치환
function nullFormatter(cellvalue, options, rowData){
	if(cellvalue === undefined || cellvalue == null || cellvalue ==='NULL'){
		cellvalue='';
	}
	return cellvalue;
}
function inputdstcdChk(inputdstcd){
	// 대외기관코드와 시스템코드 모두 항상 표시
	$(".osidinstinoCell").show();
	$("#syscdRow").show();

	// 대외기관코드 버튼 항상 활성화
	$("#btn_search").prop("disabled", false);
	$("#btn_add").prop("disabled", false);
}
function gridRendering(){
	$('#grid').jqGrid({
		datatype:"local",
	    editurl : "clientArray",
		loadonce: true,
		rowNum: 10000,
		autoencode:false,
		colNames:['<%=localeMessage.getString("adapterDetail.prptyGroupName")%>',
                  '<%=localeMessage.getString("adapterDetail.prptyName")%>',
                  '<%=localeMessage.getString("adapterDetail.prpty2Val")%>', 
                  '<%=localeMessage.getString("adapterDetail.prptydesc")%>',
                  '<%=localeMessage.getString("adapterDetail.dmnkNd")%>',
                  '<%=localeMessage.getString("adapterDetail.domainType")%>'
                  ],
		colModel:[
				{ name : 'PRPTYGROUPNAME' , align:'left' , hidden: true },
				{ name : 'PRPTYNAME'  	  , width: 70    , align:'left'  },
				{ name : 'PRPTY2VAL'      , width: 70    , align:'left' , title:false, editable: true, formatter:mltplFormatter, unformatter:mltplUnFormatter},
				{ name : 'PRPTYDESC'	  , width: 300    , align:'left'},
				{ name : 'DMNKND'	  	  , hidden:true},
				{ name : 'DOMAINTYPE'	  , hidden:true, formatter:nullFormatter}
				],
        jsonReader: {
             repeatitems:false
        },	   
        loadComplete : function (data) {
		
        },
        gridComplete : function(){
			//라디오 버튼의 해제 기능
			$(":radio").unbind("click");
			$("input[type=radio]").bind('click',function(){
				var name = $(this).attr('name');	
				var lastVal = lastRadioVal[name];
				if(lastVal == $(this).val()){
					$(this).attr('checked',false);
					lastRadioVal[name]= ''; 
				}else{
					lastRadioVal[name]= $(this).val();
				}     
								
			});  
			
			//프라퍼티 정보 tooltip 적용
			var rows = $(this).getDataIDs();
	    	for( var i= 0; i < rows.length; i++){
	    	 var tooltip = $(this).getCell(rows[i],'PRPTYDESC');
	    	 $("#grid").setCell(rows[i],'PRPTYNAME','','',{'title':tooltip}); 
	    	}
        },
	    onSelectRow: function(rowid,status){
	    	var rowData = $(this).getRowData(rowid);
	    	var domainName = rowData.DMNKND;
	    	var domainType = rowData.DOMAINTYPE;
	    	if(domainType.toUpperCase() == 'SELECT' || domainType.toUpperCase() == 'CHECK' || domainType.toUpperCase() == 'RADIO') return;

	    	if (lastsel2 !=undefined){
	            if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
	        	  $("#grid").saveRow(lastsel2,false,"clientArray");
				}
	    	}
	    	
	        $('#grid').restoreRow(lastsel2);       
	        $('#grid').editRow(rowid,true);
	       
	       //도메인 지정
	        if(domainName != null && domainName != "" && prptyDomain[domainName] != null && prptyDomain[domainName] !="")
	        	$("input[name=PRPTY2VAL]").inputmask(prptyDomain[domainName]["info"].DOMAINVAL,{'autoUnmask':true});
	        	
	        var val = $('input[name=PRPTY2VAL]').val();
	        $('input[name=PRPTY2VAL]').val(val.replace(/&nbsp;/g,' '));	//Html Text --> Inputbox Text : &nbsp --> ' '	   
	        lastsel2=rowid;
	    },        
        onSortCol : function(){
        	return 'stop';	//정렬 방지
        },         
	    height: '300',
		autowidth: true,
		viewrecords: true
	});	
	resizeJqGridWidth('grid','content_middle','1000');
}

var submitData = {};
var lastsel2;
$(document).ready(function() {	
	var returnUrl = getReturnUrlForReturn();

	$("button,select[name=ADAPTERLIST]").click(function(){
		if($("#grid tr#" + lastsel2).attr("editable") == 1){ //editable=1 means row in edit mode
          $("#grid").saveRow(lastsel2,false,"clientArray");
		}
	});
	
	var key ="${param.adptrBzwkGroupName}";
	key = decodeURIComponent(key);
	
	if (key != "" && key !="null"){
		isDetail = true;
	}
	gridRendering();	
	init(key,detail);

	$("#btn_modify").click(function(){
		if (!isValid()) return;
	
		// 수정 할 때만 confirm 실행.
		if(isDetail)
		{
			var r = confirm("<%=localeMessage.getString("adapterDetail.checkMsg4")%>");
			if (r == false) return;
		}
		
		/* //모니터링 사용여부설정  EX) N,EVERY,0000,2359
		var moniCndnCtNt = "";
		var idx = "";
		idx = $("input:radio[name='MONICONDIYN']:checked").index();
		
		if(idx =="1"){
			moniCndnCtNt += "N";
		}else{
			moniCndnCtNt += "Y";
		}
		moniCndnCtNt += "," + $("select[name=MONIOPTION]").val();
		moniCndnCtNt += "," + $("input[name=STARTHHMM]").val().replace(":","");
		moniCndnCtNt += "," + $("input[name=ENDHHMM]").val().replace(":",""); 
		$("input:hidden[name=MONICNDNCTNT]").val(moniCndnCtNt);*/
		
		
		//공통부만 form으로 구성
		var postData = $('#ajaxForm').serializeArray();
		
		postData.push({ name: "ADAPTERDATA" , value:JSON.stringify(submitData)});
		
		//TAS어댑터여부 null
		if($("select[name=TESTMASTERYN]").val() == null){
			postData.push({ name: "TESTMASTERYN" , value:""});
		}

		//EAI서버구분코드
		if($("select[name=EAISEVRDSTCD]").val() == null){
			postData.push({ name: "EAISEVRDSTCD" , value:""});
		}

		//DR대상 어댑터여부
		if($("select[name=DRADPTRYN]").val() == null){
			postData.push({ name: "DRADPTRYN" , value:""});
		}

		//시스템 코드
		if($("select[name=SYSCD]").val() == null){
			postData.push({ name: "SYSCD" , value:""});
		}

		//IN/OUT pair Adapter 사용 여부
		if($("select[name=pairAdapterYn]").val() == null){
			postData.push({ name: "pairAdapterYn" , value:""});
		} 
		
		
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
				if(args.status=="error"){
					alert("<%=localeMessage.getString("common.intizMsg")%>"+args.message);
				}else{
					alert("<%=localeMessage.getString("common.saveMsg")%>");
					goNav(returnUrl);//LIST로 이동
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		}); 
	});
	$("#btn_clone,#btn_clone_new").click(function(){
		var newAdapterGroupName = $("input[name=NEWADPTRBZWKGROUPNAME]");	// 복제할 어댑터 그룹명
		if (!isValid())return;
		
		var flag = $(this).attr("id");
		
		// 복제할 어댑터 그룹명이 입력되었는지 체크.
		if(newAdapterGroupName.val() == "")
		{
			if(flag == 'btn_clone'){
				alert("<%=localeMessage.getString("adapterDetail.checkRequierd3")%>");
			}else{
				alert("<%=localeMessage.getString("adapterDetail.checkRequierd6")%>");
			}
			newAdapterGroupName.focus();
			return;
		}
		
		
		//공통부만 form으로 구성
		var postData = $('#ajaxForm').serializeArray();
		
		//TAS어댑터여부 null
		if($("select[name=TESTMASTERYN]").val() == null){
			postData.push({ name: "TESTMASTERYN" , value:"0"});
		}

		//EAI서버구분코드
		if($("select[name=EAISEVRDSTCD]").val() == null){
			postData.push({ name: "EAISEVRDSTCD" , value:""});
		}

		//DR대상 어댑터여부
		if($("select[name=DRADPTRYN]").val() == null){
			postData.push({ name: "DRADPTRYN" , value:""});
		}

		//시스템 코드
		if($("select[name=SYSCD]").val() == null){
			postData.push({ name: "SYSCD" , value:""});
		}

		//IN/OUT pair Adapter 사용 여부
		if($("select[name=pairAdapterYn]").val() == null){
			postData.push({ name: "pairAdapterYn" , value:""});
		}

		//복제인지 신규인지 체크
		if(flag == 'btn_clone'){
			postData.push({ name: "CLONEYN" , value:"Y"});
		}
		
		postData.push({ name: "ADAPTERDATA" , value:JSON.stringify(submitData)});
		postData.push({ name: "cmd" , value:"CLONE"});
		
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(args){
				alert("<%=localeMessage.getString("common.croneMsg")%>");
				//goNav(returnUrl);//LIST로 이동
				var key = $("input[name=NEWADPTRBZWKGROUPNAME]").val();
				//init(key,detail);
				var url2 = url_view;
	            url2 += '?cmd=DETAIL';
	            url2 += '&menuId='+'${param.menuId}';
	            url2 += '&adptrBzwkGroupName='+key;
	            goNav(url2); 
			},
			error:function(e){
				if (e.responseText != null) {
					try {
						alert(JSON.parse(e.responseText).errorMsg);	
					} catch (e) {
						alert(error);
					}
				}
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
					if(args.status=="error"){
						alert("<%=localeMessage.getString("common.intizMsg")%>"+args.message);
					}else{
						alert("<%=localeMessage.getString("common.deleteMsg")%>");
						goNav(returnUrl);//LIST로 이동
					}			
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
	$("input[name=ADPTRBZWKNAME]").keyup(function(key){
		$("input[name=PRPTYGROUPNAME]").val($(this).val());
		$("input[name=PRPTYGROUPDESC]").val("어댑터 프라퍼티 : "+$(this).val());
	});

	$("select[name=ADAPTERLIST]").change(function(){
		if (!($(this).val() == null || $(this).val() == undefined || $(this).val() == "")){
			var adapter = submitData[$(this).val()];
			$("#adapter input,#adapter select").not('select[name=ADAPTERLIST]').each(function(){
				var name = $(this).attr('name').toUpperCase();
				$(this).val(adapter[name]);
			});
			$("#grid")[0].addJSONData(adapter.adapterProps);
		}else{
			$("#adapter input,#adapter select").not('select[name=ADAPTERLIST]').each(function(){
				$(this).val("");
			});
			var ids = $("#grid").getDataIDs();
			for(var i=0;i<ids.length;i++){
				$("#grid").jqGrid('setCell',ids[i],'PRPTY2VAL',null);
			}

		}
	});
	
	$("select[name=EAIBZWKDSTCD]").change(function(){

		$("input[name=OSIDINSTINO]").val("");
		$("input[name=OSIDINSTINO2]").val("");
		$("input[name=ADPTRINSTICODE]").val("");
		$("select[name=SYSCD]").val("");

		$.ajax({
			type : "POST",
			url:url,
			dataType:"text",
			data:{cmd: 'DETAIL_BIZ_INPUTDSTCD'
			     , eaibzwkdstcd : $('select[name=EAIBZWKDSTCD]').val()
			},
			success:function(inputdstcd){
				inputdstcdChk(inputdstcd);
				$("input[name=INPUTDSTCD]").val(inputdstcd);

			},
			error:function(e){
				alert(e.responseText);
			}
		});

	});
	
	$("#btn_pop_new").click(function(){
		// 어댑터명 입력 확인
		if($("input[name=ADPTRBZWKNAME]").val() == ""){
			alert("<%=localeMessage.getString("adapterDetail.checkRequierd4")%>");
			return;
		}
		// 어댑터 리스트 중복 체크
		var isDuplication = false;
		$("select[name=ADAPTERLIST] option").each(function(){
			if ($(this).val() == $("input[name=ADPTRBZWKNAME]").val()){
				isDuplication = true;
			}
		});
		if (isDuplication){
			alert("<%=localeMessage.getString("adapterDetail.checkMsg1")%>");
			return;
		}
		//어댑터 목록 추가
		var key = $("input[name=ADPTRBZWKNAME]").val();
		var str = new makeOptions("CODE","NAME").setData(key,key).getOption();
		$("select[name=ADAPTERLIST]").append(str);
		$("select[name=ADAPTERLIST]").val(key);
		submitData[key]=""; 
		localSave();
		chkAdapterCnt('add');
		
	});
	$("#btn_pop_modify").click(function(){
		//
		var isDuplication = false;
		$("select[name=ADAPTERLIST] option").each(function(){
			if ($(this).val() == $("input[name=ADPTRBZWKNAME]").val()){
				isDuplication = true;
			}
		});
		if (!isDuplication){
			alert("<%=localeMessage.getString("adapterDetail.checkMsg2")%>");
			return;
		}
		localSave();
		
	});	
	$("#btn_pop_delete").click(function(){
		//
		var isDuplication = false;
		$("select[name=ADAPTERLIST] option").each(function(){
			if ($(this).val() == $("input[name=ADPTRBZWKNAME]").val()){
				isDuplication = true;
			}
		});
		if (!isDuplication){
			alert("<%=localeMessage.getString("adapterDetail.checkMsg3")%>");
			return;
		}
		//어댑터 목록 삭제
		var key = $("input[name=ADPTRBZWKNAME]").val();
		$("select[name=ADAPTERLIST] option[value='"+key+"']").remove();
		delete submitData[key];
		$("select[name=ADAPTERLIST]").trigger("change");
		
		chkAdapterCnt('del');
		
		alert("화면상에서 저장되었습니다.\n상단 수정버튼을 이용하여 모든 정보를 저장해 주세요.");
		//Only the screen has been saved. Click the modify button on the top to save all info.
	});	
	$("#btn_pop_initialize").click(function(){
		//data 초기화
		$("#adapter input,#adapter select").not('select[name=ADAPTERLIST]').each(function(){
			$(this).val("");
		});
		var ids = $("#grid").getDataIDs();
		for(var i=0;i<ids.length;i++){
			$("#grid").jqGrid('setCell',ids[i],'PRPTY2VAL',null);
		}
	});
	$("select[name=ADPTRCD],select[name=ADPTRIODSTCD]").change(function(){
		if ($('select[name=ADPTRCD]').val()=="") return;
		if ($('select[name=ADPTRIODSTCD]').val()=="") return;
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_PROP'
			     , adptrCd : $('select[name=ADPTRCD]').val()
			     , adptrIoDstcd : $('select[name=ADPTRIODSTCD]').val()
			},
			success:function(json){
			
				prptyDomain = json.dInfo;
				//$("#grid").trigger("reloadGrid");
				$("#grid")[0].addJSONData(json);
				
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});
	
 	$("#btn_search").click(function(){
			var key = "";
			var args = new Object();
	    	args['eaibzwkdstcd'] = $("select[name=EAIBZWKDSTCD]").val();
	    	var url = '<c:url value="/onl/admin/service/companyMan.view" />';
		    url = url + "?cmd=POPUP";
		    var ret = showModal(url,args,800,1300, function(arg){
		    	var args = null;
		        if(arg == null || arg == undefined ) {//chrome
		            args = this.dialogArguments;
		            args.returnValue = this.returnValue;
		        } else {//ie
		            args = arg;
		        }
		        if( !args || !args.returnValue ) return;
		         
		        var ret = args.returnValue;
		        
		        osidinstiSet(ret);
		    });
		
	});
 	
 	$("#btn_add").click(function(){
			var key = "";
			var args = new Object();
	    	args['eaibzwkdstcd'] = $("select[name=EAIBZWKDSTCD]").val();
	    	args['companyCode'] = $("input[name=OSIDINSTINO]").val();
	    	var url = '<c:url value="/onl/admin/service/companyMan.view" />';
		    url = url + "?cmd=DETAILPOPUP";
		    var ret = showModal(url,args,800,1300, function(arg){
		    	var args = null;
		        if(arg == null || arg == undefined ) {//chrome
		            args = this.dialogArguments;
		            args.returnValue = this.returnValue;
		        } else {//ie
		            args = arg;
		        }
		        if( !args || !args.returnValue ) return;
		         
		        var ret = args.returnValue;
		        osidinstiSet(ret);
		    });
	});
 	
    $("#btn_pop_validate").click(function(){
		validateName();
	});	
	
	$("#btn_searchnick").click(function(){
		var nickPrefix = extractNickNamePrefix();
		if(nickPrefix.length < 5) {
			alert("<%=localeMessage.getString("adapterDetail.checkRequierd1")%>")
			return;
		}
		
		if($("input[name=ADPTRNICKNAME]").val().trim() !='') {
			alert("<%=localeMessage.getString("adapterDetail.checkRequierd5")%>");  //The adapter alias entered exists.
			$("input[name=ADPTRNICKNAME]").select();
			return;
		}
		
		$.ajax({  
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_NICKNAME'
			     , NICKNAME : nickPrefix
			},
			success:function(json){
				var nickname = json.NICKNAME;
				$("input[name=ADPTRNICKNAME]").val(nickname);
			},
			error:function(e){
				alert(e.responseText);
			}
		});
		
	});
	
	buttonControl(isDetail);
	titleControl(isDetail);
	
	//모니터링 사용여부 
	$("select[name=MONIUSEYN]").change(function(){
		var moniUseYn = $(this).val();
		
		if(moniUseYn == "Y"){
			$(".conditionYn").attr("disabled",false);
			//$("input[name=MONICONDIYN]").prop("disabled",true);
		}else{
			$(".conditionYn").attr("disabled",true);
			//$("input[name=MONICONDIYN]").prop("disabled",true);
		}
	});
	
	//대외기관여부
	$("select[name=OSIDINSTIYN]").change(function(){
		var osidinstiYn = $(this).val();

		// 대외기관코드와 시스템코드 모두 항상 표시
		$("input[name=OSIDINSTINO]").closest('tr').show();
		$("#syscdRow").show();

		if(osidinstiYn =="Y"){
			// 대외기관인 경우
			$("input[name=OSIDINSTITELNO]").attr("readonly",false);
			$("input[name=OSIDINSTIBZWKRSEMPNAME]").attr("readonly",false);
		}else{
			// 대외기관이 아닌 경우
			$("input[name=OSIDINSTITELNO]").attr("readonly",true);
			$("input[name=OSIDINSTIBZWKRSEMPNAME]").attr("readonly",true);
		}
	});
	
	//대외기관정보 DB만 수정
<%-- 	$("#btn_update").click(function(){
		// Modify the info to DB only. proceed?
		if (confirm("해당 어댑터의 정보를 DB만 변경합니다. \n수정하시겠습니까? ") != true) 
			return;
		
		//모니터링 사용여부설정  EX) N,EVERY,0000,2359
		var moniCndnCtNt = "";
		var idx = "";
		idx = $("input:radio[name='MONICONDIYN']:checked").index();
		
		if(idx =="1"){
			moniCndnCtNt += "N";
		}else{
			moniCndnCtNt += "Y";
		}
		moniCndnCtNt += "," + $("select[name=MONIOPTION]").val();
		moniCndnCtNt += "," + $("input[name=STARTHHMM]").val().replace(":","");
		moniCndnCtNt += "," + $("input[name=ENDHHMM]").val().replace(":","");
		$("input:hidden[name=MONICNDNCTNT]").val(moniCndnCtNt);
		
		
		var postData = $('#ajaxForm').serializeArray();
		
		//EAI서버구분코드
		if($("select[name=EAISEVRDSTCD]").val() == null){
			postData.push({ name: "EAISEVRDSTCD" , value:""});
		}
		
		//DR대상 어댑터여부
		if($("select[name=DRADPTRYN]").val() == null){
			postData.push({ name: "DRADPTRYN" , value:""});
		} 
		
		postData.push({ name: "cmd" , value:"UPDATE_OSIDINSTIINFO"});
		
		 $.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(json){
				alert("<%=localeMessage.getString("adapterDetail.alert1")%>");
				
				var key = $("input[name=ADPTRBZWKGROUPNAME]").val();
				var url2 = url_view;
	            url2 += '?cmd=DETAIL';
	            url2 += '&menuId='+'${param.menuId}';
	            url2 += '&adptrBzwkGroupName='+key;
	            goNav(url2); 
			},
			error:function(e){
				alert(e.responseText);
			}
		}); 
	}); --%>

	$("#btn_json_export").click(function () {
		const uri = url + '?cmd=DETAIL_EXPORT_TO_JSON';
		const params = new URLSearchParams();
		params.append('adapterGroupName', key);

		downloadFiles(uri, params);

		return false;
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
               <button type="button" class="cssbtn" id="btn_json_export" level="W" status="DETAIL,NEW"><i class="material-icons">download</i> <%=localeMessage.getString("button.exportJson")%></button>
					<button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i> <%= localeMessage.getString("button.delete") %></button>
					<button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i class="material-icons">save</i> <%= localeMessage.getString("button.modify") %></button>
					<button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %></button>
<%-- 					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" status="DETAIL"/>				 --%>
<%-- 					<img src="<c:url value="/img/btn_modify.png"/>" alt="" id="btn_modify" level="W" status="DETAIL,NEW" />				 --%>
<%-- 					<img src="<c:url value="/img/btn_previous.png"/>" alt="" id="btn_previous" level="R" status="DETAIL,NEW"/> --%>
				</div>
				<div class="title_adptdetail"><%=localeMessage.getString("adapterDetail.title6")%></div>						
				<form id="ajaxForm">
					<div class="table_row_title"><%=localeMessage.getString("adapterDetail.title2")%></div>
					<span style="color:blue;"><%=localeMessage.getString("adapterDetail.namingRule1")%></span><br>
					<span style="color:blue;"><%=localeMessage.getString("adapterDetail.namingRule2")%></span><br>
					<span style="color:blue;"><%=localeMessage.getString("adapterDetail.namingRule3")%></span>
				<%
					String adptrBzwkGroupName = request.getParameter("adptrBzwkGroupName");
					if(adptrBzwkGroupName != null && adptrBzwkGroupName.length() > 0) {
				%>					
					<table id="detail" class="table_row"  cellspacing="0" >
						<tr level="W" >
							<td colspan="4">
								<input type="text" name="NEWADPTRBZWKGROUPNAME" style="width:200px;"> 
<%-- 								<img id="btn_clone" src="<c:url value="/img/btn_clone1.png" />" level="W" status="DETAIL" class="btn_img"/>	 --%>
<%-- 								<img id="btn_clone_new" src="<c:url value="/img/btn_pop_new.png" />" level="W" status="DETAIL,NEW" class="btn_img" />	 --%>
								<button type="button" class="cssbtn smallBtn2" id="btn_clone" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL"><i class="material-icons">content_copy</i><%= localeMessage.getString("button.clone2") %></button>
								<button type="button" class="cssbtn smallBtn2" id="btn_clone_new" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%= localeMessage.getString("button.new") %></button>
								 &nbsp;<span style="color:blue;">※ <%=localeMessage.getString("adapterDetail.cloneMsg1")%> &nbsp; ※ <%=localeMessage.getString("adapterDetail.cloneMsg2")%></span>
							</td>
						</tr>
					</table>	
<%
	}
%>					
					<table id="detail" class="table_row"  cellspacing="0"  >
						<tr>
							<th width="15%"><%=localeMessage.getString("adapterDetail.adptrbzwkgroupname")%></th>
							<td width="35%" ><input type="text" name="ADPTRBZWKGROUPNAME" style="width:calc(100% - 65px);"/>
<%-- 							<img id="btn_pop_validate" src="<c:url value="/img/btn_pop_validate.png" />" class="btn_img"  level="W" status="DETAIL,NEW" /> --%>
							<button type="button" class="cssbtn smallBtn2" id="btn_pop_validate" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">check_circle</i><%= localeMessage.getString("button.valdt") %></button>
							</td>
							<th width="15%"><%=localeMessage.getString("adapterDetail.eaibzwkdstcd")%></th>
							<td width="35%">
								<div class="select-style">
									<select name="EAIBZWKDSTCD" ></select> 
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.adptrmsgptrncd")%></th>
							<td >
								<div class="select-style">
									<select name="ADPTRMSGPTRNCD"></select>
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.adptruseyn")%></th>
							<td >
								<div class="select-style">
									<select name="ADPTRUSEYN"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.sndrcvhmslogyn")%></th>
							<td >
								<div class="select-style">
									<select name="SNDRCVHMSLOGYN"></select>
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.adptriodstcd")%></th>
							<td >
								<div class="select-style">
									<select name="ADPTRIODSTCD"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.adptrcd")%></th>
							<td >
								<div class="select-style">
									<select name="ADPTRCD"></select> 
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.adptrmsgdstcd")%></th>
							<td >
								<div class="select-style">
									<select name="ADPTRMSGDSTCD"></select> 
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.msgencode")%></th>
							<td>
								<div class="select-style">
									<select name="MSGENCODE"></select>
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.refclsname")%></th>
							<td><input type="text" name="REFCLSNAME"/> 
								<input type="hidden" name="KESAUSEYN" value="0"/>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.spcfcluuseyn")%></th>
							<td >
								<div class="select-style">
									<select name="SPCFCLUUSEYN"></select>
								</div>
							</td>
							<th class="osidinstinoCell"><%=localeMessage.getString("adapterDetail.osidinstino")%></th>
							<td class="osidinstinoCell">
								<input type="text" name="OSIDINSTINO" style="width:10%" readonly="readonly"/>
								<input type="hidden" name="INPUTDSTCD" style="width:10%" readonly="readonly"/>
<%-- 								<img src="<c:url value="/img/btn_pop_search.png"/>" alt="" id="btn_search" level="R" status="DETAIL,NEW" class="btn_img" style="width:10%"/> --%>
								<button type="button" class="cssbtn smallBtn2" id="btn_search" style="vertical-align:middle; font-weight:bold; width:10%;" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%= localeMessage.getString("button.search") %></button>
								<button type="button" class="cssbtn smallBtn2" id="btn_add" style="vertical-align:middle; font-weight:bold; width:16%;" level="R" status="DETAIL,NEW"><i class="material-icons">add</i><%= localeMessage.getString("button.orgInfoAdd") %></button>
							</td>
						</tr>
						<tr id="syscdRow">
							<th>비동기 여부</th>
							<td>
								<div class="select-style">
									<select name="pairAdapterYn"></select>
								</div>
							</td>
							<th>시스템 코드</th>
							<td>
								<div class="select-style">
									<select name="SYSCD"></select>
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.testmasteryn")%></th>
							<td>
								<div class="select-style">
									<select name="TESTMASTERYN"></select>
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.companycodedata")%></th>
							<td>
								<input type="text" name="COMPANYCODEDATA"/>
							</td>
						</tr>
						<tr>
<%-- 							<th><%=localeMessage.getString("adapterDetail.adptrInstiCode")%></th> --%>
<!-- 							<td> -->
<!-- 								<input type="text" name="ADPTRINSTICODE"   style="width:10%" readonly> -->
<!-- 								<input type="text" name="ADPTRINSTINAME"   style="width:77%" readonly> -->
<%-- 								<img src="<c:url value="/img/btn_pop_search.png"/>" alt="" id="btn_search" level="R" status="DETAIL,NEW" class="btn_img" style="width:10%"/> --%>
<!-- 							</td> -->
							<th width="15%"><%=localeMessage.getString("adapterDetail.adptrbzwkgroupdesc")%></th>
							<td width="35%">
								<input type="text" name="ADPTRBZWKGROUPDESC">
							</td>
							<%-- <th><%=localeMessage.getString("adapterDetail.bidinterface")%></th>
							<td>
								<input type="text" name="BIDINTERFACE"/>
							</td> --%>
						</tr>
					<c:if test="${param.serviceType.endsWith('GW')}">
						<tr>
							<th><%=localeMessage.getString("adapterDetail.linkedAdapterGroup")%></th>
							<td>
								<div class="select-style">
									<select name="linkedAdapterGroup"></select>
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.sameSessionYn")%></th>
							<td>
								<div class="select-style">
									<select name="sameSessionYn"></select>
								</div>
							</td>
						</tr>
</c:if>
					</table>
						<!--부가 정보  -->
					<div class="table_row_title">
						<table><tr>
							<td class="table_row_title">
								<%=localeMessage.getString("adapterDetail.additional")%>
							</td>
							<%-- <td>
								<button type="button" class="cssbtn smallBtn2" id="btn_update" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button>
							</td> --%>
							<td>&nbsp;<span style="color:black;"><%=localeMessage.getString("adapterDetail.additionalText")%></span></td><td>&nbsp;</td>
						</tr></table>		
					</div>
					<table id="detail" class="table_row"  cellspacing="0"  >
						<tr>
							<th><%=localeMessage.getString("adapterDetail.osidinstiName")%></th>
							<td>
								<input type="text" name="OSIDINSTINO2"   style="width:10%" readonly>
								<input type="text" name="ADPTRINSTICODE"   style="width:50%" readonly>
								<%-- <button type="button" class="cssbtn smallBtn2" id="btn_search" style="vertical-align:middle; font-weight:bold; width:10%;" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%= localeMessage.getString("button.search") %></button> --%>
							</td>
							<th style="width:180px;"><%=localeMessage.getString("adapterDetail.osidinstiyn")%></th>
							<td style="width:505px;">
								<div class="select-style">
									<select name="OSIDINSTIYN"></select>
								</div>
							</td>
						</tr>
						<tr>
							
							<th style="width:160px;"><%=localeMessage.getString("adapterDetail.osidinstibzwkrsempname")%></th>
							<td><input type="text" name="OSIDINSTIBZWKRSEMPNAME" readonly="readonly"/> </td>
							<th style="width:180px;"><%=localeMessage.getString("adapterDetail.osidinstitelno")%></th>
							<td>
								<input type="text" name="OSIDINSTITELNO" readonly="readonly"/> 
							</td>
						</tr>
						<%-- <tr>
							<th><%=localeMessage.getString("adapterDetail.moniuseyn")%></th>
							<td >
								<div class="select-style">
									<select name="MONIUSEYN"></select>
								</div>
							</td>
							<td colspan="2"><!--모니터링 조건설정 -->
								<input type="hidden" name="MONICNDNCTNT" />
								<input type="radio"  name="MONICONDIYN" value="N" checked/> <%=localeMessage.getString("adapterDetail.noSetting")%>
								<input type="radio"  name="MONICONDIYN" value="Y" /> <%=localeMessage.getString("adapterDetail.optionSetting")%>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.monioption")%></th>
							<td >
								<div class="select-style">
									<select name="MONIOPTION" class="conditionYn" ></select>
								</div>
							</td>
							<td colspan="2">
								<input type="text" name="STARTHHMM" value="00:00" maxlength="4" size="8" style="width:100px;border:1px solid #ebebec;">
								~
								<input type="text" name="ENDHHMM" value="23:59" maxlength="4" size="8" style="width:100px; border:1px solid #ebebec;">
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.dradptryn")%></th>
							<td>
								<div class="select-style">
									<select name="DRADPTRYN"></select>
								</div>
							</td>
							<th><%=localeMessage.getString("adapterDetail.cirnumber")%></th>
							<td>
								<input type="text" name="CIRNUMBER" style="width:80%;"> <span style="color:black;">&nbsp;( , <%=localeMessage.getString("adapterDetail.additionalText2")%>)</span> 
							</td>
							
						</tr> --%>
					</table>
					</form>
					
					<div class="table_row_title">
						<table><tr>
							<td class="table_row_title">
								<%=localeMessage.getString("adapterDetail.title3")%>
							</td>
							<td>&nbsp;</td>
							<td><span style="color:black;" id="adaptersCnt"></span></td><td>&nbsp;</td>
						</tr></table>		
					</div> 
					
					<!-- 어댑터-->
					<table id="adapter" class="table_row"  cellspacing="0"  >
						<tr>
							<th width="15%"><%=localeMessage.getString("adapterDetail.title5")%></th>
							<td colspan="3">
								<div class="select-style" style="display:inline-block; width:calc(100% - 250px);">
								<select name="ADAPTERLIST"></select> 
								</div>								
<%-- 								 <img id="btn_pop_new" src="<c:url value="/img/btn_pop_new.png" />" level="W" status="DETAIL,NEW" class="btn_img" /> --%>
<%-- 								 <img id="btn_pop_modify" src="<c:url value="/img/btn_pop_modify.png" />" level="W" status="DETAIL,NEW" class="btn_img" /> --%>
<%-- 								 <img id="btn_pop_delete" src="<c:url value="/img/btn_pop_delete.png" />" level="W" status="DETAIL,NEW" class="btn_img" /> --%>
<%-- 								 <img id="btn_pop_initialize" src="<c:url value="/img/btn_pop_initialize.png" />" level="W" status="DETAIL,NEW" class="btn_img" /> --%>
								 <button type="button" class="cssbtn smallBtn2" id="btn_pop_new" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%= localeMessage.getString("button.new") %></button> 
								 <button type="button" class="cssbtn smallBtn2" id="btn_pop_modify" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">save</i><%= localeMessage.getString("button.modify") %></button> 
								 <button type="button" class="cssbtn smallBtn2" id="btn_pop_delete" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %></button> 
								 <button type="button" class="cssbtn smallBtn2" id="btn_pop_initialize" style="vertical-align:middle; font-weight:bold;" level="W" status="DETAIL,NEW"><i class="material-icons">restart_alt</i><%= localeMessage.getString("button.reset") %></button> 
							</td>
						</tr>
						<tr>
							<th width="15%"><%=localeMessage.getString("adapterDetail.adptrbzwkname")%></th>
							<td width="35%"><input type="text" name="ADPTRBZWKNAME"/> </td>
							<th width="15%"><%=localeMessage.getString("adapterDetail.eaisevrinstncname")%></th>
							<td width="35%">
								<div class="select-style">
								<select name="EAISEVRINSTNCNAME"></select> 
								</div>
							</td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.lstnerclsname")%></th><td colspan="3"><input type="text" name="LSTNERCLSNAME"/> </td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.testclsname")%></th><td colspan="3"><input type="text" name="TESTCLSNAME"/> </td>
						</tr>
						<tr>
							<th><%=localeMessage.getString("adapterDetail.adptrdesc")%></th><td colspan="3"><input type="text" name="ADPTRDESC"/> </td>
						</tr>
						<tr style="display:none" >
							<th><%=localeMessage.getString("adapterDetail.prptygroupname")%></th><td colspan="3"><input type="text" name="PRPTYGROUPNAME"/> </td>
						</tr>
						<tr style="display:none" >
							<th><%=localeMessage.getString("adapterDetail.prptygroupdesc")%></th><td colspan="3"><input type="text" name="PRPTYGROUPDESC"/> </td>
						</tr>
					</table>
					<div class="table_row_title"><%=localeMessage.getString("adapterDetail.title4")%></div> <!-- Adapter Property Info -->
					
					<!-- grid -->
					<table id="grid" ></table>
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
	</body>
</html>

