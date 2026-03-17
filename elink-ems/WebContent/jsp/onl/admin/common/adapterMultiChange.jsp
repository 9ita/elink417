<%@ page language="java" contentType="text/html; charset=utf-8" %>
<%@ page import="java.io.*" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%@ page import="com.eactive.eai.common.util.SystemUtil" %>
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

    <style>
        /** Simple Modal **/
        .modal {
            display: none;
            position: fixed;
            z-index: 9;
            padding-top: 100px;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            overflow: auto;
            background-color: rgb(0, 0, 0);
            background-color: rgba(0, 0, 0, 0.4);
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
            z-index: 10;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            background-color: rgb(0, 0, 0);
            background-color: rgba(0, 0, 0, 0.4);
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
        const url = '<c:url value="/onl/admin/common/adapterMultiChange.json" />';
        const url_view = '<c:url value="/onl/admin/common/adapterMultiChange.view" />';

        const roleString = "<%=SessionManager.getRoleIdString(request)%>";
        const stgSvr = <%=SystemUtil.isStagingServer()%>;

        function init() {
            $.ajax({
                type: "POST",
                url: url,
                dataType: "json",
                data: {cmd: 'LIST_TARGET_ADAPTER_COMBO', codeGroupArr: 'TARGET_ADAPTER_COMBO'},
                success: function (json) {
                    new makeOptions("CODE", "NAME").setObj($("select[name=searchTargetAdapter]")).setNoValueInclude(true).setNoValue('', '전체').setData(json.list).rendering();
                    new makeOptions("CODE", "NAME").setObj($("select[name=targetAdapter]")).setData(json.list).rendering();
                },
                error: function (e) {
                    alert(e.responseText);
                }
            });
        }

        function setBtnControl(roleString, condiVal, compoId) {
            var strRole = roleString;
            var strVal = condiVal;
            var arrRoleID = strRole.split(',');
            var arrVal = strVal.split(',');
            var flag = false;

            $(arrRoleID).each(function (i, role) {
                $(arrVal).each(function (j, val) {
                    if (role == val) {
                        flag = true;
                        return false;
                    }
                });
            });
            if (flag)
                $("#" + compoId).show();
            else
                $("#" + compoId).hide();
        }


        $(document).ready(function () {

            init();

            var gridPostData = getSearchForJqgrid("cmd", "LIST"); //jqgrid에서는 object 로
            gridPostData['searchTargetAdapter'] = '';
            gridPostData['searchPsvintfacdsticName'] = 'SYNC';

            $('#grid').jqGrid({
                url: url,
                datatype: "json",
                mtype: 'POST',
                postData: gridPostData,
                colNames: [
                    '<%= localeMessage.getString("eaiMessage.eaiBzwkDstCd")%> ',
                    '<%= localeMessage.getString("eaiMessage.extBizCd")%> ',
                    '<%= localeMessage.getString("eaiMessage.ifIdKeyVal")%>',
                    '<%= localeMessage.getString("eaiMessage.eaiSvcName")%> ',
                    '<%= localeMessage.getString("eaiMessage.eaiSvcDesc")%> ',
                    '타겟 어댑터',
                    '<%= localeMessage.getString("eaiMessage.svcMotivUsedStcd")%>',
                    '<%= localeMessage.getString("eaiMessage.psvintfacdsticName")%>',
                    '<%= localeMessage.getString("eaiMessage.queueName")%> ',
                    '<%= localeMessage.getString("eaiMessage.flowCtrlRoutName")%> ',
                    '<%= localeMessage.getString("eaiMessage.tranType")%> ',
                    'TRANTYPE'
                ],
                colModel: [
                    {name: 'EAIBZWKDSTCD', align: 'center', sortable: false, width: 20},
                    {name: 'EXTBIZCD', align: 'center', width: 30, hidden: true},
                    {name: 'REFKEY', align: 'left', width: 50, hidden: true},
                    {name: 'EAISVCNAME', align: 'left', width: 50},
                    {name: 'EAISVCDESC', align: 'left', width: 100},
                    {name: 'PSVSYSADPTRBZWKGROUPNAME', align: 'left', width: 100},
                    {name: 'SVCMOTIVUSEDSTCD', align: 'center', width: 50},
                    {name: 'PSVINTFACDSTICNAME', align: 'center', width: 50},
                    {name: 'NONMOTIVROUTURINAME', align: 'left', width: 90, hidden: true},
                    {name: 'FLOWCTRLROUTNAME', align: 'center', width: 50},
                    {name: 'TRANTYPE', align: 'center', width: 30},
                    {name: 'TRANTYPE_CODE', align: 'center', width: 30, hidden: true}
                ],
                jsonReader: {
                    repeatitems: false
                },
                multiselect: true,
                multiboxonly: false,
                pager: $('#pager'),
                page: '${param.page}',
                rowNum: '${rmsDefaultRowNum}',
                autoheight: true,
                height: $("#container").height(),
                autowidth: true,
                viewrecords: true,
                rowList: eval('[${rmsDefaultRowList}]'),
                gridComplete: function (d) {
                    var colModel = $(this).getGridParam("colModel");
                    for (var i = 0; i < colModel.length; i++) {
                        $(this).setColProp(colModel[i].name, {sortable: false});	//그리드 헤더 화살표 삭제(정렬X)
                    }

                },
                loadComplete: function (d) {
                },
                loadError: function (jqXHR, textStatus, errorThrown) {
                    if (jqXHR.status == 401) {
                        alert('HTTP status code: ' + jqXHR.status + '\n' + '에러:  세션이 종료되었습니다. ');
                        parent.location.href = '<%=request.getContextPath()%>/';
                    }

                },
                ondblClickRow: function (rowId) {

                }
            });
            resizeJqGridWidth('grid', 'content_middle', '1000');

            //거래처리 update
            $("#btn_modify").click(function () {
                var id = "grid";
                var params = new Array();
                var ids = $("#grid").jqGrid('getDataIDs');
                var chkcnt = 0;

                for (var i = 0; i < ids.length; i++) {
                    if ($("input:checkbox[id='jqg_" + id + "_" + ids[i] + "']").is(":checked")) {
                        var rowObject = $("#grid").getRowData(ids[i]);
                        params.push(rowObject['EAISVCNAME'])
                        chkcnt++;
                    }
                }

                if (chkcnt == 0) {
                    alert("서비스를 선택해 주세요");
                    return false;
                }

                if (confirm("선택한 서비스를 수정하시겠습니까?")) {
                    var postData = [];
                    postData.push({name: "cmd", value: "CHANGE_TARGET_ADAPTER"});
                    postData.push({name: "targetAdapter", value: $("[name=targetAdapter]").val()});
                    postData.push({name: "eaiSvcName", value: params.join(',')});

                    $.ajax({
                        type: "POST",
                        url: url,
                        dataType: "json",
                        data: postData,
                        success: function (json) {
                            alert(json.message);
                            $("#btn_search").click();
                        },
                        error: function (e) {
                            alert("error" + e.responseText);
                        }
                    });
                } else {
                    return false;
                }

            });

            $("#btn_search").click(function () {
                $("#grid").setGridParam({postData: getSearchForJqgrid("cmd", "LIST"), page: "1"}).trigger("reloadGrid");
            });

            //검색값  enter시  조회
            $("input[name^=search]").keydown(function (key) {
                if (key.keyCode == 13) {
                    $("#btn_search").click();
                }
            });

            var modal_choice_adapter = document.getElementById("modal_choice_adapter");

            $("#btn_choice_adapter").click(function () {
                modal_choice_adapter.style.display = "block";
            });

            window.onclick = function (event) {
                if (event.target == modal_choice_adapter) {
                    modal_choice_adapter.style.display = "none";
                }
            }

            buttonControl();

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
            <button type="button" class="cssbtn" id="btn_choice_adapter" level="R"><i class="material-icons">change_circle</i> <%= localeMessage.getString("button.convert") %>
            </button>
            <button type="button" class="cssbtn" id="btn_search" level="R"><i
                    class="material-icons">search</i> <%= localeMessage.getString("button.search") %>
            </button>
        </div>
        <div class="title">어댑터 일괄변경</div>

        <table class="search_condition" cellspacing=0;>
            <tbody>
            <tr>
                <th>타겟 어댑터</th>
                <td>
                    <div style="position: relative; width: 100%;">
                        <select name="searchTargetAdapter" value="${param.searchTargetAdapter}"></select>
                    </div>
                </td>
                <th style="width:120px;"><%= localeMessage.getString("eaiMessage.eaiBzwkDstCd")%>
                </th>
                <td>
                    <input type="text" name="searchEaiBzwkDstcd" value="${param.searchEaiBzwkDstcd}">
                </td>
            </tr>
            <tr>
                <th style="width:120px;"><%= localeMessage.getString("eaiMessage.eaiSvcName")%>
                </th>
                <td>
                    <input type="text" name="searchEaiSvcName" value="${param.searchEaiSvcName}">
                </td>
                <th style="width:120px;"><%= localeMessage.getString("eaiMessage.eaiSvcDesc")%>
                </th>
                <td>
                    <input type="text" name="searchEaiSvcDesc" value="${param.searchEaiSvcDesc}">
                </td>
            </tr>
            </tbody>
        </table>

        <table id="grid"></table>
        <div id="pager"></div>

    </div><!-- end content_middle -->

    <div id="modal_choice_adapter" class="modal">
        <div class="modal-content" style="display: block;">
            <h3>변경할 타겟 어댑터 지정</h3>
            <div align="right" style="margin-bottom: 10px;">
                <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
                    <tbody>
                    <tr>
                        <th style="width: 150px;">어댑터 코드</th>
                        <td>
                            <div style="position: relative; width: 100%;">
                                <select name="targetAdapter"></select>
                            </div>
                        </td>
                        <th style="width: 150px;">전환</th>
                        <td align="center" style="width: 10%;">
                            <button style="display: none;" type="button" class="cssbtn" id="btn_modify" level="R"><i
                                    class="material-icons">change_circle</i><%= localeMessage.getString("button.convert") %>
                            </button>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

</div><!-- end right_box -->
</body>
</html>

