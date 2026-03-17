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
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<script language="javascript" >

var url      = '<c:url value="/bat/admin/batchSystemInfo/batchSystemInfoMan.json" />';
var url_view = '<c:url value="/bat/admin/batchSystemInfo/batchSystemInfoMan.view" />';

var roleString	= "<%=SessionManager.getRoleIdString(request)%>";
var devSvr		= <%=SystemUtil.isDevServer()%>;
var prdSvr		= <%=SystemUtil.isProdServer()%>;
var stgSvr		= <%=SystemUtil.isStagingServer()%>;
var svrType		= '';

	function init( callback ) {
		
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
				new makeOptions("PRPTYID","PRPTYDETAIL").setObj($("select[name=searchBatSysCode]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				setSearchable('searchBatSysCode');
				if (typeof callback === 'function') {
					callback();
				}
			},
			error:function(e){
				alert(e.responseText);
			}
		});
		
	}

	function detail(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		
 		if("${param.searchBatSysCode}" != "") {
 			postData["searchBatSysCode"]="${param.searchBatSysCode}";
	 		$("select[name=searchBatSysCode]").val(postData["searchBatSysCode"]).attr("selected","selected");
 		}
 		if("${param.searchBatchType}" != "") {
 			postData["searchBatchType"]="${param.searchBatchType}";
	 		$("select[name=searchBatchType]").val(postData["searchBatchType"]).attr("selected","selected");
 		}
 		if("${param.searchThisMsgUseYn}" != "") {
 			postData["searchThisMsgUseYn"]="${param.searchThisMsgUseYn}";
	 		$("select[name=searchThisMsgUseYn]").val(postData["searchThisMsgUseYn"]).attr("selected","selected");
 		}
		$("#grid").setGridParam({ url:url,postData: postData }).trigger("reloadGrid");
	}

	function dateFormater(cellvalue, options, rowObject){
		if (cellvalue==null|| cellvalue==undefined) return "";
		if (cellvalue.trim().length !=4) return "";
		var display = "";
		display=display+cellvalue.substr(0,2)+":";
		display=display+cellvalue.substr(2,2);
	
		return display;
	}	

$(document).ready(function() {	

	if(devSvr) {
		svrType = "stg";
	} else if (stgSvr){
		svrType = "prod";
	} else if (!prdSvr){
		svrType = "dev";
	}
	
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['환경(문자)',
				  '<%=localeMessage.getString("dashMain.ser")%>',
	            '시스템코드',
	            '시스템코드 한글명',
	            '처리유형',    
	            '타겟 DNS',	            
	            '타겟 IP',
	            'AP PORT',
	            '계정 ID',	
	            'AP 타입',
	            'DB JNDI',
	            'DB 이름',
	            'DB PORT',
	            'DB 타입',       
	            '사용여부',
// 	            '계정 PW',
// 	            '파일경로',	            
	            '등록일',
	            '등록자',
	            '수정일',
	            '수정자'
                  ],
		colModel:[
				{ name : 'ENVRDVSNCD'  , align:'center' ,width:50, hidden:true  },
				{ name : 'ENVRDVSNNM'  , align:'center' ,width:75   },
				{ name : 'SYSDVSNCD'  , align:'center' ,width:100    },
				{ name : 'SYSDVSNNM'  , align:'center' ,width:140    },
				{ name : 'USAGNM'  , align:'center' ,width:80    },				
				{ name : 'CNTNDNS'  , align:'center' ,width:200    },		
				{ name : 'CNTNIP'  , align:'center' ,width:120    },
				{ name : 'APPORT'  , align:'center' ,width:80    },
				{ name : 'CNTNID'  , align:'center' ,width:80    },
				{ name : 'FTPTYPE'  , align:'center' ,width:75    },		
				{ name : 'DBJNDI'  , align:'center' ,width:200    },
				{ name : 'DBSID'  , align:'center' ,width:80    },
				{ name : 'DBPORT'  , align:'center' ,width:80    },
				{ name : 'DBTYPE'  , align:'center' ,width:70    },		
					
				{ name : 'USEYN'  , align:'center' ,width:60 ,
					 formatter: function (cellvalue) {
		                 if ( cellvalue == '1' ) {
		                 	return '사용';
                        } else {
                         	return '<span style="color:red">사용안함</span>';
                        }
                     }
				},				
				
// 				{ name : 'CNTNPW'  , align:'center' ,width:80    },
// 				{ name : 'FIXPATH'  , align:'center' ,width:100    },				
				{ name : 'REGDATE'  , align:'center' ,width:80  },
				{ name : 'REGUSERID', align:'left'  ,width:80   },
				{ name : 'MODDATE'  , align:'center', width:80  },
				{ name : 'MODUSERID'    , align:'center', width:80}
				],
        jsonReader: {
             repeatitems:false
        },	          
		pager : $('#pager'),
		
		rowNum : '${rmsDefaultRowNum}',
	    autoheight: true,
	    height: $("#container").height(),
		autowidth: true,
		viewrecords: true,
 		multiselect: true,
		multiboxonly: false,		
		rowList : eval('[${rmsDefaultRowList}]'),
		ondblClickRow: function(rowId) {
			var rowData = $(this).getRowData(rowId); 
            var envRdvsnm = rowData['ENVRDVSNNM'];
            var systemCode =rowData['SYSDVSNCD'];
            var usagnm = rowData['USAGNM'];
            var url2 = url_view;
            url2 = url2 + '?cmd=DETAIL';
            url2 = url2 + '&page='+$(this).getGridParam("page");
            url2 = url2 + '&returnUrl='+getReturnUrl();
            url2 = url2 + '&menuId='+'${param.menuId}';
			//검색값
            url2 = url2 + '&'+getSearchUrl();
            //key값
            url2 = url2 + '&ENVRDVSNNM='+envRdvsnm;
            url2 = url2 + '&sysCode='+systemCode;
            url2 = url2 + '&batType='+usagnm;
            if(usagnm == "AP") {
            	url2 = url2 + '&ftpType=' + rowData['FTPTYPE'];            	
            } else if(usagnm == "DB"){
            	url2 = url2 + '&dbType=' + rowData['DBTYPE'];            	
            } else {
            	alert('배치 대상이 올바르지 않습니다.');
            	return;
            }
            if(rowData['USEYN'] == '사용') 
            	url2 = url2 + '&useyn=' + '사용';
            else
            	url2 = url2 + '&useyn=' + '사용안함';
          
            goNav(url2);
        },
		loadError: function (jqXHR, textStatus, errorThrown) {
      		if(jqXHR.status == 401) {
	        		var location ='<%=request.getContextPath()%>/';
		        	comloadError(jqXHR, textStatus, errorThrown ,location);
		    	}	
    	}
	});
	
	
	resizeJqGridWidth('grid','title','1000');

	$("#btn_search").click(function(){
		var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
		$("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
	});
	$("#btn_new").click(function(){
		var url2 = url_view;
		url2 = url2 + '?cmd=DETAIL';
		url2 = url2 + '&page=1';
		url2 = url2 + '&returnUrl='+getReturnUrl();
        url2 = url2 + '&menuId='+'${param.menuId}';
		//검색값
        url2 = url2 + '&'+getSearchUrl();

        goNav(url2);
	});
	
	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	$("#btn_delete").click(function() {
		
		var id = "grid";
		var data = new Array();
		var chkcnt = 0;
		var ids = $("#grid").jqGrid('getDataIDs');
		for(var i=0;i<ids.length;i++){
			if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
				data.push($("#grid").getRowData(ids[i]));
				chkcnt++;
			}
		}
		
		if(chkcnt == 0){
			alert("삭제 대상을 선택해 주세요");
			return false;
		}
		
		if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;
		var postData = new  Array();
		postData.push({
			name : "cmd",
			value : "LIST_DELETE"
		});
		postData.push({
				name : "delList",
				value : JSON.stringify(data)
			});
		$.ajax({
			type : "POST",
			url : url,
			data : postData,
			success : function(args) {
				alert(data.length+"건의 배치 시스템 정보가 삭제 되었습니다.");
				$("#btn_search").click();
			},
			error : function(e) {
				alert(e.responseText);
			}
		});
	});
	
	
	
	buttonControl();
	init(detail);
	
