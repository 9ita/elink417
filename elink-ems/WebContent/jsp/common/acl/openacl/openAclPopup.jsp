<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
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
var url    = '<c:url value="/common/acl/openacl/openAcl.json" />';

var userId = window.dialogArguments["userId"];
var userName = window.dialogArguments["userName"];

//SM 직원여부
var isSMjob = false;
//현장대리인정보
var spotprxyname = '';
var spotprxyempid = '';

//팀장리스트
function getBossList(userId){
	
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_BOSS_LIST',userId: userId},
		success:function(json){
			
			new makeOptions("CODE","NAME").setObj($("select[name=getBossList]")).setNoValueInclude(true).setNoValue("", "선택하지 않음").setData(json.bossList).setFormat(codeName3OptionFormat).rendering();

			if(json.secondBrnYn == 'Y'){
				$("#secondBrcn").text("(파견부서)");
			}
			
			//은행 SM일 경우 현장대리인 문구 출력
			if (userId.substr(0,1) == "T"){
				isSMjob = true;
				getAgentList(userId);
			}
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
	
}

//현장 대리인 가져오기 은행 SM일 경우 현장대리인 문구 출력
function getAgentList(userId){
	
	$.ajax({  
		type : "POST",
		url:url,
		dataType:"json",
		data:{cmd: 'LIST_AGENT_LIST',userId: userId},
		success:function(json){
			var boss = json.agentList;
			
			if(boss.length > 0){
				spotprxyname = boss[0].BOSSNAME;
				spotprxyempid = boss[0].BOSSNUM;
			}
			
			//은행 SM일 경우 현장대리인 문구 출력
			$("#spotprxyName").text(spotprxyname);
			$("#smAgentTxt").css("display","block");		
		},
		error:function(e){
			alert(e.responseText);
		}
	});
	
	
}

//결재팀장선택
function isValid(){
	if($("select[name=getBossList]").val() == ""){
		alert("결재 팀장을 선택해 주세요!");
		$("select[name=getBossList]").focus();
		return false;
	}
	
	return true;
}

// 업무코드를 추가 및 삭제 할 때 validation 체크
function isGridValid(gridName)
{
	var gridCnt	= 0;
	
	gridCnt = $(gridName).jqGrid("getGridParam", "selarrrow").length;
	if(gridCnt <= 0)
	{
		alert("<%= localeMessage.getString("userPop.checkRequierd1") %>");
		return false;
	}
	
	return true;
}


//RM06권한있음   그리드 조회
function loadGrid2()
{
	var gridPostData = getSearchForJqgrid("cmd","LIST_USER_BIZ"); //jqgrid에서는 object 로
	gridPostData["userId"] = userId;
	gridPostData["targetGridYn"] = "Y";
	
	$('#grid2').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url, 
		loadui: "disable",
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("eaiMsg.bizCode") %> ',
                  '<%= localeMessage.getString("unifbwk.bizName") %>',
                  'CHK'
                  ],
		colModel:[
				{ name : 'BIZCODE'   , align:'left'		,key:true	,sortable:false  },
				{ name : 'BIZNAME'   , align:'left'  },
				{ name : 'CHK'   , hidden:true  }
				],
        jsonReader: {
             repeatitems:false
        },	          
	    autoheight: true,
	    height: $("#container").height(),
	    height: 280,
		autowidth: true,
		viewrecords: true,
		gridview: true,						// jqGrid의 성능 향상 - treeGrid, subGrid, afterInsertRow event의 경우 제외.
		scroll: true,						// 스크롤 사용여부 설정.(default: false)
		rowNum : 10000,						// Grid에 표시될 레코드 수 설정 (-1은 조회된 데이터 전부 그리드에 셋팅).
		multiselect : true,
		gridComplete:function (d){
		},
		onSelectRow: function(rowId){
			// 선택된 row로 이동
			$("#"+$("#targetGrid2").jqGrid("getGridParam", "selrow")).focus();
		}
	});
}

