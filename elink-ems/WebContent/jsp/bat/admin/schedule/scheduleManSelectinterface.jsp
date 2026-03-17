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

	var url      = '<c:url value="/bat/admin/schedule/scheduleMan.json" />';
	var url_view = '<c:url value="/bat/admin/schedule/scheduleMan.view" />';
	var workGrpCd= window.dialogArguments["workGrpCd"];
	var batchType= window.dialogArguments["batchType"];

	function init( callback ) {
		$.ajax({
			type : "POST",
			url:url,
			dataType:"json",
			data:{cmd: 'LIST_INIT_COMBO'},
			success:function(json){
            new makeOptions("BIZCODE","BIZNAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue('','전체').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
				setSearchable('searchEaiBzwkDstcd');
				/* $("select[name=searchEaiBzwkDstcd]").val(workGrpCd); */
				$("select[name=searchBatchType]").val(batchType);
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
		var postData = getSearchForJqgrid("cmd","LIST_INTERFACE"); //jqgrid에서는 object 로
		$("#grid").setGridParam({ url:url, postData: postData }).trigger("reloadGrid");
		$("select[name=searchEaiBzwkDstcd]").val(workGrpCd).attr("selected","selected");
	}

$(document).ready(function() {	

	init( detail);
	$('#grid').jqGrid({
		datatype:"json",
		mtype: 'POST',
		//url: url,
		//postData : gridPostData,
		colNames:['<%=localeMessage.getString("batInterfaceMan.ifId")%>',
	              '<%=localeMessage.getString("batInterfaceMan.ifName")%>',
	              '사용여부'
	    ],
		colModel:[
				{ name : 'INTFID'   , align:'left'},
				{ name : 'INTFNAME' , align:'left'},
				{ name : 'DELYN'    , align:'center',
				  formatter: function (cellvalue) {
				                 if ( cellvalue == '1' ) {
				                 	return '사용';
                                 } else {
                                  	return '<span style="color:red">사용안함</span>';
                                 }
                              }
				}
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
		multiselect : true,
		rowList : eval('[${rmsDefaultRowList}]'),
	});
	
	
	resizeJqGridWidth('grid','title','1000');

	$("#btn_search").click(function(){
		detail();
	});
	
	$("#btn_close").click(function(){
		window.close();
	});

	$("#btn_input").click(function(){

	    var data = $("#grid").getRowData();
	    if ( data.length < 1 ){
	    	alert('추가할 인터페이스를 조회해 주세요.!');
			return ;
	    }

	    var sel = $("#grid").jqGrid('getGridParam', 'selarrrow');
		if( sel.length < 1 ) {
			alert('추가할 인터페이스를 체크해 주세요.!');
			return ;
		}
		
		var rtn = new Array();
		rtn.push($("select[name=searchEaiBzwkDstcd]").val());
		rtn.push($("select[name=searchBatchType]").val());
		for ( var i=0; i<sel.length;i++){
			rtn.push( data[sel[i]-1]['INTFID'] );
			rtn.push( data[sel[i]-1]['INTFNAME'] );
		}
		
		window.returnValue = rtn;
		window.close();
	});

	$("input[name^=search]").keydown(function(key){
		if (key.keyCode == 13){
			$("#btn_search").click();
		}
	});
	
	buttonControl();
	init( detail);
});
 
</script>
</head>
	<body>
   <div class="popup_box">
      <div class="search_wrap">
         <%-- <img id="btn_input" src="<c:url value="/img/btn_input.png"/>" level="R"/> --%>
         <%-- <img id="btn_search" src="<c:url value="/img/btn_search.png"/>" level="R"/> --%>
         <%-- <img id="btn_close" src="<c:url value="/img/btn_close.png"/>" level="R"/> --%>
         <button type="button" class="cssbtn" id="btn_input" level="R" ><i class="material-icons">add</i> 추가</button>
         <button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>
         <button type="button" class="cssbtn" id="btn_close" level="R" ><i class="material-icons">cancel</i><%= localeMessage.getString("button.close") %></button>
      </div>
      <div class="title">인터페이스 목록 조회</div>
      <div class="table_cmt">검색된 인터페이스 목록를 선택하세요.</div>   
      <table class="search_condition" cellspacing="0">
         <tr>
            <th style="width:15%;"><%=localeMessage.getString("eaiMsg.bizCodeName")%></th>
            <td style="width:25%;">
               <div class="select-style">
                  <select name="searchEaiBzwkDstcd" style="width:100%"></select>
               </div>   
            </td>
            <th style="width:20%;">인터페이스 ID</th>
            <td style="width:30%;">
               <input type="text" name="searchInterfaceID">
            </td>
            <%--<th style="width:20%;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
            <td style="width:30%;">
               <div class="select-style">
                  <select name="searchBatchType" style="width:100%">
                     <option value="">전체</option>
                     <option value="FF">FILE2FILE</option>
                     <option value="DF">DB2FILE</option>
                     <option value="DD">DB2DB</option>
                     <option value="FD">FILE2DB</option>
                  </select>
               </div>
            </td>--%>
         </tr>
      </table>
      <!-- grid -->
      <table id="grid" ></table>
      <div id="pager"></div>
	</div><!-- end right_box -->	
	</body>
</html>