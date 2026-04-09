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
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <jsp:include page="/jsp/common/include/css.jsp"/>
    <%--	<style>--%>
    <%--		table.eai_search_condition {--%>
    <%--			border-collapse: collapse;--%>
    <%--			width: 100%;--%>
    <%--			margin: 10px 0;--%>
    <%--		}--%>

    <%--		table.eai_search_condition th,--%>
    <%--		table.eai_search_condition td {--%>
    <%--			border: 1px solid #ddd;--%>
    <%--			padding: 6px 10px;--%>
    <%--			vertical-align: middle;--%>
    <%--		}--%>

    <%--		table.eai_search_condition input[type="text"] {--%>
    <%--			padding: 4px;--%>
    <%--			margin-right: 4px;--%>
    <%--			box-sizing: border-box;--%>
    <%--		}--%>

    <%--		table.eai_search_condition input[type="radio"] {--%>
    <%--			margin-right: 4px;--%>
    <%--		}--%>

    <%--		table.eai_search_condition th {--%>
    <%--			background-color: #f9f9f9;--%>
    <%--			text-align: left;--%>
    <%--		}--%>
    <%--	</style>--%>
    <link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/w2ui-1.4.3.css"/>" />
    <jsp:include page="/jsp/common/include/script.jsp"/>
    <script language="javascript" src="<c:url value="/js/w2ui-1.4.3.js"/>"></script>
    <script language="javascript" >
        var url      = '<c:url value="/onl/statistics/eaisvcname/eaiSvcNameRealTime.json" />';
        var url_view = '<c:url value="/onl/statistics/eaisvcname/eaiSvcNameRealTime.view" />';

        function isValidGuid()
        {
// 		var guid = $("input[name=searchGuid]").val();

// 		if(guid != "")
// 		{
// 			if(guid.length < 33)
// 			{
// 				alert("GUID�� 33�ڸ��� �Է��ؾ� �մϴ�. �Է��Ͻ� GUID�� " +  guid.length + "�ڸ� �Դϴ�.");
// 				$("input[name=searchGuid]").focus();
// 				return false;
// 			} else if(guid.length > 33) {
// 				$("input[name=searchGuid]").val( guid.substr(0,33));
// 			}
// 		}

            return true;
        }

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
            if(!isValidGuid()) return;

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

            let colNames = [ '�ð�',
                'ä�α����ڵ�',
                '��ü�Ǽ�',
                '��ְǼ�',
                '��ü�ּҽð�',
                '��ü�ִ�ð�',
                '��ü���',
                'CRD��ü�ּҽð�',
                'CRD��ü�ִ�ð�',
                'CRD��ü���'
            ];

            let colModel = [
                { name : 'TENSEC'        , align : 'center'},
                { name : 'EAISVCNAME'    , align : 'center'},
                { name : 'COUNTALL'      , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'COUNTERR'      , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'TOTMINTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'TOTMAXTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'TOTAVRTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'CRDMINTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'CRDMAXTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                { name : 'CRDAVRTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} }
            ];

            if( sessionStorage['serviceType'] != "FEP" ) {
                colNames = [ '�ð�',
                    'Ÿ�ٽý����ڵ�',
                    '��ü�Ǽ�',
                    '��ְǼ�',
                    '��ü�ּҽð�',
                    '��ü�ִ�ð�',
                    '��ü���',
                    'CRD��ü�ּҽð�',
                    'CRD��ü�ִ�ð�',
                    'CRD��ü���'
                ];
                colModel = [
                    { name : 'TENSEC'        , align : 'center'},
                    { name : 'TARGETNAME'    , align : 'center'},
                    { name : 'COUNTALL'      , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'COUNTERR'      , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'TOTMINTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'TOTMAXTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'TOTAVRTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'CRDMINTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'CRDMAXTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} },
                    { name : 'CRDAVRTIME'    , align : 'right', formatter: 'integer', formatoptions:{thousandsSeparator:","} }
                ];
            }

            $('#grid').jqGrid({
                datatype : "local",
                mtype : 'POST',
                colNames : colNames,
                colModel : colModel,
                jsonReader : {
                    repeatitems : false
                },
                rowNum: 10000,
                autoheight : true,
                height : '530',
                autowidth : true,
                viewrecords : true,
                gridview: true,
// 		ondblClickRow : function(rowId) {
// 			var rowData = $(this).getRowData(rowId);
// 		    var args = new Object();
// 		    args['eaiBzwkDstcd']  = rowData['EAIBZWKDSTCD'];
// 		    args['msgDpstYMS']    = rowData['MSGDPSTYMS'];
// 		    args['logPrcssSerno'] = rowData['LOGPRCSSSERNO'];
// 		    args['eaiSvcSerno']   = rowData['EAISVCSERNO'];

// 		    var url2 = '<c:url value="/onl/transaction/tracking/trackingMan.view"/>';
// 		    url2 = url2 + "?cmd=DETAIL";
// 		    showModal(url2,args,810,1218,undefined,"scroll:yes;");

// 		    //url2 = url2 + "&eaiBzwkDstcd="  +rowData['EAIBZWKDSTCD'];
// 		    //url2 = url2 + "&msgDpstYMS="    +rowData['MSGDPSTYMS'];
// 		    //url2 = url2 + "&logPrcssSerno=" +rowData['LOGPRCSSSERNO'];
// 		    //url2 = url2 + "&eaiSvcSerno="   +rowData['EAISVCSERNO'];
// 		    //goNav(url2);
// 		},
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
        <div class="title"><%= localeMessage.getString("EaiSvcNameRealTime.title") %></div>
        <form id="ajaxForm" onsubmit="return false;">
            <!-- button -->
            <table class="search_condition" style="border-spacing:0;">
                <tbody>
                <tr>
                    <th style="width:150px;"><%= localeMessage.getString("EaiSvcNameRealTime.msgReceiveTime") %></th>
                    <td style="width:360px;">
                        <input type="text" id="startDatepicker" name="searchStartYYYYMMDD" value="" size="10" style="width:80px">
                        <input type="text" name="searchStartHHMM" value="" size="8" style="width:80px"> ~ <input type="text" name="searchEndYYYYMMDD" value="" size="10" readonly="readonly" style="width:80px">
                        <input type="text" name="searchEndHHMM" value="" size="8" style="width:80px">
                        <input type="hidden" name="searchStartTime" >
                        <input type="hidden" name="searchEndTime" >
                    </td>
                    <th style="width:140px;"><%= localeMessage.getString("EaiSvcNameRealTime.ifSvcCode") %></th>
                    <td style="width:40%;">
                        <input type="text" name="searchEaiSvcName" value="${param.searchEAISvcName}" style="width:100%">
                    </td>
                    <td style="width:20%;">
                        <input type="radio" name="searchTimeType" value="2">��
                        <input type="radio" name="searchTimeType" value="4" checked="checked">��
                        <input type="radio" name="searchTimeType" value="6">��
                    </td>
                </tr>
                </tbody>
            </table>
        </form>
        <!-- grid -->
        <table id="grid" ></table>
        <!--  <div id="pager"></div> -->
    </div>
</div>
</body>
</html>