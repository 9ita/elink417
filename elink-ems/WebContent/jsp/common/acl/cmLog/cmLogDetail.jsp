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
.flexbox {
   display: flex;
   justify-content: space-between;
}

#resultArea {
   font-size: 14px;
}

.ta_head {
   font-size: 16px;
   font-weight: bold;
}
</style>

<script>

var url     = '<c:url value="/common/acl/cmLog/cmLog.json" />';
var guid    = '${param.guid }';
var servType = '${param.servType }';
var applCd = '${param.applCd }';
var deployId = '${param.deployId }';
var rollbackYn = '${param.rollbackYn }';
var successYn = '${param.successYn }';
var errorMsg = unescape('${param.errorMsg }');
var deployTime = '${param.deployTime }';

var returnUrl = getReturnUrlForReturn();
let bodyCodeEditor;
let bodyCodeLayoutEditor;
let bodyCodeTransformEditor;

const resourceTypeOptionList = [
   {"text":"전체",      "value":""},
   {"text":"인터페이스",   "value":"interface"},
   {"text":"레이아웃",   "value":"layout"},
   {"text":"변환",      "value":"transform"}
];

$(document).ready(function() {
   
   detailInit();
   
   $("#btn_previous").click(function() {
      goNav(returnUrl);
   });

   const bodyTextarea = document.getElementById('resultArea');
   bodyCodeEditor = CodeMirror.fromTextArea(bodyTextarea, {
      lineNumbers : false,
      matchBrackets : true,
      autoCloseBrackets : false,
      lineWrapping: true,
      readOnly : true,
   });

   const resultAreaLayout = document.getElementById('resultAreaLayout');
   bodyCodeLayoutEditor = CodeMirror.fromTextArea(resultAreaLayout, {
      lineNumbers : false,
      matchBrackets : true,
      autoCloseBrackets : false,
      lineWrapping: true,
      readOnly : true,
   });

   const resultAreaTransform = document.getElementById('resultAreaTransform');
   bodyCodeTransformEditor = CodeMirror.fromTextArea(resultAreaTransform, {
      lineNumbers : false,
      matchBrackets : true,
      autoCloseBrackets : false,
      lineWrapping: true,
      readOnly : true,
   });

});

function detailInit() {
   $("#td_guid").val(guid);
   $("#td_serviceType").val(servType);
   $("#td_applCd").val(applCd);
   $("#td_deployId").val(deployId);
   $("#td_rollbackYn").val(rollbackYn);
   $("#td_successYn").val(successYn);
   $("#td_deployTime").val(deployTime);
   
   if(successYn == 'N') {
      initErrorMsg();
      initGrid();
   } else if (successYn == 'Y') {
      $("#errorMsgBox").hide();
      initGrid();
      $("#default").show();
   }
}

