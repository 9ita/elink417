<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
    response.setHeader("Pragma", "No-cache");
    response.setHeader("Cache-Control", "no-cache");
    response.setHeader("Expires", "0");
%>
<!DOCTYPE html>
<html>
<head>
    <title></title>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <jsp:include page="/jsp/common/include/css.jsp"/>
    <jsp:include page="/jsp/common/include/script.jsp"/>
    <style>
    </style>
    <script language="javascript" >
        const queryString = window.location.search;
        const urlParams = new URLSearchParams(queryString);
        var weekday   = urlParams.get("weekday");
        var appCode    = urlParams.get("appCode");
        var msgYms     = urlParams.get("msgYms");
        var uuid  = urlParams.get("uuid");
        var logSeq = urlParams.get("logSeq");
        debugger;
        let bodyCodeEditor ;
        var gridPopupData;
        // 데이터의 왼쪽에 0으로 채우는 함수 (표준전문 헤더의 전문길이 8자리 포맷 지정)
        function lpad(str, len, chr)
        {
            var max = 0;

            if(!str || !chr || str.length >= len)
            {
                return str;
            }

            max = len-str.length;
            for(var i = 0; i < max; i++)
            {
                str = chr + str;
            }

            return str;
        }

        function extractDayOfWeek(datetimeStr) {
            // 날짜를 각 부분으로 분리합니다.
            const year = datetimeStr.substring(0, 4);
            const month = datetimeStr.substring(4, 6);
            const day = datetimeStr.substring(6, 8);

            // JavaScript의 Date 객체는 월을 0에서 시작하므로 1을 빼줍니다.
            const date = new Date(year, month - 1, day);

            // getDay()는 일요일(0)부터 토요일(6)까지의 숫자를 반환합니다.
            // 이를 1(일요일)부터 7(토요일)로 조정합니다.
            return date.getDay() === 0 ? 1 : date.getDay() + 1;
        }

        function detail(url){
            $.ajax({
                type : "POST",
                url:url,
                dataType:"json",
                data:{cmd: 'DETAIL', msgYms:msgYms, appCode:appCode, uuid:uuid, weekday:weekday , logSeq:logSeq },
                success:function(json){
                    var data = json;

                    $("#ajaxForm input,#ajaxForm textarea").each(function() {
                        var name = $(this).attr("name");
                        if (name == null || name == undefined || name == "") return;
                        var tag = $(this).prop("tagName").toLowerCase();
                        $(tag + "[name=" + name + "]").val(data[name.toUpperCase()]);
                    });

                    $("input[name=inptMsgIDName],input[name=chngMsgIdName],input[name=bascRspnsChngMsgIdName],input[name=errRspnsChngMsgIdName]").each(function () {
                        var name = $(this).attr("name");
                        if ($("input[name=" + name + "]").val().trim() != "") {
                            $("#" + name).show();
                            $("input[name=" + name + "]").css("width", "185px");
                        }
                    });

                    const bodyTextarea = document.getElementById('bodyTextarea');
                    bodyCodeEditor = CodeMirror.fromTextArea(bodyTextarea, {
                        lineNumbers: false,
                        matchBrackets: true,
                        autoCloseBrackets: false,
                        lineWrapping: true,
                        readOnly: true,
                    });

                    $('#selectBodySyntax').change(function () {
                        const syntax = $(this).val();
                        doChangeSyntax(syntax);
                    });

                    $('#btn_pretty_body').click(function () {
                        const syntax = $('#selectBodySyntax').val();
                        const value = bodyCodeEditor.getValue();
                        let prettyValue = value;
                        if (syntax === 'JSN') {
                            prettyValue = vkbeautify.json(value);
                        } else if (syntax === 'XML') {
                            prettyValue = vkbeautify.xml(value);
                        }
                        bodyCodeEditor.setValue(prettyValue);
                    });

                    gridPopupData = json;

                    function doChangeSyntax(syntax) {
                        if (syntax === 'JSN') {
                            $('#btn_pretty_body').css('display', 'block');
                            bodyCodeEditor.setOption("mode", "application/json");
                        } else if (syntax === 'XML') {
                            $('#btn_pretty_body').css('display', 'block');
                            bodyCodeEditor.setOption("mode", "application/xml");
                        } else {
                            $('#btn_pretty_body').css('display', 'none');
                            bodyCodeEditor.setOption("mode", "text/plain");
                        }
                    }

                    if(json.bizDataYn =="Y"){
                        $("#btn_bizmsg").show();
                    }
                    else {
                        $("#btn_bizmsg").hide();
                    }

                }
            });
        }

        $(document).ready(function () {
            var url = '<c:url value="/onl/transaction/tracking/gwLogMan.json" />';

            $('textarea').attr("readonly", "readonly");
            $('input').attr("readonly", "readonly");

            detail(url);

            $('#selectBodySyntax').select2({
                minimumResultsForSearch: Infinity
            });

            $("#btn_close").click(function () {
                window.close();
            });

            $("#btn_bizmsg").click(function(){
                let urlLayout = '<c:url value="/onl/transaction/tracking/gwLogMan.json" />';
                urlLayout = urlLayout + "?cmd=DETAIL_GRID_POPUP";
                var showGrid = windowOpen(urlLayout, "gridPopup", 1000, 700, ",location=0,menubar=0,titlebar=0,toolbar=0,status=0,directories=0,resizable=no,scrollbars=yes");

            });

            $("input[name=msgyms]").inputmask("9999-99-99 99:99:99.999", {'autoUnmask': true});

            if (isChromeBrowse()) {
                $("html, hbody").css("overflow-x", "scroll");
            }
        });

    </script>
    <style>
        .dialog_confirm{

            /* 	position : absolute; */
            left:0px;
            top: 0px;
            width:100%;
            height:100%;
            text-align:center;
            z-index:1000;
        }

        html,hbody {
            overflow-x:hidden;
        }

        textarea:disabled {
            background-color: #f0f0f0;
        }

        th {

        }

    </style>