// 	if(devSvr) {
// 		setBtnHide(roleString, " ", "btn_clone_dev");
// 		setBtnHide(roleString, " ", "btn_clone_prod");
// 		setBtnHide(roleString, "admin", "btn_clone_stg");
// 	} else if (stgSvr){
// 		setBtnHide(roleString, " ", "btn_clone_dev");
// 		setBtnHide(roleString, " ", "btn_clone_stg");
// 		setBtnHide(roleString, "admin", "btn_clone_prod");			
// 	} else if (prdSvr){
// 		setBtnHide(roleString, " ", "btn_clone_stg");
// 		setBtnHide(roleString, " ", "btn_clone_prod");		
// 		setBtnHide(roleString, " ", "btn_clone_dev");
// 	} else {
// 		setBtnHide(roleString, " ", "btn_clone_stg");
// 		setBtnHide(roleString, " ", "btn_clone_prod");		
// 		setBtnHide(roleString, "admin", "btn_clone_dev");
// 	}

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
<%-- 					<img src="<c:url value="/img/btn_clone.png"/>" alt="" id="btn_clone_stg" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_prod.png"/>" alt="" id="btn_clone_prod" level="W" /> --%>
<%-- 					<img src="<c:url value="/img/btn_clone_dev.png"/>" alt="" id="btn_clone_dev" level="W" />				 --%>
					<img src="<c:url value="/img/btn_new.png"/>" alt="" id="btn_new" level="W" />
					<img src="<c:url value="/img/btn_delete.png"/>" alt="" id="btn_delete" level="W" />						
					<img src="<c:url value="/img/btn_search.png"/>" alt="" id="btn_search" level="R" />						
				</div>
				<div class="title">배치시스템 정보관리<span class="tooltip">EAI 배치 시스템에서 사용하는 배치 시스템정보 목록</span></div>
				<table class="search_condition" cellspacing=0;>
					<tbody>
						<tr>
							<th style="width:100px;">시스템코드명</th>
							<td>
								<div class="select-style">
									<select name="searchBatSysCode"  value="${param.searchBatSysCode}">
									</select>
								</div>
							</td>
							<th style="width:100px;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
							<td>
								<div class="select-style">
									<select name="searchBatchType" value="${param.searchBatchType}">
										<option value=""><%=localeMessage.getString("combo.all")%></option>
										<option value="AP">FILE2FILE</option>										
										<option value="DB">DB2DB</option>
									</select>
								</div><!-- end.select-style -->		
							</td>
							<th>사용여부</th>
							<td>
								<div class="select-style">							
								<select name="searchThisMsgUseYn" readonly="readonly" >
									<option value=""><%=localeMessage.getString("combo.all")%></option>
									<option value="1"><%=localeMessage.getString("combo.usey")%></option>
									<option value="0"><%=localeMessage.getString("combo.usen")%></option>
								</select>				
								</div>				
							</td>
						</tr>
					</tbody>
				</table>
				<table id="grid" ></table>
				<div id="pager"></div>				
			</div><!-- end content_middle -->
		</div><!-- end right_box -->				
	</body>	
</html>