function initGrid() {
   
   var $select = $("select[name=searchResourceType]");
   resourceTypeOptionList.forEach(it => $select.append($(document.createElement('option')).attr({ value : it.value }).text(it.text)));
   
   var gridPostData = getSearchForJqgrid("cmd", "DETAIL");
   gridPostData['guid'] = guid;
   
   $('#grid').jqGrid({
      datatype : "json",
      mtype : "POST",
      url : url,
      postData : gridPostData,
      colNames:[
         'GUID',
         '경로',
         '파일명',
         '내용',
         '데이터'
      ],
      colModel:[ 
         { name : 'GUID'          , align:'left'    , hidden:true },
         { name : 'RESOURCE_PATH'    , align:'left'    , width:100 },
         { name : 'RESOURCE_NAME'    , align:'left'    , width:100 },
         { name : 'RESOURCE_CONTENT'   , align:'left'    , hidden:true },
         { name : 'RESOURCE_DATA'   , align:'left'    , hidden:true,
            formatter: function(cellValue){
               return JSON.stringify(cellValue);
            }
         }
      ],
        jsonReader: {
             repeatitems:false
        },             
        pager : $('#pager'),
      rowNum : '${rmsDefaultRowNum }',
       height: 460,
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
       onSelectRow : function(rowId){
          var rowData = $(this).getRowData(rowId);
          var content = rowData['RESOURCE_CONTENT'];
          var path = rowData['RESOURCE_PATH'];
          var data = rowData['RESOURCE_DATA'];

          //$("#resultArea").text(content);

          if( path.indexOf("interface") > 0 ){
             detail("interface", rowData);
          } else if( path.indexOf("layout") > 0 ){
             detail("layout", rowData);
          } else if( path.indexOf("transform") > 0 ){
             detail("transform", rowData);
          }

             // json 포멧 변환 후 주석 처리
             // $(".tabs").html("<li rel='default'>전체</li>");
             // $(".tab_container").html("");
             //
             // try{
             //    data = JSON.parse(data);
             //
             //    // 테이블마다 column의 수가 일치하지 않아 동적으로 생성한다.
             //    for(key in data){
             //       var names=[];
             //       var models=[];
             //
             //       // 각 테이블의 0번째 row를 기준으로 column을 정의한다.
             //       for(key2 in data[key][0]){
             //          names.push(key2);
             //
             //          // column.length와 rowData.length의 길이를 비교하여 길이가 더 긴 값을 기준으로 width를 정의한다.
             //          if(key2.length > data[key][0][key2].length){ // column의 길이가 더 긴 경우
             //
             //             // width의 최소 값을 100으로 정의하고, (length * 10)이 100보다 큰 경우 그 값으로 정의한다.
             //
             //             if(key2.length * 10 < 100){
             //                models.push({name: key2, align: 'center', width: 100});
             //             }else{
             //                models.push({name: key2, align: 'center', width: key2.length * 10});
             //             }
             //          }else{ // rowDat의 길이가 더 긴 경우
             //
             //             // DBSQL의 경우에는 길이가 너무 길어 테이블이 비효율적이기 때문에 상세보기로 확인한다.
             //
             //             if(key2 != "DBSQL"){
             //                if(data[key][0][key2].length * 10 < 100){
             //                   models.push({name: key2, align: 'center', width: 100});
             //                }else{
             //                   models.push({name: key2, align: 'center', width: data[key][0][key2].length * 10});
             //                }
             //             }else{
             //                models.push({name: key2, align: 'left', width: 500});
             //             }
             //          }
             //       }
             //
             //       $(".tabs").append("<li rel='" + key + "'>" + key + "</li>");
             //
             //       $(".tab_container").append("<div id='" + key + "' style='display: none;'><table id='grid" + key + "'></table></div>");
             //
             //       $("#grid" + key).jqGrid({
             //          datatype: "local",
             //          data: data[key],
             //          autowidth: true,
             //          height: 460,
             //          colNames : names,
             //          colModel: models
             //       });
             //    }
             // } catch(e){
             //    console.log("테이블의 컬럼과 값의 수가 달라 매칭할 수 없습니다.");
             // }
             //
             //     // 동적으로 생성된 탭에 대한 이벤트
             //     $("ul.tabs li").on("click", function () {
             //          $("ul.tabs li").removeClass("active");
             //
             //          $(this).addClass("active");
             //
             //          if($(this).text() == "전체"){
             //              var activeTab = $(this).attr("rel");
             //
             //              $(".tab_container").hide();
             //             $("#resultArea").show();
             //          } else {
             //              var activeTab = $(this).attr("rel");
             //
             //             $("#resultArea").hide();
             //
             //              $(".tab_container > div").hide();
             //             $(".tab_container").show();
             //             $("#" + activeTab).show();
             //          }
             //      });
             //
             //     $("ul.tabs li").first().click();
        }
   });

   $('#gridLayout').jqGrid({
      datatype : "local",
      colNames:[
         '항목명(영문)',
         '항목설명',
         '깊이',
         '아이템유형',
         // '반복횟수',
         '반복참조필드',
         '데이터타입',
         '데이터길이',
         '소수점길이'
      ],
      colModel:[
         { name : 'ItemName'          , align:'left'    , width:80 },
         { name : 'ItemDescription'          , align:'left'    , width:50 },
         { name : 'Depth'          , align:'center'    , width:10 },
         { name : 'ItemNodeType'          , align:'center'    , width:20 ,
            formatter: function(cellValue){
               switch (cellValue) {
                  case 2201 :
                     return "message";
                  case 2202 :
                     return "group";
                  case 2203 :
                     return "field";
                  case 2204 :
                     return "attr";
                  default :
                     return "";
               }
            }
         },
         // { name : 'Reference'          , align:'left'    , width:30 },
         { name : 'Reference2'          , align:'center'    , width:30 },
         { name : 'ItemType'          , align:'center'    , width:20 ,
            formatter: function(cellValue){
               switch (cellValue) {
                  case 2101 :
                     return "String";
                  case 2102 :
                     return "Int";
                  case 2103 :
                     return "Long";
                  case 2118 :
                     return "BigDecimal";
                  default :
                     return "";
               }
            }},
         { name : 'Length'          , align:'center'    , width:30 },
         { name : 'DecimalLength'          , align:'center'    , width:30 }
      ],
      jsonReader: {
         repeatitems:false
      },
      height: 460,
      autowidth: true,
      // width:,
      viewrecords: true,
      <%--pager : $('#pager'),--%>
      <%--page : '${param.page}',--%>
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
   });

   $('#gridTransformType').jqGrid({
      datatype : "local",
      colNames:[
         '레이아웃명',
         '소스타겟구분',
      ],
      colModel:[
         { name : 'LayoutName'          , align:'center'    , width:100 },
         { name : 'SourceTargetType'          , align:'center'    , width:100 },
      ],
      jsonReader: {
         repeatitems:false
      },
      height: 460,
      autowidth: true,
      // width:,
      viewrecords: true,
      <%--pager : $('#pager'),--%>
      <%--page : '${param.page}',--%>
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
   });

   $('#gridTransformItem').jqGrid({
      datatype : "local",
      colNames:[
         '순번',
         '타겟항목명',
         '변환명령',
      ],
      colModel:[
         { name : 'TransformSequence'   , align:'center'    , width:10 },
         { name : 'ResultPath'          , align:'center'    , width:100 },
         { name : 'Command'             , align:'center'    , width:100 },
      ],
      jsonReader: {
         repeatitems:false
      },
      height: 460,
      autowidth: true,
      // width:,
      viewrecords: true,
      <%--pager : $('#pager'),--%>
      <%--page : '${param.page}',--%>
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
   });
   
   $("#btn_search").click(function() {
      var postData = getSearchForJqgrid("cmd", "DETAIL");
      postData['guid'] = guid;
      $("#grid").setGridParam({ postData: postData, page : "1" }).trigger("reloadGrid");
   });
   
   $("[name^=search]").keydown(function(key){
      if (key.keyCode == 13){
         $("#btn_search").click();
      }
   });

   // 동적으로 생성된 탭에 대한 이벤트
   $("ul.tabs li").on("click", function () {
      $("ul.tabs li").removeClass("active").css("color", "#333");
      $(this).addClass("active").css("color", "red");
      $(".tab_content").hide();
      var activeTab = $(this).attr("rel");
      $("#" + activeTab).show();
      bodyCodeEditor.refresh();
      if( activeTab.indexOf("layout") === 0 ){
         bodyCodeLayoutEditor.refresh();
      } else if( activeTab.indexOf("transform") === 0 ){
         bodyCodeTransformEditor.refresh();
      }
   });

   function detail(type, item) {
      let data = JSON.parse(item.RESOURCE_CONTENT);
      $("#gridLayout").jqGrid("clearGridData");
      $("#gridTransformType").jqGrid("clearGridData");
      $("#gridTransformItem").jqGrid("clearGridData");

      $("li[rel='default']").show();
      $("li[rel='default']").click();

      if( type == "interface" ){

         $("li[rel='layoutDefault']").hide();
         $("li[rel='layout']").hide();
         $("li[rel='transformDefault']").hide();
         $("li[rel='transformInfo']").hide();
         $("li[rel='transformItem']").hide();

         bodyCodeEditor.setValue(vkbeautify.json(data));

      } else if( type == "layout" ){

         let layoutObj = data;

         bodyCodeEditor.setValue(vkbeautify.json(data));

         $("li[rel='layoutDefault']").show();
         $("li[rel='layout']").show();
         $("li[rel='transformDefault']").hide();
         $("li[rel='transformInfo']").hide();
         $("li[rel='transformItem']").hide();

         let layoutItems = layoutObj.Items;
         delete layoutObj.Items;
         bodyCodeLayoutEditor.setValue(vkbeautify.json(layoutObj));

         $("#gridLayout").jqGrid("setGridParam", {data:layoutItems}).trigger("reloadGrid");
      } else if( type == "transform" ) {

         let transformObj = data;
         bodyCodeEditor.setValue(vkbeautify.json(data));

         $("li[rel='layoutDefault']").hide();
         $("li[rel='layout']").hide();
         $("li[rel='transformDefault']").show();
         $("li[rel='transformInfo']").show();
         $("li[rel='transformItem']").show();

         let transformItems = transformObj.TransformItems;
         let transformType = transformObj.TransformTypes;
         delete transformObj.TransformItems;
         delete transformObj.TransformTypes;

         bodyCodeTransformEditor.setValue(vkbeautify.json(transformObj));

         $("#gridTransformType").jqGrid("setGridParam", {data: transformType}).trigger("reloadGrid");
         $("#gridTransformItem").jqGrid("setGridParam", {data: transformItems}).trigger("reloadGrid");
      }
   }

   $("li[rel='layoutDefault']").hide();
   $("li[rel='layout']").hide();
   $("li[rel='transformDefault']").hide();
   $("li[rel='transformInfo']").hide();
   $("li[rel='transformItem']").hide();

   $(".tab_content").hide();
   $("#default").show();
}