function gridAdd(srcGrid,tarGrid){
	if(!isGridValid("#"+srcGrid)) return;
	
	var targetRowId = $("#"+tarGrid).getRowData();
	
	var rowId = $("#"+tarGrid).getGridParam("reccount");
	var newRowid = rowId+1;
	//선택된 grid data
	var selRowIds = $("#"+srcGrid).jqGrid('getGridParam', 'selarrrow');
	
	var isFound = false;
	if(targetRowId.length > 0){  //targetGrid 에 이미 존재하는지 체크
		for(var i=0;i<selRowIds.length;i++) {
			var selectRowData = $("#"+srcGrid).jqGrid('getRowData', selRowIds[i]);
			isFound = false;
			for(var k=0;k<targetRowId.length;k++){
				var tarBiz = targetRowId[k]['BIZCODE'];
				if(selectRowData['BIZCODE'] == tarBiz) {
					isFound = true;
					break;
				}
			}
			
			if(isFound == false) {
				$("#"+tarGrid).jqGrid("addRowData",selRowIds[i],selectRowData, 'last');
				newRowid++;
			}
		}
		
	}else{
		for(var i=0;i<selRowIds.length;i++){
			var selectRowData = $("#"+srcGrid).jqGrid('getRowData', selRowIds[i]);
			
			$("#"+tarGrid).jqGrid("addRowData",selRowIds[i],selectRowData, 'last');
			newRowid++;
		}
	}
	
	//체크박스해제
	$("#"+srcGrid).jqGrid("resetSelection");
}

function gridRemove(tarGrid){
	if(!isGridValid("#"+tarGrid)) return;
	
	var targetGridCnt	= $("#"+tarGrid).getGridParam("reccount");
	//선택된 grid data
	var selRowIds = $("#"+tarGrid).jqGrid('getGridParam', 'selarrrow');
	var delRow = selRowIds.length;
	//if(selRowIds.length < 1) return;
	
	for(var i=delRow-1 ; i>=0 ; i--){
		
		$("#"+tarGrid).jqGrid("delRowData",selRowIds[i]);
	}
}


