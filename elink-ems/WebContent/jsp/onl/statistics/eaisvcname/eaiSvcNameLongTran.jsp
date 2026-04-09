<%@ page language="java" contentType="text/html; charset=EUC-KR"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
    response.setHeader("Pragma", "No-cache");
    response.setHeader("Cache-Control", "no-cache");
    response.setHeader("Expires", "0");

%>
<html>
<head>
    <title></title>
    <meta http-equiv="Content-Type" content="text/html; charset=euc-kr">
    <jsp:include page="/jsp/common/include/css.jsp"/>
    <jsp:include page="/jsp/common/include/script.jsp"/>
    <script language="javascript" >
        var url      = '<c:url value="/onl/statistics/eaisvcname/eaiSvcNameLongTran.json" />';
        var url_view = '<c:url value="/onl/statistics/eaisvcname/eaiSvcNameLongTran.json" />';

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
            return tm + '00';
        }
        function init( callback) {
            if (typeof callback === 'function') {
                callback();
            }
        }
        function detail(){
            $("#grid").clearGridData();		// ���� ������ ����.
            var start = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchStartHHMM]").val();
            var end = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"")+$("input[name=searchEndHHMM]").val();
            $("input[name=searchStartTime]").val(start);
            $("input[name=searchEndTime]").val(end);

            // guid�� �˻� �� �� �ڸ��� üũ.
            // if(!isValidGuid()) return;

            var postData = getSearchForJqgrid("cmd","LIST"); //jqgrid������ object ��
            $("#grid").setGridParam({ url:url,postData: postData ,datatype:'json' }).trigger("reloadGrid");
        }

        $(document).ready(function() {

            $("#startDatepicker").datepicker();

            $("input[name=searchStartYYYYMMDD]").change(function(e){
                $("input[name=searchEndYYYYMMDD]").val($(this).val());
            })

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

            $('#grid').jqGrid({
                datatype : "local",
                mtype : 'POST',
                colNames : [ '�ð�',
                    '���񽺸�',
                    '��ü�ð�',
                    'CRD��ü�ð�',
                    '��Ÿ�� ����',
                    'GUID'
                ],
                colModel : [
                    { name : 'TENSEC'       , align : 'center'},
                    { name : 'EAISVCNAME'   , align : 'center'},
                    { name : 'ELMS'         , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'TGMS'         , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'SNREDVCD'      , align : 'center' },
                    { name : 'GUID'      , align : 'center' }
                ],
                jsonReader : {
                    repeatitems : false
                },
                pager : $('#pager'),
                rowNum : '${rmsDefaultRowNum}',
                autoheight : true,
                height: $("#container").height(),
                autowidth : true,
                viewrecords : true,
                gridComplete:function (d){
                    // ��� ȭ��ǥ ���ֱ�
                    var colModel = $(this).getGridParam("colModel");
                    for(var i = 0 ; i< colModel.length; i++){
                        $(this).setColProp(colModel[i].name, {sortable : false});
                    }

                },
                loadComplete:function (d){
                    // $("#grid").tuiTableRowSpan("5");

                    //���� �� ���� ǥ��
                    var rows = $(this).getDataIDs();
                    for( var i= 0; i < rows.length; i++){
                        var val = $("#grid").getCell(rows[i],'ERRYN');
                        if(val =="Y"){
                            $("#"+rows[i]).find("td").css("background-color","#FFCC99");
                        }
                    }

                    if ( rows.length == 1000 ) {
                        alert("�˻� ��� 1000 �� �̻����� �ֽ� 1000 �Ǹ� ��ȸ�˴ϴ�.")
                    }
                },
                loadError: function(xhr, status, error){
                    $("#grid").clearGridData();
                    alert(JSON.parse(xhr.responseText).errorMsg);
                }

            });

            $("#btn_search").click(function(){
                detail();
            });

            $("input[name^=search]").keydown(function(key){
                if (key.keyCode == 13){
                    $("#btn_search").click();
                }
            });
            $("input[name=searchStartYYYYMMDD]").keyup(function(e){
                $("input[name=searchEndYYYYMMDD]").val($(this).val());
            })

            buttonControl();
            init();
        });

    </script>
</head>
<body>
<!-- path -->
<div class="right_box">
    <div class="content_top">
        <ul class="path">
            <li><a href="#">${rmsMenuPath}</a></li>
        </ul>
    </div><!-- end content_top -->
    <div class="content_middle">
        <div class="search_wrap">
            <button type="button" class="cssbtn" id="btn_search" level="R" >
                <i class="material-icons">search</i> <%= localeMessage.getString("button.search") %>
            </button>
        </div>
        <!-- title -->
        <div class="title"><%= localeMessage.getString("EaiSvcNameLongTran.title") %></div>
        <form id="ajaxForm" onsubmit="return false;">
            <!-- button -->
            <table class="search_condition" style="border-spacing:0;">
                <tbody>
                <tr>
                    <th style="width:150px;"><%= localeMessage.getString("EaiSvcNameLongTran.msgReceiveTime") %></th>
                    <td style="width:360px;">
                        <input type="text" id="startDatepicker" name="searchStartYYYYMMDD" value="" size="10" style="width:80px">
                        <input type="text" name="searchStartHHMM" value="" size="8" style="width:80px"> ~ <input type="text" name="searchEndYYYYMMDD" value="" size="10" readonly="readonly" style="width:80px">
                        <input type="text" name="searchEndHHMM" value="" size="8" style="width:80px">
                        <input type="hidden" name="searchStartTime" >
                        <input type="hidden" name="searchEndTime" >
                    </td>
                    <th style="width:140px;"><%= localeMessage.getString("EaiSvcNameLongTran.ifSvcCode") %></th>
                    <td style="width:40%;">
                        <input type="text" name="searchEaiSvcName" value="${param.searchEAISvcName}" style="width:100%">
                    </td>
                    <th style="width:140px;"><%= localeMessage.getString("EaiSvcNameLongTran.Elms") %></th>
                    <td>
                        <input type="text" name="searchElMs" value="5000" style="width:100%">
                    </td>
                </tr>
                </tbody>
            </table>
        </form>
        <!-- grid -->
        <table id="grid" ></table>
        <div id="pager"></div>
    </div>
</div>
</body>
</html>