function initErrorMsg() {
   $("#errMsg").text(errorMsg);
   $("#errMsg").attr('style', 'width: 100%; height: 150px; margin-bottom: 15px;');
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
         <div class="search_wrap">
            <button type="button" class="cssbtn" id="btn_previous" level="R" ><i class="material-icons">arrow_back</i><%=localeMessage.getString("button.previous")%></button>
         </div>
         <div class="title">인터페이스 배포 로그정보상세</div>
         <table class="search_condition" cellspacing=0;>
            <tbody>
               <tr>
                  <th>GUID</th>
                  <td style="width: 250px;">
                     <input id="td_guid" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
                  <th style="width: 80px;">서비스타입</th>
                  <td style="width: 70px;">
                     <input id="td_serviceType" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
                  <th style="width: 120px;">어플리케이션코드</th>
                  <td style="width: 70px;">
                     <input id="td_applCd" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
                  <th style="width: 70px;">배포ID</th>
                  <td style="width: 70px;">
                     <input id="td_deployId" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
                  <th style="width: 70px;">롤백여부</th>
                  <td style="width: 70px;">
                     <input id="td_rollbackYn" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
                  <th style="width: 70px;">성공여부</th>
                  <td style="width: 70px;">
                     <input id="td_successYn" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
                  <th style="width: 70px;">배포시각</th>
                  <td>
                     <input id="td_deployTime" type="text" readonly="readonly" style="width: 100%;"/>
                  </td>
               </tr>
               <tr>
               </tr>
            </tbody>
         </table>
         <div id="errorMsgBox">
            <p class="ta_head">오류메세지</p>
            <textArea id="errMsg"></textArea>
         </div>
         <div class="flexbox">
            <div id="detail_search_condition" style="width: 30%;">
               <div class="flexbox">
                  <div style="width: 90%;">
                     <table class="search_condition" cellspacing=0;>
                        <tbody>
                           <tr>
                              <th>경로</th>
                              <td>
                                 <div class="select-style">
                                    <select name="searchResourceType" style="width: 100%;"></select>
                                 </div>
                              </td>
                              <th>파일명</th>
                              <td>
                                 <input type="text" name="searchResourceName" style="width: 100%;"/>
                              </td>
                           </tr>
                        </tbody>
                     </table>
                  </div>
                  <div>
                     <button type="button" class="cssbtn" id="btn_search" level="R" status="DETAIL,NEW"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
                  </div>
               </div>
               <table id="grid"></table>
               <div id="pager"></div>
            </div>
            <div id="resultBox" style="width: 65%;">
               <p class="ta_head">파일 내용</p>
               <ul class="tabs">
                  <li class="active" rel="default" style="color:red">전체</li>
                  <li rel="layoutDefault">기본정보</li>
                  <li rel="layout">레이아웃</li>
                  <li rel="transformDefault">기본정보</li>
                  <li rel="transformInfo">변환정보</li>
                  <li rel="transformItem">변환상세</li>
               </ul>
               <div class="tab_container" style="overflow: auto;">
                  <div id="default" class="tab_content">
                     <table class="table_row" cellspacing="0">
                        <tr>
                           <td style="max-width: 500px">
                              <textArea id="resultArea" style="height: 508px; width:100%;" readonly></textArea>
                           </td>
                        </tr>
                     </table>
                  </div>
                  <div id="layoutDefault" class="tab_content">
                     <table class="table_row" cellspacing="0">
                        <tr>
                           <td style="max-width: 500px">
                              <textArea id="resultAreaLayout" style="height: 508px; width:100%;" readonly></textArea>
                           </td>
                        </tr>
                     </table>
                  </div>
                  <div id="layout" class="tab_content">
                     <table id="gridLayout">
                     </table>
                  </div>
                  <div id="transformDefault" class="tab_content">
                     <table class="table_row" cellspacing="0">
                        <tr>
                           <td style="max-width: 500px">
                              <textArea id="resultAreaTransform" style="height: 508px; width:100%;" readonly></textArea>
                           </td>
                        </tr>
                     </table>
                  </div>
                  <div id="transformInfo" class="tab_content">
                     <table id="gridTransformType">
                     </table>
                  </div>
                  <div id="transformItem" class="tab_content">
                     <table id="gridTransformItem">
                     </table>
                  </div>
               </div>
            </div>
         </div>
      </div><!-- end content_middle -->
   </div><!-- end right_box -->
</body>
</html>