$(document).ready(function() {
	
	getBossList(userId);
	
	// 전체 업무코드 조회
	var gridPostData = getSearchForJqgrid("cmd","LIST_USER_BIZ"); //jqgrid에서는 object 로 
	gridPostData["userId"] = userId;
	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		url: url,
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("eaiMsg.bizCode") %> ',
                  '<%= localeMessage.getString("unifbwk.bizName") %>',
                  'CHK'
                  ],
		colModel:[
				{ name : 'BIZCODE'   , align:'left'	,sortable:false  },
				{ name : 'BIZNAME'   , align:'left'  },
				{ name : 'CHK'   , align:'left' 	,hidden:true }
				],
        jsonReader: {
             repeatitems:false
        },	          
	    autoheight: true,
	    height: $("#container").height(),
	    height: 280,
		autowidth: true,
		viewrecords: true,
		gridview: true,						// jqGrid의 성능 향상 - treeGrid, subGrid, afterInsertRow event의 경우 제외.
		scroll: true,						// 스크롤 사용여부 설정.(default: false)
		rowNum : 10000,						// Grid에 표시될 레코드 수 설정 (-1은 조회된 데이터 전부 그리드에 셋팅).
		multiselect : true,

		loadComplete:function (d){
			var colModel = $(this).getGridParam("colModel");
			for(var i = 0 ; i< colModel.length; i++){
				$(this).setColProp(colModel[i].name, {sortable : false});
			}
		},
        loadError: function (jqXHR, textStatus, errorThrown) {
    	},
		gridComplete:function (d){
		},
	});
	
	$('#targetGrid').jqGrid({
		datatype:"json",
		loadui: "disable",
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("eaiMsg.bizCode") %> ',
                  '<%= localeMessage.getString("unifbwk.bizName") %>',
                  'CHK'
                  ],
		colModel:[
				{ name : 'BIZCODE'   , align:'left'		,key:true	,sortable:false  },
				{ name : 'BIZNAME'   , align:'left'  },
				{ name : 'CHK'   , hidden:true  }
				],
        jsonReader: {
             repeatitems:false
        },	          
	    autoheight: true,
	    height: $("#container").height(),
	    height: 280,
		autowidth: true,
		viewrecords: true,
		gridview: true,						// jqGrid의 성능 향상 - treeGrid, subGrid, afterInsertRow event의 경우 제외.
		scroll: true,						// 스크롤 사용여부 설정.(default: false)
		rowNum : 10000,						// Grid에 표시될 레코드 수 설정 (-1은 조회된 데이터 전부 그리드에 셋팅).
		multiselect : true,
		gridComplete:function (d){
		},
		onSelectRow: function(rowId){
		}
	});
	
	$('#targetGrid2').jqGrid({
		datatype:"json",
		loadui: "disable",
		postData : gridPostData,
		colNames:['<%= localeMessage.getString("eaiMsg.bizCode") %> ',
                  '<%= localeMessage.getString("unifbwk.bizName") %>',
                  'CHK'
                  ],
		colModel:[
				{ name : 'BIZCODE'   , align:'left'		,key:true	,sortable:false  },
				{ name : 'BIZNAME'   , align:'left'  },
				{ name : 'CHK'   , hidden:true  }
				],
        jsonReader: {
             repeatitems:false
        },	          
	    autoheight: true,
	    height: $("#container").height(),
	    height: 280,
		autowidth: true,
		viewrecords: true,
		gridview: true,						// jqGrid의 성능 향상 - treeGrid, subGrid, afterInsertRow event의 경우 제외.
		scroll: true,						// 스크롤 사용여부 설정.(default: false)
		rowNum : 10000,						// Grid에 표시될 레코드 수 설정 (-1은 조회된 데이터 전부 그리드에 셋팅).
		multiselect : true,
		gridComplete:function (d){
		},
		onSelectRow: function(rowId){
		}
	});
	
	//업무권한 있는 Grid
	loadGrid2();
	
	
	$("#btn_close").click(function(){
		window.close();
	});
	
	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST_USER_BIZ"); //jqgrid에서는 object 로
		postData["userId"] = userId; 
		$("#grid").setGridParam({ postData: postData ,page : "1"  }).trigger("reloadGrid");
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	//결재
	$("#btn_insert").click(function(){
		//결재팀장선택
		if (!isValid()) return;
		
	 	if (confirm("결재를 진행하시겠습니까? ") != true)
		return; 
	 	
		//업무코드추가
		var addData = $("#targetGrid").getRowData();
		var addBizCodeData = new Array();
		
		for ( var i = 0; i < addData.length; i++) {
			addBizCodeData.push(addData[i]);
		}
		
		//업무코드삭제
		var delData = $("#targetGrid2").getRowData();
		var delBizCodeData = new Array();
		
		for ( var i = 0; i < delData.length; i++) {
			delBizCodeData.push(delData[i]);
		}
		
		if(addBizCodeData.length == 0 && delBizCodeData.length == 0){
			alert("선택된 업무코드가 없습니다.");
			return;
		}
		
		//결재팀장
		var bzwkspvsr = $("#bossList option:checked").text().trim();
		bzwkspvsr = bzwkspvsr.replace("[","").replace("]","").split(" ");
		
		var bzwkspvsrempid = bzwkspvsr[0].trim();
		var bzwkspvsrname = bzwkspvsr[1].trim();
		
		var postData = new Array();
		postData.push({	name : "userid"    	  	   ,value : userId});
		postData.push({	name : "username"    	   ,value : userName});
		postData.push({	name : "bzwkspvsrname"	   ,value : bzwkspvsrname}); //업무책임자명
		postData.push({	name : "bzwkspvsrempid"	   ,value : bzwkspvsrempid}); //업무책임자직원번호내용
		if(isSMjob){ //SM 직원일경우
			postData.push({	name : "spotprxyname"	   ,value : spotprxyname}); //현장대리인명
			postData.push({	name : "spotprxyempid"	   ,value : spotprxyempid}); //현장대리인직원번호내용
			postData.push({	name : "pyaccyn"	       ,value : "h"}); 
		}else{
			postData.push({	name : "spotprxyname"	   ,value : ''}); //현장대리인명
			postData.push({	name : "spotprxyempid"	   ,value : ''}); //현장대리인직원번호내용
			postData.push({	name : "pyaccyn"	       ,value : "N"}); 
		}
		postData.push({	name : "cmd"	   		   ,value : "TRANSACTION_USER_ACL"}); 
		postData.push({	name : "addGridData"	   ,value : JSON.stringify(addBizCodeData) });
		postData.push({	name : "delGridData"	   ,value : JSON.stringify(delBizCodeData) });
		
		$.ajax({
			type : "POST",
			url:url,
			data:postData,
			success:function(){
				alert("<%= localeMessage.getString("common.saveMsg") %>");
				$("#btn_close").click();
			},
			error:function(e){
				alert(e.responseText);
			}
		});
	});

	$("#btn_close").click(function(){
		window.returnValue = "ok";
		window.close();
	});
	buttonControl();
	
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
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />	
					<img src="<c:url value="/img/btn_biz_new.png"/>" alt="" id="btn_insert" level="R" />	
					<img id="btn_close" src="<c:url value="/img/btn_close.png"/>"         level="R" status="DETAIL,NEW"/>
				</div>
				<div class="title">사용자별 업무 코드 맵핑 <span class="tooltip">업무코드 선택후  [권한변경] 클릭시 승인요청됩니다.</span></div>
				<table class="search_condition" cellspacing=0; id="ajaxForm">
					<tbody>
						<tr>
							<th style="width:180px;"><%=localeMessage.getString("eaiMsg.bizCode")%></th>
							<td>
								<input type="text" name="searchBzwkName" value="${param.searchBzwkName}">
							</td>	
						</tr>	
						<tr>
							<th style="width:180px;">결재팀장<span id="secondBrcn"></span> 선택</th>
							<td>
								<div class="select-style">
									<select name="getBossList" id ="bossList">										
									</select>
								</div>
							</td>	
						</tr>
					</tbody>
				</table>
			<!-- SM 인력 문구 -->	
			<span id="smAgentTxt" style="color:black;display:none;">&nbsp;※신청자의 담당 현장대리인 ( <font color="red"><span id ="spotprxyName"></span></font> )의 결재 이후 담당팀장에게 결재선이 넘어갑니다</span>
			<br>	
			<div class="table_row_title">[권한추가]&nbsp;&nbsp;<span style="color:blue;font-size:small">* 권한부여되지 않은 업무코드입니다. 업무코드 선택후 [>] 클릭해주세요.</span></div>
