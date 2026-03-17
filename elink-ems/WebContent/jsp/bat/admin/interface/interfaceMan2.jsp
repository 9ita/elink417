<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager"%>
<%@ page import="com.eactive.eai.common.util.SystemUtil"%>
<%@ page import="com.eactive.eai.rms.common.context.MonitoringContext"%>
<%@ page import="com.eactive.eai.rms.common.util.CommonUtil"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
   response.setHeader("Pragma", "No-cache");
   response.setHeader("Cache-Control", "no-cache");
   response.setHeader("Expires", "0");

   MonitoringContext monitoringContext = (MonitoringContext)CommonUtil.getBean(request, "monitoringContext");
   String deployYnStr = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DEPLOY_YN_BY_RMS, "N");
   boolean deployYn = "Y".equalsIgnoreCase(deployYnStr);
   String adminOnlyYnStr = monitoringContext.getStringProperty(MonitoringContext.IOMAP_DEPLOY_YN_BY_ADMIN_ONLY, "Y");
   boolean adminOnly = "Y".equalsIgnoreCase(adminOnlyYnStr);
%>
<html>
<head>
<title></title>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8">
<jsp:include page="/jsp/common/include/css.jsp"/>
<jsp:include page="/jsp/common/include/script.jsp"/>
<link href="<c:url value="/addon/bootstrap-5.3.2/css/bootstrap.min.css"/>" rel="stylesheet"/>
<script src="<c:url value="/addon/bootstrap-5.3.2/js/bootstrap.bundle.min.js"/>"></script>
<!-- FilePond stylesheet -->
<link href="<c:url value="/addon/filepond/filepond.min.css"/>" rel="stylesheet">
<!-- FilePond JavaScript library -->
<script src="<c:url value="/addon/filepond/filepond.min.js"/>"></script>
<!-- FilePond plugin for file validation -->
<script src="<c:url value="/addon/filepond/plugin/filepond-plugin-file-validate-type.min.js"/>"></script>
<script language="javascript" >

var url      = '<c:url value="/bat/admin/interface/interfaceMan2.json" />';
var url_view = '<c:url value="/bat/admin/interface/interfaceMan2.view" />';
var url_file = '<c:url value="/bat/admin/interface/interfaceMan2.file"/>';

