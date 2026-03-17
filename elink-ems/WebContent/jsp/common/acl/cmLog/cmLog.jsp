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

<script>

var url      = '<c:url value="/common/acl/cmLog/cmLog.json" />';
var url_view = '<c:url value="/common/acl/cmLog/cmLog.view" />';

$(document).ready(function() {
   
   $.when(init()).done(function(a1, a2, a3, a4) {
      
      init_grid();
      
   });
   
   $("#btn_search").click(function() {
      var postData = getSearchForJqgrid("cmd","LIST");
      var startCreateTime = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"") + $("input[name=searchStartHHMM]").val();
      var endCreateTime = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"") + $("input[name=searchEndHHMM]").val();
      postData['searchStartTime'] = startCreateTime;
      postData['searchEndTime'] = endCreateTime;
      $("#grid").setGridParam({ postData: postData, page : "1" }).trigger("reloadGrid");
   });
   
   $("[name^=search]").keydown(function(key){
      if (key.keyCode == 13){
         $("#btn_search").click();
      }
   });
   
   $("#startDatepicker").datepicker();
   $("#endDatepicker").datepicker();
   
   buttonControl();
   
});

function init() {
   
   return $.ajax({
      url : url,
      type : "POST",
      data : {
         cmd : "LIST_INIT_COMBO"
      },
      dataType : "json",
      success : function(response) {
         
         new makeOptions("CODE","NAME").setObj($("select[name=searchApplCd]")).setNoValueInclude(true).setNoValue("","전체").setData(response.bzwkNameCombo).setFormat(codeName3OptionFormat).rendering();
         new makeOptions("CODE","NAME").setObj($("select[name=searchServiceType]")).setNoValueInclude(true).setNoValue("","전체").setData(response.serviceTypeCombo).setFormat(codeName3OptionFormat).rendering();
         new makeOptions("CODE","NAME").setObj($("select[name=pop_searchServiceType]")).setNoValueInclude(true).setNoValue("","전체").setData(response.serviceTypeCombo).setFormat(codeName3OptionFormat).rendering();
         new makeOptions("CODE","NAME").setObj($("select[name=searchSuccessYn]")).setNoValueInclude(true).setNoValue("","전체").setData(response.ynCombo).rendering();
         new makeOptions("CODE","NAME").setObj($("select[name=searchRollbackYn]")).setNoValueInclude(true).setNoValue("","전체").setData(response.ynCombo).rendering();
         
         setSearchable('searchApplCd');
         
         putSelectFromParam();
         
      },
      error : function(e) {
         alert(e.responseText);   
      }
   });
   
}

