<%@ page contentType="text/html; charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager" %>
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
    <link href="<c:url value="/addon/bootstrap-5.3.2/css/bootstrap.min.css"/>" rel="stylesheet"/>
    <script src="<c:url value="/addon/bootstrap-5.3.2/js/bootstrap.bundle.min.js"/>"></script>

    <script>
        var url = '<c:url value="/onl/admin/adapter/adapterStatusSendHistory.json" />';
        var url_view = '<c:url value="/onl/admin/adapter/adapterStatusSendHistory.view" />';

        var roleString = "<%=SessionManager.getRoleIdString(request)%>";

        var select_useYn = new Array();
        var select_adptrMsgPtrnCdRows = new Array();
        var select_testMasterYnRows = new Array();

        function list(_page) {
            var page = "${param.page}";
            if (_page) page = _page;
            var postData = getSearchForJqgrid("cmd", "LIST"); //jqgrid에서는 object 로
            postData['searchStartTime'] = $("input[name=searchStartYYYYMMDD]").val().replace(/-/gi,"") + $("input[name=searchStartHHMM]").val();
            postData['searchEndTime'] = $("input[name=searchEndYYYYMMDD]").val().replace(/-/gi,"") + $("input[name=searchEndHHMM]").val();
            postData["sortName"] = '${param.sortName}';
            postData["sortOrder"] = "${param.sortOrder}";
            $("#grid").setGridParam({
                url: url,
                postData: postData,
                datatype: "json",
                sortName: '${param.sortName}',
                sortOrder: "${param.sortOrder}",
                page: page
            }).trigger("reloadGrid");
        }

        function fontFormatterFunction(cellvalue, options, rowObject) {
            if (cellvalue == 'true') {
                return "<span style='color: #0000FF' >" + cellvalue + "</span>";
            } else if (cellvalue == 'false') {
                return "<span style='color: #FF0000' >" + cellvalue + "</span>";
            } else {
                return cellvalue;
            }
        }

        function getStartTime() {
            var now = new Date();
            var tm = right("0" + now.getHours(), 2);
            tm += right("0" + now.getMinutes(), 2);

            tm = (Math.floor(tm.substr(0, 2)) * 60) + Math.floor(right(tm, 2)) - 5;
            tm = right("0" + parseInt(tm/60), 2) + right("0" + tm%60, 2);
            return tm + '00';
        }

        function getEndTime() {
            var now = new Date();
            var tm = right("0" + now.getHours(), 2);
            tm += right("0" + now.getMinutes(), 2);
            return tm + '59';
        }

        function toDateString(d) {
            var dateStr = d.replace(/^(\d{4})(\d\d)(\d\d)(\d\d)(\d\d)(\d\d)$/ , '$4:$5:$6 $2/$3/$1');
            return dateStr;
        }

        //10분후 시간셋팅
        function setTime(searchTime) {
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

        $(document).ready(function () {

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

            jqGridInit();

            $("#btn_search").click(function () {
                list("1");
            });

            $("input[name^=search]").keydown(function (key) {
                if (key.keyCode == 13) {
                    $("#btn_search").click();
                }
            });

            buttonControl();

        });

        function jqGridInit() {
            $('#grid').jqGrid({
                datatype: "local",
                mtype: 'POST',
                colNames: [
                    '서비스 타입',
                    '알림 채널',
                    '알림 레벨',
                    '메시지 타입',
                    '어댑터 그룹',
                    '인스턴스명',
                    '상태',
                    '메시지 시각',
                ],
                colModel: [
                    {name: 'datasourcename', align: 'center'},
                    {name: 'channel', align: 'center', width: 180},
                    {name: 'level', align: 'center', width: 180},
                    {name: 'type', align: 'center', width: 180},
                    {name: 'adaptergroup', align: 'center', width: 180},
                    {name: 'instance', align: 'center', width: 180},
                    {name: 'status', align: 'center', width: 180, formatter: fontFormatterFunction},
                    {name: 'sendtime', align: 'center', width: 180},
                ],
                jsonReader: {
                    repeatitems: false
                },
                pager: $('#pager'),
                page: '${param.page}',
                rowNum: '${rmsDefaultRowNum}',
                autoheight: true,
                height: $("#container").height(),
                autowidth: true,
                viewrecords: true,
                multiboxonly: false,
                sortname: '${param.sortName}',
                sortorder: '${param.sortOrder}',
                rowList: eval('[${rmsDefaultRowList}]'),
                loadComplete: function (d) {
                    //$(this).setGridParam({datatype:'local'});
                },
                loadError: function (jqXHR, textStatus, errorThrown) {
                    if (jqXHR.status == 401) {
                        alert('HTTP status code: ' + jqXHR.status + '\n' +
                            '에러:  세션이 종료되었습니다. ');
                        parent.location.href = '<%=request.getContextPath()%>/';
                    }

                },
                onSortCol: function (sidx, colnum, sort_order) {

                }

            });

            resizeJqGridWidth('grid', 'content_middle', '1000');

            $("#startDatepicker").datepicker();
            $("#endDatepicker").datepicker();

            list();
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
            <button type="button" class="cssbtn" id="btn_search" level="R"><i class="material-icons">search</i> <%= localeMessage.getString("button.search") %></button>
        </div>
        <div class="title">상태정보송신 History</div>
        <form id="ajaxForm">
            <table class="search_condition" cellspacing=0;>
                <tbody>
                <tr>
                    <th>알림 채널</th>
                    <td><input type="text" name="searchChannel"/></td>
                    <th>알림 레벨</th>
                    <td><input type="text" name="searchLevel"/></td>
                    <th>메시지 타입</th>
                    <td><input type="text" name="searchType"/></td>
                </tr>
                <tr>
                    <th>어댑터 그룹</th>
                    <td><input type="text" name="searchAdaptergroup"/></td>
                    <th>인스턴스 명</th>
                    <td><input type="text" name="searchInstance"/></td>
                    <th>메시지 시각</th>
                    <td style="width: 25%;">
                        <input type="text" name="searchStartYYYYMMDD" id="startDatepicker" readonly="readonly" value="" size="10" style="width:80px; border:1px solid #ebebec;">
                        <input type="text" name="searchStartHHMM" value="" size="8" style="width:80px; border:1px solid #ebebec;">
                        ~
                        <input type="text" name="searchEndYYYYMMDD" value="" id="endDatepicker" size="10" readonly="readonly" style="width:80px; border:1px solid #ebebec;">
                        <input type="text" name="searchEndHHMM" value="" size="8" style="width:80px; border:1px solid #ebebec;">
                    </td>
                </tr>
                </tbody>
            </table>
        </form>
        <table id="grid"></table>
        <div id="pager"></div>
    </div><!-- end content_middle -->
</div><!-- end right_box -->
</body>
</html>