var roleString   = "<%=SessionManager.getRoleIdString(request)%>";
var devSvr      = <%=SystemUtil.isDevServer()%>;
var prdSvr      = <%=SystemUtil.isProdServer()%>;
var stageSvr   = <%=SystemUtil.isStagingServer()%>;
var adminOnly   = <%=adminOnly%>;
var svrType      = '';

   function init( callback ) {
      $.ajax({
         type : "POST",
         url:url,
         dataType:"json",
         data:{cmd: 'LIST_INIT_COMBO'},
         success:function(json){
            new makeOptions("CODE","NAME").setObj($("select[name=searchEaiBzwkDstcd]")).setNoValueInclude(true).setNoValue('','<%= localeMessage.getString("combo.all")%>').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();
            //$("select[name=searchEaiBzwkDstcd]").searchable();
            setSearchable("searchEaiBzwkDstcd");
            putSelectFromParam();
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

      // 사용하는 인터페이스만 목록에 출력
      //$("select[name=searchDelYn]").val("").attr("selected","selected");
      
      // setting return parameters
      //$.each(getSearchUrlForReturnArray(), function(key,params) {
      //   $("#ajaxForm input, #ajaxForm select").each(function(){
      //      var name = $(this).attr("name");
      //      var tag  = $(this).prop("tagName").toLowerCase();
      //      var key = params.split('=')[0];
      //      var value = params.split('=')[1];
        //
      //      if ( name == key ) {
      //         if (tag == 'select') {
      //            $(tag+"[name="+name+"]").val(value).attr("selected","selected");
      //         } else if (tag == 'input' ) {
      //            $(tag+"[name="+name+"]").val(value);
      //         }
      //      }
      //   });
      //});
      
      var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
      $("#grid").setGridParam({ url:url,postData: postData, datatype:"json" }).trigger("reloadGrid");
   }

$(document).ready(function() {   

   if(devSvr) {
      svrType = "stg";
   } else if (stageSvr){
      svrType = "prod";
   } else if (!prdSvr){
      svrType = "dev";
   }
   
   $('#grid').jqGrid({
      datatype:"local",
      mtype: 'POST',
      //url: url,
      //postData : gridPostData,
      colNames:[
            '<%=localeMessage.getString("batch.grid.biz")%>',
            '<%=localeMessage.getString("batInterfaceMan.ifId")%>',
            '<%=localeMessage.getString("batInterfaceMan.ifName")%>',
            '<%=localeMessage.getString("batInterfaceMan.ifDesc")%>',
            '<%=localeMessage.getString("batInterfaceMan.batTranType")%>',
            '<%=localeMessage.getString("batInterfaceMan.sndAdptr")%>',
            '<%=localeMessage.getString("batInterfaceMan.intfOwner")%>',
            '<%=localeMessage.getString("batInterfaceMan.eventCallYn")%>',
            '<%=localeMessage.getString("batInterfaceMan.useYn")%>'
                  ],
      colModel:[
            { name : 'WORKGRPCD'        , align:'center' , width:35},
            { name : 'INTFID'            , align:'center' , width:100},
            { name : 'INTFNAME'          , align:'left'   , width:250},
            { name : 'INTFDESC'          , align:'left'   , width:250},
            { name : 'BATCHTYPE'         , align:'center' , width:60 ,
              formatter: function (cellvalue) {
                 if (cellvalue == 'DD') {
                    return 'DB2DB';
                 } else if (cellvalue == 'DF') {
                    return 'DB2FILE';
                 } else if (cellvalue == 'FD') {
                    return 'FILE2DB';
                 } else if (cellvalue == 'FF') {
                    return 'FILE2FILE';
                 } else if (cellvalue == 'DN') {
                    return 'DB2DB-대용량';
                 } else {
                    return cellvalue;
                 }
              }
            },
            { name : 'SNDADPTRCD'        , align:'center' , width:70},
            { name : 'MODUSERID'        , align:'center' , width:55},
            { name : 'EVENTCALLVAL'      , align:'center' , width:55 ,
                 formatter: function (cellvalue) {
                                            if ( cellvalue == '1' ) {
                                                   return '<%=localeMessage.getString("combo.usey")%>';
                                                  } else if ( cellvalue == '0' ) {
                                                     return '<%=localeMessage.getString("combo.usen")%>';
                                                  } else {
                                                        return cellvalue;
                                                  }
                                               }
            },
            { name : 'DELYN'          , align:'center' , width:55 , 
               formatter: function (cellvalue) {
                                                if ( cellvalue == '1' ) {
                                                 return '<%=localeMessage.getString("combo.usey")%>';
                                                  } else {
                                                     return '<span style="color:red"><%=localeMessage.getString("combo.usen")%></span>';
                                                 }
                                              }
            }],
        jsonReader: {
             repeatitems:false
        },             
      pager : $('#pager'),
      page : '${param.page}',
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
            var intfId = rowData['INTFID'];
            var workGrpCd = rowData['WORKGRPCD'];
            var url2 = url_view;
            url2 = url2 + '?cmd=DETAIL';
            url2 = url2 + '&reqCmd=LIST';
            url2 = url2 + '&page='+$(this).getGridParam("page");
            url2 = url2 + '&returnUrl='+getReturnUrl();
            url2 = url2 + '&menuId='+'${param.menuId}';
         //검색값
            url2 = url2 + '&'+getSearchUrl();
            //key값
            url2 = url2 + '&intfId='+intfId;
            url2 = url2 + '&workGrpCd='+workGrpCd;
            goNav(url2);
      },
      loadError: function (jqXHR, textStatus, errorThrown) {
            if(jqXHR.status == 401) {
                 var location ='<%=request.getContextPath()%>/';
                 comloadError(jqXHR, textStatus, errorThrown ,location);
             }   
       }
   });
   
   resizeJqGridWidth('grid','content_middle','1000');

   $("#btn_search").click(function(){
      var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로 
      $("#grid").setGridParam({ postData: postData ,page : "1" }).trigger("reloadGrid");
   });
   $("#btn_new").click(function(){
      var url2 = url_view;
      url2 = url2 + '?cmd=DETAIL';
      url2 = url2 + '&page='+$("#grid").getGridParam("page");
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
      var ids = $("#grid").jqGrid('getDataIDs');
      var chkcnt = 0;
      
      for(var i=0;i<ids.length;i++){
         if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
            data.push($("#grid").getRowData(ids[i]));
            chkcnt++;
         }
      }
      
      if(chkcnt == 0){
         alert('<%=localeMessage.getString("eaiMessage.alert16")%>');
         return false;
      }
      
      if ( confirm( '<%=localeMessage.getString("common.confirmMsg")%>' ) != true ) return;         
      
      var intfIdList = [];
      for (var i = 0; i <data.length; i++) {
         intfIdList.push(data[i]["INTFID"].trim());
      }
      
      var postData = $('#ajaxForm').serializeArray();
      postData.push({
         name : "cmd",
         value : "LIST_DELETE"
      });
      postData.push({
         name : "intfIdList",
         value : intfIdList
      });
      $.ajax({
         type : "POST",
         url : url,
         data : postData,
         success : function(args) {
            alert(data.length+"건의 인터페이스가 삭제 되었습니다.");
            $("#btn_search").click();
         },
         error : function(e) {
            alert(e.responseText);
         }
      });
   });
   
   $('#btn_clone').click(onclickBtnClone);
   
   function onclickBtnClone() {
      var sel = $('#grid').jqGrid('getGridParam', 'selarrrow');
      if (sel.length == 0) {
         alert('<%= localeMessage.getString("eaiMessage.alert17")%>');
         return;
      }
      var selectedInterfaceNames = [];
      
      $(sel).each(function(index, i) {
         var interfaceName = $('#grid').getCell(i, 'INTFID');
         selectedInterfaceNames.push(interfaceName);
      });
      
      var url2 = url_view;
      url2 += "?cmd=POPUP CALENDAR";
      var args = new Object();
      args['selectedInterfaceName'] = selectedInterfaceNames.join(',');
      showModal(url2,args,540,270, function(arg){
         var args = null;
          if(arg == null || arg == undefined ) {
             //chrome
              args = this.dialogArguments;
              args.returnValue = this.returnValue;
          } else {
             //ie
              args = arg;
          }
          if( !args || !args.returnValue ) return;
          deployInterfaces(args.returnValue);
      });
   }

   function deployInterfaces(ret) {
      var params = ret;
      params['cmd'] = 'CLONETOPROD';
      $.ajax({  
         type : "POST",
         url:url,
         dataType:"json",
         data:params,
         success:function(json){
            alert(json.message);
            list($("#grid").getGridParam("page"));
         },
         error:function(xhr,status,error){
            if (xhr.responseText != null) {
               try {
                  alert(JSON.parse(xhr.responseText).errorMsg);   
               } catch (e) {
                  alert(error);
               }
            }
         }
      });
   }
   
   $("img[id=btn_clone_"+svrType+"]").click(function() {

      var id = "grid";
      var data = new Array();
      var ids = $("#grid").jqGrid('getDataIDs');
      var chkcnt = 0;
      
      for(var i=0;i<ids.length;i++){
         if($("input:checkbox[id='jqg_"+id+"_"+ids[i]+"']").is(":checked")){
            data.push($("#grid").getRowData(ids[i]));
            chkcnt++;
         }
      }
      
      if(chkcnt == 0){
         alert('<%=localeMessage.getString("eaiMessage.alert17")%>');
         return false;
      }
      
      if ( confirm( "복사하시겠습니까?" ) != true ) return;
      
      var intfIdList = [];
      for (var i = 0; i <data.length; i++) {
         intfIdList.push(data[i]["INTFID"].trim());
      }
      
      var postData = $('#ajaxForm').serializeArray();
      postData.push({
         name : "cmd",
         value : "LIST_DOWNLOAD_SQL"
      });
      postData.push({
         name : "intfIdList",
         value : intfIdList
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
             if (args.result != "" && args.error == "") {
               alert("인터페이스 "+data.length+"건이 복사되었습니다.");
            } else if (args.error != "") {
               if ("${fn:contains(args.error,'SqlIntegrityConstraintViolationException')}") {
                  alert("일부 인터페이스가 이미 존재하여 복사되지 않었습니다.");
               } else {
                  alert("오류가 발생하여 일부 인터페이스가 복사되지 않았습니다. 오류 : "+args.error);
               }
            }
         },
         error : function(e) {
            alert(e.responseText);
         }
      });
      
   });
   
   buttonControl();
   init(detail);
   
   if(devSvr || stageSvr){
       if (adminOnly) {
          setBtnHide(roleString, "admin", "btn_clone");
       }
   }else{
      $("#btn_clone").hide();
   }

   FilePond.registerPlugin(FilePondPluginFileValidateType);
   // FilePond 인스턴스 생성
   const pond = FilePond.create(document.querySelector('.filepond'), {
      instantUpload: false, // 파일을 즉시 업로드하지 않음
      allowRevert: false,
      acceptedFileTypes: ['application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 'application/json'],
      // 서버 설정
      server: {
         process: {
            url: url_file + '?cmd=LIST_IMPORT_FILE&serviceType=' + sessionStorage["serviceType"],
            method: 'POST',
            // 필요한 경우 headers나 다른 설정 추가
         },
         // revert, load, restore, fetch 설정 (필요한 경우)
      },
      // 다른 필요한 옵션 추가
   });

   pond.on('processfiles', () => {
      // 여기에 모든 파일 업로드 완료 후 실행할 코드를 작성
      console.debug('모든 파일의 처리가 완료되었습니다.');
      $('#btn_search').click();
   });

   // "업로드 시작" 버튼 클릭 이벤트 핸들러
   document.getElementById('uploadButton').addEventListener('click', function() {
      pond.processFiles(); // 선택된 모든 파일을 업로드
   });

   // 모달 닫기 이벤트 핸들러
   $('#uploadModal').on('hidden.bs.modal', function (e) {
      pond.removeFiles(); // 모달이 닫힐 때 파일 목록에서 모든 파일 제거
   });

   if (!roleString.includes('admin')) {
      $("#btn_import").hide();
   }

});
 
</script>
   <body>      
      <div class="right_box">
         <div class="content_top">
            <ul class="path">
               <li><a href="#">${rmsMenuPath}</a></li>               
            </ul>               
         </div><!-- end content_top -->
         <div class="content_middle" id="content_middle">
            <div class="search_wrap">
               <% if (SystemUtil.isDevServer() && deployYn) { %>
                  <button type="button" class="cssbtn" id="btn_clone" level="W"><i class="material-icons">move_up</i> <%= localeMessage.getString("button.copyStage") %></button>
               <% } else if (SystemUtil.isStagingServer() && deployYn) { %>
                  <button type="button" class="cssbtn" id="btn_clone" level="W"><i class="material-icons">move_up</i> <%= localeMessage.getString("button.copyProd") %></button>
               <% } %>
               <button type="button" class="cssbtn" id="btn_import" level="W" data-bs-toggle="modal" data-bs-target="#uploadModal"><i class="material-icons">upload</i>  <%=localeMessage.getString("button.import")%></button>
               <button type="button" class="cssbtn" id="btn_new" level="W" status="DETAIL,NEW"><i class="material-icons">add</i><%=localeMessage.getString("button.new")%></button>
               <button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i><%=localeMessage.getString("button.delete")%></button>
               <button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i><%=localeMessage.getString("button.search")%></button>               
            </div>
            <div class="title">
               <%=localeMessage.getString("batInterfaceMan.title")%>
               <span class="tooltip"><%=localeMessage.getString("batInterfaceMan.toolTip")%></span>
            </div>
            <form id="ajaxForm">
               <table class="search_condition" cellspacing=0;>
                  <tbody>
                     <tr>
                        <th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.bzwkName")%></th>
                        <td style="width:15%;">
                           <div class="select-style" style="position: relative; width: 100%;">
                              <select name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
                              </select>
                           </div>
                        </td>      
                        <th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.batTranType")%></th>
                        <td style="width:10%;">
                           <div class="select-style">
                              <select name="searchBatchType" value="${param.searchBatchType}">
                                 <option value=""><%= localeMessage.getString("combo.all")%></option>
                                 <option value="FF">FILE2FILE</option>
                                 <option value="DD">DB2DB</option>
                                 <option value="FD">FILE2DB</option>
                                 <option value="DF">DB2FILE</option>
                                 <option value="DN">DB2DB-대용량</option>
                              </select>
                           </div><!-- end.select-style -->      
                        </td>
                        <th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.eventCallYn")%></th>
                        <td>
                           <div class="select-style">
                              <select name="searchEventCallVal" value="${param.searchEventCallVal}">
                                 <option value=""><%=localeMessage.getString("combo.all")%></option>
                                 <option value="1"><%=localeMessage.getString("combo.usey")%></option>
                                 <option value="0"><%=localeMessage.getString("combo.usen")%></option>
                              </select>
                           </div><!-- end.select-style -->      
                        </td>                  
                        <th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.useYn")%></th>
                        <td>
                           <div class="select-style">
                              <select name="searchDelYn" value="${param.searchDelYn}">
                                 <option value=""><%= localeMessage.getString("combo.all")%></option>
                                 <option value="1"><%=localeMessage.getString("combo.usey")%></option>
                                 <option value="0"><%=localeMessage.getString("combo.usen")%></option>
                              </select>
                           </div><!-- end.select-style -->      
                        </td>
                     </tr>
                     <tr>
                        <th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.ifId")%></th>
                        <td colspan="3">
                           <input type="text" name="searchInterfaceID" value="${param.searchInterfaceID}">
                        </td>         
                        <th style="width:10%;"><%=localeMessage.getString("batInterfaceMan.ifName")%></th>
                        <td colspan="3">
                           <input type="text" name="searchInterfaceNm" value="${param.searchInterfaceNm}">
                        </td>
                     </tr>
                  </tbody>
               </table>
            </form>
            <table id="grid" ></table>
            <div id="pager"></div>            
         </div><!-- end content_middle -->
      </div><!-- end right_box -->
      <!-- Modal -->
      <div class="modal fade" id="uploadModal" tabindex="-1" aria-labelledby="uploadModalLabel" aria-hidden="true">
         <!-- 모달 내용 -->
         <div class="modal-dialog modal-lg">
            <div class="modal-content">
               <div class="modal-header">
                  <h5 class="modal-title"><i class="material-icons" style="vertical-align: sub; font-size: 25px">publish</i> <%=localeMessage.getString("button.import")%></h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
               </div>
               <div class="modal-body">
                  <input type="file" class="filepond" name="file" multiple data-allow-reorder="true" data-max-file-size="3MB" data-max-files="10">
               </div>
               <div class="modal-footer">
                  <button id="uploadButton" class="btn btn-primary">IMPORT <%=localeMessage.getString("button.execute")%></button>
               </div>
            </div>
         </div>
      </div>
   </body>   
</html>