function s3Download(objectKey) {
   
   let url_FileDownload = '<c:url value="/common/acl/cmLog/cmLog.json" />?cmd=DETAIL_S3_DOWNLOAD&objectKey='+objectKey+'&serviceType='+sessionStorage["serviceType"];
   
   console.log(url_FileDownload);
   
   /* jQuery 1.12.1 버전에서는 responseType 을 blob으로 사용할 수 없어 fetch로 대체하였습니다. 2023. 08. 23. sunwook */
   fetch(url_FileDownload)
       .then(response => {
           const contentDisposition = response.headers.get('Content-Disposition');
           let filename = 'noname.txt';
           if (contentDisposition) {
               const filenameMatch = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/.exec(contentDisposition);
               if (filenameMatch && filenameMatch[1]) {
                   filename = filenameMatch[1].replace(/['"]/g, '');
               }
           }
           
           return response.blob().then(blob => {
               return { blob, filename };
           });
       })
       .then(({ blob, filename }) => {
           const url = window.URL.createObjectURL(blob);
           const a = document.createElement('a');
           a.href = url;
           a.download = filename;
           document.body.append(a);
           a.click();
           a.remove();
           window.URL.revokeObjectURL(url);
       })
       .catch(error => console.error('Download error:', error));
   
}

function init_grid() {
   
   $("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
   $("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm:ss",{'autoUnmask':true});
   
   $("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").each(function(){
      if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){         
         $(this).val(getToday());
      }
   });
   $("input[name=searchStartHHMM]").each(function(){
      if ($(this).val() == undefined || $(this).val() == null || $(this).val() == "") {
         //$(this).val(getStartTime());
         $(this).val("000000");
      }
   });
   $("input[name=searchEndHHMM]").each(function(){
      if ($(this).val() == undefined || $(this).val() == null || $(this).val() == "") {
         //$(this).val(getEndTime());
         $(this).val("235959");
      }
   });
   
   var gridPostData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
   gridPostData['searchStartTime'] = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"") + $("input[name=searchStartHHMM]").val();
   gridPostData['searchEndTime'] = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"") + $("input[name=searchEndHHMM]").val();
   
   $('#grid').jqGrid({
      datatype : "json",
      mtype : "POST",
      url : url,
      postData : gridPostData,
      colNames:[
         'GUID',
         '서비스타입',
         '어플리케이션코드',
         '배포ID',
         '성공여부',
         '롤백여부',
         '에러메세지',
         '배포시각',
         '배포완료시각'
      ],
      colModel:[
         { name : 'GUID'       , align:'left'       , width:100 },
         { name : 'SERVICE_TYPE' , align:'center'    , width:30 },
         { name : 'APPL_CD'       , align:'center'    , width:40, hidden: true },
         { name : 'DEPLOY_ID'   , align:'center'    , width:30 },
         { name : 'SUCCESS_YN'    , align:'center'    , width:30 },
         { name : 'ROLLBACK_YN'   , align:'center'    , width:30 },
         { name : 'ERROR_MSG'    , align:'left'      , width:300 },
         { name : 'DEPLOY_TIME'    , align:'center'   , width:80 ,
            formatter : (longTime) => {
               let dispTime = "";
               dispTime = dispTime + longTime.substr(0,4) + '-';
               dispTime = dispTime + longTime.substr(4,2) + '-';
               dispTime = dispTime + longTime.substr(6,2) + ' ';
               dispTime = dispTime + longTime.substr(8,2) + ':';
               dispTime = dispTime + longTime.substr(10,2) + ':';
               dispTime = dispTime + longTime.substr(12,2);
               return dispTime;
            }},
         { name : 'DEPLOY_END_TIME'    , align:'center'   , width:80 ,
            formatter : (longTime) => {
               let dispTime = "";
               dispTime = dispTime + longTime.substr(0,4) + '-';
               dispTime = dispTime + longTime.substr(4,2) + '-';
               dispTime = dispTime + longTime.substr(6,2) + ' ';
               dispTime = dispTime + longTime.substr(8,2) + ':';
               dispTime = dispTime + longTime.substr(10,2) + ':';
               dispTime = dispTime + longTime.substr(12,2);
               return dispTime;
            }}
      ],
        jsonReader: {
             repeatitems:false
        },             
        pager : $('#pager'),
      page : '${param.page}',
      rowNum : '${rmsDefaultRowNum }',
       autoheight: true,
       height: $("#container").height(),
      autowidth: true,
      viewrecords: true,
      rowList : eval('[${rmsDefaultRowList}]'),
      gridComplete:function (d){
         var colModel = $(this).getGridParam("colModel");
         for(var i = 0 ; i< colModel.length; i++){
            $(this).setColProp(colModel[i].name, {sortable : false});   //그리드 헤더 화살표 삭제(정렬X)      
         }
      },         
      ondblClickRow: function(rowId) {
         
         var rowData = $(this).getRowData(rowId); 
            var key = rowData['GUID'];
            var servType = rowData['SERVICE_TYPE'];
            var applCd = rowData['APPL_CD'];
            var deployId = rowData['DEPLOY_ID'];
            var rollbackYn = rowData['ROLLBACK_YN'];
            var successYn = rowData['SUCCESS_YN'];
            var errorMsg = escape(rowData['ERROR_MSG']);
            var deployTime = rowData['DEPLOY_TIME'];
            
            var url2 = url_view;
            url2 += '?cmd=DETAIL';
            url2 += '&page='+$(this).getGridParam("page");
            url2 += '&returnUrl='+getReturnUrl();
            url2 += '&menuId='+'${param.menuId }';
         //검색값
            url2 += '&'+getSearchUrl();
            //key값
            url2 += '&guid='+key;
            url2 += '&servType='+servType;
            url2 += '&applCd='+applCd;
            url2 += '&deployId='+deployId;
            url2 += '&rollbackYn='+rollbackYn;
            url2 += '&successYn='+successYn;
            url2 += '&errorMsg='+errorMsg;
            url2 += '&deployTime='+deployTime;
            goNav(url2);
        },
      loadComplete:function (d) {
         var rows = $(this).getDataIDs();
          for( var i= 0; i < rows.length; i++){
             var val = $('#grid').getCell(rows[i],'SUCCESS_YN');
             if(val == 'N'){
                $("#"+rows[i]).find("td").css("background-color","#FFCC99");
             }
          }
      },
        loadError: function (jqXHR, textStatus, errorThrown) {
           var location ='<%=request.getContextPath()%>/';
           comloadError(jqXHR, textStatus, errorThrown ,location);
       }
   });
   
   resizeJqGridWidth('grid','content_middle','1000');

   let popPostBucket = { cmd: 'LIST_BUCKET' };
   
   $('#grid_pop_bucket').jqGrid({
      datatype : "json",
      mtype : "POST",
      url: url,
      postData: popPostBucket,
      colNames:[
         'eTag',
         'key',
         'size',
         'storageClassAsString',
         'lastModified',
         'download'
      ],
      colModel:[
         { name : 'eTag'             , align:'left'    , width:150 },
         { name : 'key'                , align:'left'    , width:80 },
         { name : 'size'               , align:'center', width:50 },
         { name : 'storageClassAsString' , align:'center', width:80 },
         { name : 'lastModifiedLong'    , align:'center', width:80, 
            formatter : (longTime) => {
               let date = new Date(longTime);
               date.setHours(date.getHours()+9);
               return date.toISOString().replace('T', ' ').substring(0, 19);
            } 
         },
         { name : 'fileDownloadBtn'      , align:'center', width: 80, 
            formatter: (cellvalue, options, rowObject) => {
               var rowId = options["rowId"];
               return "<img id='btn_pop_download' name='img_"+rowId+"' src=<c:url value='/images/bt/pop_download.gif' /> />";
            } 
          }
      ],
        jsonReader: {
             repeatitems:false
        },             
        //pager : $('#pager_pop'),
      page : 1,
      rowNum : '${rmsDefaultRowNum }',
       autoheight: true,
       height: 450,
      autowidth: true,
      viewrecords: true,
      rowList : eval('[${rmsDefaultRowList}]'),
      gridComplete:function (d){
         var colModel = $(this).getGridParam("colModel");
         for(var i = 0 ; i< colModel.length; i++){
            $(this).setColProp(colModel[i].name, {sortable : false});   //그리드 헤더 화살표 삭제(정렬X)      
         }
      },
        loadError: function (jqXHR, textStatus, errorThrown) {
           var location ='<%=request.getContextPath()%>/';
           comloadError(jqXHR, textStatus, errorThrown ,location);
       },
       onSelectRow: function(rowid,status) {
          let objectKey = $(this).jqGrid('getRowData', rowid).key;
         $("img[name=img_" + rowid + "]").click(function() {
            var name = $(this).attr("name");
            var rowId = name.split("_")[1];
            s3Download(objectKey);
         });
      }
   });
   
   $("#btn_bucket_pop").click(function() {
      modal_pop.style.display = "block";
      $("#content_modal_flag").hide();
      $("#content_modal_bucket").show();
      jQuery("#grid_pop_bucket").jqGrid( 'setGridWidth', $("#content_modal_bucket").width());
   });
   
   $("#btn_bucket_pop_search").click(function() {
      
      let popBucketPost = {
            cmd: 'LIST_BUCKET'
      }
      
      $("#grid_pop_bucket").setGridParam({ postData: popBucketPost, page : "1", url : url }).trigger("reloadGrid");
   });
   
   $("[name^=pop]").keydown(function(key){
      if (key.keyCode == 13){
         $("#btn_search_pop").click();
      }
   });
   
   var modal = document.getElementById("modal_pop");
   window.onclick = function(event) {
      if(event.target == modal) {
         modal.style.display = "none";
      }
   }
   
   $(window).on('resize.jqGrid', function () {
         jQuery("#grid_pop").jqGrid( 'setGridWidth', $("#content_modal_flag").width());
      });
   
   $(window).on('resize.jqGrid', function () {
         jQuery("#grid_pop_bucket").jqGrid( 'setGridWidth', $("#content_modal_bucket").width());
      });
   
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
         <div class="title">
            <span>인터페이스 배포 로그정보</span>
         </div>
         <div class="search_wrap">
            <button type="button" class="cssbtn" id="btn_bucket_pop" level="W"><i class="material-icons">cloud</i> Bucket</button>
            <button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
         </div>
         <table class="search_condition" cellspacing=0;>
            <tbody>
               <tr>
                  <th style="width: 10%;">서비스타입</th>
                  <td style="width: 15%;">
                     <div class="select-style">
                        <select name="searchServiceType" value="${param.searchServiceType}" ></select>
                     </div>
                  </td>
                  <th style="width: 10%;">배포ID</th> 
                  <td style="width: 15%;">
                     <input type="text" name="searchDeployId" value="${param.searchDeployId}" >
                  </td>
                  <th style="width: 10%;">성공여부</th>
                  <td style="width: 30%;">
                     <div class="select-style">
                        <select name="searchSuccessYn" value="${param.searchSuccessYn}" ></select>
                     </div>
                  </td>
               </tr>
               <tr>
                  <th>파일명</th>
                  <td colspan="3"><input type="text" name="searchResourceName" value="${param.searchResourceName}" ></td>
                  <th>배포시각</th>
                  <td>
                     <input type="text" name="searchStartYYYYMMDD" id="startDatepicker" value="${param.searchStartYYYYMMDD }" readonly="readonly" size="10" style="width:100px;"> 
                     <input type="text" name="searchStartHHMM" value="" size="8" style="width:100px;" value="${param.searchStartHHMM }" >
                     ~<input type="text" name="searchEndYYYYMMDD" id="endDatepicker" value="${param.searchEndYYYYMMDD }" size="10" readonly="readonly" style="width:100px;">
                     <input type="text" name="searchEndHHMM" value="" size="8" style="width:100px;" value="${param.searchEndHHMM }" >
                     <input type="hidden" name="searchStartTime"> 
                     <input type="hidden" name="searchEndTime">
                  </td>
               <tr>
            </tbody>
         </table>
         
         <table id="grid" width="100%"></table>
         <div id="pager"></div>
      
      </div><!-- end content_middle -->
      <div id="modal_pop" class="modal">
         <div id="modal-content" class="modal-content">
            <div id="content_modal_bucket" class="content_middle" style="width: 100%; margin-top: 0px; padding: 20px;">
               <div class="title">
                  <span>AWS S3 Bucket</span>
               </div>
               <div class="search_wrap">
                  <button type="button" class="cssbtn" id="btn_bucket_pop_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
               </div>
               <table id="grid_pop_bucket" width="100%"></table>
            </div>
         </div>
      </div>   
   </div><!-- end right_box -->
</body>
</html>