<!-- 				<table><tr> -->
<!-- 					<td> -->
<!-- 						[권한추가] -->
<!-- 					</td> -->
<!-- 					<td width="10px">&nbsp;</td> -->
<!-- 					<td> -->
<!-- 						<span id = "errorYn"></span> -->
<!-- 					</td> -->
<!-- 				</tr></table> -->
			
			<table width="100%">
			<tr>
				<td width="50%">
					<div id="grid_div"><table id="grid" ></table></div>
				</td>
				<td>
					<input type=button onclick="gridAdd('grid','targetGrid')"; value=">" style="width:40px"/><br><br>
					<input type=button onclick="gridRemove('targetGrid')"; value="<" style="width:40px"/><br><br>
				</td>
				<td width="50%">
					<div id="targetGrid_div"><table id="targetGrid" ></table></div>
				</td>
			</tr>
			</table> 
			<br>
			<div class="table_row_title">[권한삭제]&nbsp;&nbsp;<span style="color:blue;font-size:small">* 권한부여되어있는 업무코드입니다. 업무코드 선택후 [>] 클릭해주세요.</span></div>
			<table width="100%">
			<tr>
				<td width="50%">
					<div id="grid_div"><table id="grid2" ></table></div>
				</td>
				<td>
					<input type=button onclick="gridAdd('grid2','targetGrid2')"; value=">" style="width:40px"/><br><br>
					<input type=button onclick="gridRemove('targetGrid2')"; value="<" style="width:40px"/><br><br>
				</td>
				<td width="50%">
					<div id="targetGrid_div2"><table id="targetGrid2" ></table></div>
				</td>
			</tr>
			</table> 
				<div id="pager"></div>
				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->	
		<!-- button -->

	</body>
</html>