</head>
<body>
<div class="popup_scrollbox">
    <div class="search_wrap">
        <%-- 				<img src="<c:url value="/img/btn_close.png"/>" alt="" id="btn_close" level="R" /> --%>
        <button type="button" class="cssbtn" id="btn_close" level="R"><i class="material-icons">cancel</i> <%= localeMessage.getString("button.close") %></button>
    </div>
    <div class="title"><%=localeMessage.getString("gwLogMan.title")%></div>
    <form id="ajaxForm">
        <input type=hidden name=realHeader>
        <div class="table_row_title">로그 조회</div>
        <table class="table_row" cellspacing="0">
            <tr>
                <th style="width:20%;"><%=localeMessage.getString("gwLogMan.sendrecv")%></th>
                <td style="width:35%;"><input type="text" name="sendrecv" readonly="readonly"/> </td>
                <th style="width:20%;"><%=localeMessage.getString("gwLogMan.msgyms")%></th>
                <td style="width:25%;"><input type="text" name="msgyms" readonly="readonly"/> </td>
            </tr>
            <tr>
                <th><%=localeMessage.getString("gwLogMan.appcode")%></th><td><input type="text" name="appcode" readonly="readonly" ></td>
                <th><%=localeMessage.getString("gwLogMan.encode")%></th><td><input type="text" name="encode" readonly="readonly"/> </td>
            </tr>
            <tr>
                <th><%=localeMessage.getString("gwLogMan.adaptername")%></th><td><input type="text" name="adaptername" readonly="readonly"/></td>
                <th><%=localeMessage.getString("gwLogMan.instanceName")%></th><td><input type="text" name="instanceName" readonly="readonly"/></td>
            </tr>
            <tr>
                <th><%=localeMessage.getString("gwLogMan.traceKey")%></th><td><input type="text" name="traceKey" readonly="readonly"/></td>
                <th><%=localeMessage.getString("gwLogMan.msgKey")%></th><td><input type="text" name="msgKey" readonly="readonly"/></td>
            </tr>

            <tr>
                <th><%=localeMessage.getString("gwLogMan.uuid")%></th><td colspan="3"><input type="text" name="uuid" readonly="readonly"/> </td>
            </tr>
            <tr>
                <th height="100px"><%=localeMessage.getString("gwLogMan.errMsg")%></th><td colspan="3", height="100px"><textarea disabled name="errMsg"  style="height: 80px; width:800px"></textarea></td>
            </tr>
        </table>

        <div id="container-1">
            <ul class="tabs">
                <li>업무데이터</li>
            </ul>
            <div class="tab_container">
                <div id="tab1" class="tab_content" >
                    <table id="grid" ></table>
                    <div style="margin:15px 0;">
                        <table>
                            <td>
                                <button type="button" class="cssbtn" id="btn_bizmsg" ><i class="material-icons">window</i> <%=localeMessage.getString("button.gridView")%></button>
                            </td>
                        </table>
                    </div>
                    <div></div>
                    <!-- 데이터 -->
                    <table class="table_row" cellspacing="0"  id="data_org" >
                        <tr>
                            <td style="max-width: 500px">
                                <textarea id="bodyTextarea" rows="" cols="" name="dataContext" style="width: 100%;height:192px"></textarea>
                            </td>
                        </tr>
                    </table>
                </div><!-- end#tab1 -->
            </div><!-- end.tab_container -->
        </div><!-- end.container-1 -->
    </form>
</div><!-- end.popup_box -->
</body>
</html>
