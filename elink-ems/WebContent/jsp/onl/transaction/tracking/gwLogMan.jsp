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
        var url      = '<c:url value="/onl/transaction/tracking/gwLogMan.json" />';
        var url_view = '<c:url value="/onl/transaction/tracking/gwLogMan.view" />';
        var url_excel = '<c:url value="/onl/transaction/tracking/gwLogMan.excel" />';


        function getStartTime(){
            var now = new Date();
            var tm = right("0" + now.getHours(), 2);
            tm += right("0" + now.getMinutes(), 2);

            tm = (Math.floor(tm.substr(0, 2)) * 60) + Math.floor(right(tm, 2)) - 5;
            tm = right("0" + parseInt(tm/60), 2) + right("0" + tm%60, 2);
            return tm + '00';
        }
        function getEndTime(){
            var now = new Date();
            var tm = right("0" + now.getHours(), 2);
            tm += right("0" + now.getMinutes(), 2);
            return tm + '59';
        }
        function init( callback) {
            $.ajax({
                type : "POST",
                url:url,
                dataType:"json",
                data:{cmd: 'LIST_COMBO'},
                success:function(json){
                    new makeOptions("CODE","NAME").setObj($("select[name=searchAppcode]")).setNoValueInclude(true).setNoValue("","전체").setData(json.eaiBizList).setFormat(codeName3OptionFormat).rendering(); //업무구분
                    new makeOptions("CODE","NAME").setObj($("select[name=searchSendrecv]")).setNoValueInclude(true).setNoValue("","전체").setData(json.sendRecv).setFormat(codeName3OptionFormat).rendering(); //송수신

                    setSearchable("searchAppcode");	// 콤보에 searchable 설정
                    setSearchable("searchSendrecv");

                    if (typeof callback === 'function') {
                        callback();
                    }
                },
                error:function(e){
                    alert(e.responseText);
                }
            });

        }

        function toDateString(d) {
            var dateStr = d.replace(/^(\d{4})(\d\d)(\d\d)(\d\d)(\d\d)(\d\d)$/ , '$4:$5:$6 $2/$3/$1');
            return dateStr;
        }

        function diffMinute(date1, date2) {
            var diff = (date1.getTime() - date2.getTime()) / 1000;
            return Math.round(diff/60);
        }

        function detail(){
            var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
            var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");

            var startHm = $("input[name=searchStartHHMM]").val();
            var endHm = $("input[name=searchEndHHMM]").val();

            if(startHm != null){
                if(startHm.length < 6){
                    alert("<%=localeMessage.getString("tracking.alert1")%>"); //Please check the start time of the log inquiry.
                    $("input[name=searchStartHHMM]").focus();
                    return;
                }
            }else{
                alert("<%=localeMessage.getString("tracking.alert1")%>"); //Please check the start time of the log inquiry.
                $("input[name=searchStartHHMM]").focus();
                return;
            }

            if(endHm != null){
                if(endHm.length < 6){
                    alert("<%=localeMessage.getString("tracking.alert2")%>"); //Please check the end time of the log inquiry.
                    $("input[name=searchEndHHMM]").focus();
                    return;
                }
            }else{
                alert("<%=localeMessage.getString("tracking.alert2")%>");  //Please check the end time of the log inquiry.
                $("input[name=searchEndHHMM]").focus();
                return;
            }

            start = start + startHm;
            end = end + endHm;

            if(start > end){
                alert("<%=localeMessage.getString("tracking.alert3")%>"); //Please input the inquiry time.
                return false;
            }

            $("#grid").clearGridData();		// 이전 데이터 삭제.

            $("input[name=searchStartTime]").val(start);
            $("input[name=searchEndTime]").val(end);

            var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid에서는 object 로
            $("#grid").setGridParam({ url:url,postData: postData ,datatype:'json' }).trigger("reloadGrid");
        }

        //10분후 시간셋팅
        function setTime(searchTime){
            var endYYYYMMDD;
            var endHHMM;
            var yy = searchTime.substr(0,4);
            var mm = searchTime.substr(4,2);
            var dd = searchTime.substr(6,2);
            var hh = searchTime.substr(8,2);
            var MM = searchTime.substr(10,2);
            var ms = Date.UTC(yy,mm-1,dd,hh,MM,00);
            var date = new Date(ms);
            date.setHours( date.getHours() - 9 );

            //10분 후 셋팅
            date.setMinutes( date.getMinutes() + 9 );

            endYYYYMMDD = date.getFullYear() + right("0" + (date.getMonth() + 1), 2) + right("0" + (date.getDate()), 2);
            endHHMM = right("0" + date.getHours() , 2) + right("0" + date.getMinutes() , 2) + "59";

            $("input[name=searchEndYYYYMMDD]").val(endYYYYMMDD);
            $("input[name=searchEndHHMM]").val(endHHMM);
        }

        function guidEvent(){
            var searchUuid = $("input[name=searchUuid]").val();
            if (searchUuid.trim() == '')
                return ;

            var searchTm = searchUuid.trim();


            var date = new Date(ms);

            try {
                var yy = searchTm.substr(dateFormatOffset, 4);
                var mm = searchTm.substr(dateFormatOffset + 4, 2);
                var dd = searchTm.substr(dateFormatOffset + 6, 2);
                var hh = searchTm.substr(dateFormatOffset + 8, 2);
                var MM = searchTm.substr(dateFormatOffset + 10, 2);
                var ms = Date.UTC(yy, mm - 1, dd, hh, MM, 00);
                date = new Date(ms);
            } catch (e) {
                return;
            }
            var startYYYYMMDD;
            var startHHMM;
            var endYYYYMMDD;
            var endHHMM;
            //Local Time Setting
            date.setHours( date.getHours() - 9 );
            //5분 간격
            date.setMinutes( date.getMinutes() - 5 );

            startYYYYMMDD = date.getFullYear() + right("0" + (date.getMonth() + 1), 2) + right("0" + (date.getDate()), 2);
            startHHMM = right("0" + date.getHours() , 2) + right("0" + date.getMinutes() , 2) + "00";

            date.setMinutes( date.getMinutes() + 10 );

            endYYYYMMDD = date.getFullYear() + right("0" + (date.getMonth() + 1), 2) + right("0" + (date.getDate()), 2);
            endHHMM = right("0" + date.getHours() , 2) + right("0" + date.getMinutes() , 2) + "00";

            //추가 코드 입력 2012.05.16 권세환 (일자가 바뀔경우 시간 간격을 +-5분 -> +-1분)
            if (startYYYYMMDD.substr(6,2) != endYYYYMMDD.substr(6,2)){
                date.setMinutes( date.getMinutes() - 6 );

                startYYYYMMDD = date.getFullYear() + right("0" + (date.getMonth() + 1), 2) + right("0" + (date.getDate()), 2);
                startHHMM = right("0" + date.getHours() , 2) + right("0" + date.getMinutes() , 2) + "00";

                date.setMinutes( date.getMinutes() + 2 );

                endYYYYMMDD = date.getFullYear() + right("0" + (date.getMonth() + 1), 2) + right("0" + (date.getDate()), 2);
                endHHMM = right("0" + date.getHours() , 2) + right("0" + date.getMinutes() , 2) + "00";
            }
            $("input[name=searchStartYYYYMMDD]").val(startYYYYMMDD);
            $("input[name=searchEndYYYYMMDD]").val(endYYYYMMDD);
            $("input[name=searchStartHHMM]").val(startHHMM);
            $("input[name=searchEndHHMM]").val(endHHMM);

        }

        function timeStampFormat2(cellvalue, options, rowObject){
            if ( cellvalue == null || cellvalue.length < 17 )
                return '';
            return cellvalue.substr(0,4) + '-' +
                cellvalue.substr(4,2) + '-' +
                cellvalue.substr(6,2) + ' ' +
                cellvalue.substr(8,2) + ':' +
                cellvalue.substr(10,2) + ':' +
                cellvalue.substr(12,2) +  ' ' + cellvalue.substr(14,3);

        }

        $(document).ready(function() {

            $("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").inputmask("yyyy-mm-dd",{'autoUnmask':true});
            $("input[name=searchStartHHMM],input[name=searchEndHHMM]").inputmask("hh:mm:ss",{'autoUnmask':true});

            $("input[name=searchStartYYYYMMDD],input[name=searchEndYYYYMMDD]").each(function(){
                if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
                    $(this).val(getToday());
                }
            });
            $("input[name=searchStartHHMM]").each(function(){
                if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
                    $(this).val(getStartTime());
                }
            });
            $("input[name=searchEndHHMM]").each(function(){
                if ($(this).val() == undefined || $(this).val() == null || $(this).val() == ""){
                    $(this).val(getEndTime());
                }
            });

            init();
            $('#grid').jqGrid({
                datatype : "local",
                mtype : 'POST',
                colNames : [
                    'data1'	,
                    'data2'	,
                    'data3'	,
                    'data4'	,
                    'data5'	,
                    'data6' ,
                    'rowId' ,

                    '<%= localeMessage.getString("gwLogMan.uuid") %>',
                    '<%=localeMessage.getString("gwLogMan.traceKey")%>',
                    '<%=localeMessage.getString("gwLogMan.msgKey")%>',
                    '<%= localeMessage.getString("gwLogMan.sendrecv") %>',
                    '<%= localeMessage.getString("gwLogMan.appcode") %>',
                    '<%= localeMessage.getString("gwLogMan.adaptername") %>',
                    '<%= localeMessage.getString("gwLogMan.instanceName") %>',
                    '<%= localeMessage.getString("gwLogMan.msgyms") %>'
                ],
                colModel : [
                    { name : 'WEEKDAY'  , align : 'left'   , width:'135'  , hidden:true },
                    { name : 'APPCODE'      , align : 'left'   , width:'80' , hidden:true },
                    { name : 'MSGYMS'  , align : 'left'   , width:'135' , hidden:true },
                    { name : 'UUID'        , align : 'left'   , width:'180' , hidden:true },
                    { name : 'LOGSEQ'      , align : 'left'   , width:'80' , hidden:true },
                    { name : 'ERRMSG'  , align : 'left'   , width:'135'  , hidden:true },
                    { name : 'RowId'  , align : 'left'   , width:'135'  ,hidden:true, key: true },

                    { name : 'UUID_TMP'        , align : 'left'   , width:'180' },
                    { name : 'TRACEKEY'        , align : 'left'   , width:'100' },
                    { name : 'MSGKEY'        , align : 'left'   , width:'100' },
                    { name : 'SENDRECV'      , align : 'left'   , width:'80' },
                    { name : 'APPCODE_TMP'      , align : 'left'   , width:'80' },
                    { name : 'ADAPTERNAME'         , align : 'left'   , width:'135' },
                    { name : 'INSTANCENAME'         , align : 'left'   , width:'70' },
                    { name : 'MSGYMS_TMP'  , align : 'left'   , width:'135' ,formatter: timeStampFormat2 }
                ],
                jsonReader : {
                    repeatitems : false
                },
                rowNum: 10000,
                height : '520',
                viewrecords : true,
                gridview: true,
// 		autowidth: true,
                ondblClickRow : function(rowId) {
                    var rowData = $(this).getRowData(rowId);
                    var args = new Object();
                    args['weekday']   = rowData['WEEKDAY'];
                    args['msgYms']   = rowData['MSGYMS'];
                    args['appCode'] = rowData['APPCODE'];
                    args['uuid']  = rowData['UUID'];
                    args['logSeq']  = rowData['LOGSEQ'];
                    debugger;

                    var url2 = '<c:url value="/onl/transaction/tracking/gwLogMan.view"/>';
                    url2 = url2 + "?cmd=DETAIL";
                    showModal2(url2,args,1000,800,undefined,"scroll:yes;status:no;resizable:yes;", false);

                    //url2 = url2 + "&eaiBzwkDstcd="  +rowData['EAIBZWKDSTCD'];
                    //url2 = url2 + "&msgDpstYMS="    +rowData['MSGDPSTYMS'];
                    //url2 = url2 + "&logPrcssSerno=" +rowData['LOGPRCSSSERNO'];
                    //url2 = url2 + "&eaiSvcSerno="   +rowData['EAISVCSERNO'];
                    //goNav(url2);
                },
                gridComplete:function (d){
                    // 헤더 화살표 없애기
                    var colModel = $(this).getGridParam("colModel");
                    for(var i = 0 ; i< colModel.length; i++){
                        $(this).setColProp(colModel[i].name, {sortable : false});
                    }

                },
                loadComplete:function (d){
                    $("#grid").tuiTableRowSpan("7");

                    //에러 행 색상 표시
                    var rows = $(this).getDataIDs();
                    for( var i= 0; i < rows.length; i++){
                        var val = $("#grid").getCell(rows[i],'ERRMSG');
                        if(val !== '' && val !== null){
                            $("#"+rows[i]).find("td").css("background-color","#FFCC99");
                        }
                    }

                    //1000건이상 alert
                    if(d.rows.length == 1000){
                        alert("<%=localeMessage.getString("tracking.alert5")%>");	//The inquiry result exceeded 1,000. Only the last 1,000 will be printed.
                    }

                },
                loadError: function(jqXHR, textStatus, errorThrown){
                    if(jqXHR.status == 401) {
                        alert('HTTP status code: ' + jqXHR.status + '\n' +
                            '<%=localeMessage.getString("tracking.alert6")%>');  //error: the session has closed.
                        parent.location.href='../../../..';
                    }
                    else if(jqXHR.status == 400) {
                        $("#grid").clearGridData();
                        alert(JSON.parse(jqXHR.responseText).errorMsg);
                    }
                    else {
                        alert('HTTP status code: ' + jqXHR.status + '\n' +
                            'textStatus: ' + textStatus + '\n' +
                            'errorThrown: ' + errorThrown);
//	             alert('HTTP message body (jqXHR.responseText): ' + '\n' + jqXHR.responseText);
                    }

                }

            });

            resizeJqGridWidth('grid','content_middle','1000');
            //$("#grid").jqGrid('setFrozenColumns');

            $("#btn_search").click(function(){
                $("input[name=searchUuid]").blur();
                detail();
            });

            $("input[name^=search]").keydown(function(key){
                if (key.keyCode == 13){
                    guidEvent();
                    $("#btn_search").click();
                }
            });

            $("input[name=searchStartYYYYMMDD]").change(function(e){
                $("input[name=searchEndYYYYMMDD]").val($(this).val());
            })

            //검색조건 달력
            $("#startDatepicker").datepicker();

            $("#btn_excel").click(function(event) {
                event.stopPropagation(); // Do not propagate the event.
                // Create an object that will manage to download the file.
                var target = "excelDown" ; // iframe의 name
                //(url,cmd,gridObj,formObject,fileName,merge)

                var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"");
                start = start + $("input[name=searchStartHHMM]").val();
                var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"");
                end = end + $("input[name=searchEndHHMM]").val();

                $("input[name=searchStartTime]").val(start);
                $("input[name=searchEndTime]").val(end);

                gridToExcelSubmit2(url_excel,"LIST_GRID_TO_EXCEL",$("#grid"),$("#ajaxForm"),'<%= localeMessage.getString("gwLogMan.title")%>');
                return false;
            });

            $("input[name=searchUuid]").focus();

            $("input[name=searchUuid]").blur(function(event) {
                guidEvent();

            });

            buttonControl();

            $(window).on('resize.jqGrid', function () {
                jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());
            });

            jQuery("#grid").jqGrid( 'setGridWidth', $("#content_middle").width());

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
            <button type="button" class="cssbtn" id="btn_excel" level="W" ><i class="material-icons">table_view</i> <%= localeMessage.getString("button.excel") %></button>
            <button type="button" class="cssbtn" id="btn_search" level="R" ><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
        </div>
        <div class="title"><%=localeMessage.getString("gwLogMan.title")%></div>

        <form id = "ajaxForm">
            <table class="search_condition" cellspacing=0;>
                <tbody>
                <tr>
                    <th style="width:12%; min-width:120px;"><%= localeMessage.getString("gwLogMan.uuid") %></th>
                    <td style="width:19%;">
                        <input type="text" name="searchUuid" value="${param.searchUuid}">
                    </td>
                    <th style="width:13%; min-width:140px;"><%=localeMessage.getString("gwLogMan.adaptername")%></th>
                    <td style="width:19%; min-width:160px;">
                        <input type="text" name="searchAdapterName" value="${param.searchAdapterName}">
                    </td>
                    <th style="width:13%; min-width:120px;"><%=localeMessage.getString("gwLogMan.msgyms")%></th>
                    <td>
                        <input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:70px; border:1px solid #ebebec;">
                        <input type="text" name="searchStartHHMM" value="" size="8" style="width:70px; border:1px solid #ebebec;">
                        ~
                        <input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:70px; border:1px solid #ebebec;">
                        <input type="text" name="searchEndHHMM" value="" size="8" style="width:70px; border:1px solid #ebebec;">
                        <input type="hidden" name="searchStartTime" value="" style="width:0px;">
                        <input type="hidden" name="searchEndTime" value="" style="width:0px;">

                        <input type="radio" name="searchErrorYn" value="N" checked="checked" id="sub2_2_1_1"><label for="sub2_2_1_1"><%= localeMessage.getString("tracking.allLog") %></label>
                        <input type="radio" name="searchErrorYn" value="Y" id="sub2_2_1_2"><label for="sub2_2_1_2"><%= localeMessage.getString("tracking.errLog") %></label>
                    </td>
                </tr>
                <tr>
                    <th><%= localeMessage.getString("gwLogMan.traceKey") %></th>
                    <td>
                        <input type="text" name="searchTraceKey" value="${param.searchTraceKey}">
                    </td>
                    <th><%= localeMessage.getString("gwLogMan.sendrecv") %></th>
                    <td>
                        <div style="position: relative; width: 100%;">
                            <select name="searchSendrecv" value="${param.searchSendrecv}" style="width: 100%;"></select>
                        </div>
                    </td>
                    <th><%=localeMessage.getString("gwLogMan.appcode")%></th>
                    <td>
                        <div style="position: relative; width: 95%;">
                            <select name="searchAppcode" value="${param.searchAppcode}" style="width: 50px;"></select>
                        </div>
                    </td>
                </tr>
                </tbody>
            </table>
        </form>

        <table id="grid" ></table>
        <div id="pager"></div>

    </div><!-- end content_middle -->
</div><!-- end right_box -->
</body>
</html>