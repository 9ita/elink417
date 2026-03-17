<%@ page contentType="text/html; charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
    <link href="<c:url value="/addon/bootstrap-5.3.2/css/bootstrap.min.css"/>" rel="stylesheet"/>
    <script src="<c:url value="/addon/bootstrap-5.3.2/js/bootstrap.bundle.min.js"/>"></script>

    <script>
        var url = '<c:url value="/onl/admin/adapter/adapterStatusCurrent.json" />';
        var url_view = '<c:url value="/onl/admin/adapter/adapterStatusCurrent.view" />';

        function list(_page) {
            var page = "${param.page}";
            if (_page) page = _page;
            var postData = getSearchForJqgrid("cmd", "LIST"); //jqgrid에서는 object 로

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
            if (cellvalue === true) {
                return "<span style='color: #0000FF' >" + cellvalue + "</span>";
            } else if (cellvalue === false) {
                return "<span style='color: #FF0000' >" + cellvalue + "</span>";
            } else {
                return cellvalue;
            }
        }

        $(document).ready(function () {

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
                    '어댑터 그룹명',
                    '어댑터 그룹설명',
                    '인스턴스명',
                    '상태',
                ],
                colModel: [
                    { name: 'datasourceName', align: 'center'},
                    { name: 'adapterGroupName', align: 'left', width: 180},
                    { name: 'adapterGroupDesc', align: 'left', width: 400},
                    { name: 'instanceName', align: 'center', width: 100},
                    { name: 'status', align: 'center', width: 100, formatter: fontFormatterFunction},
                ],
                jsonReader: {
                    repeatitems: false
                },
                autowidth: true,
                rowNum : 10000,
                height: "550",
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
                    var gridPostData = getSearchForJqgrid("cmd", "LIST");
                    var sortorder = "";
                    if (sort_order == "")
                        sortorder = 'asc';
                    else
                        sortorder = sort_order;
                    gridPostData["sortName"] = sidx;
                    gridPostData["sortOrder"] = sortorder;
                }
            });

            resizeJqGridWidth('grid', 'content_middle', '1000');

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
        <div class="title"><%= localeMessage.getString("adapter.title")%>
        </div>
        <form id="ajaxForm">
            <table class="search_condition" cellspacing=0;>
                <tbody>
                <tr>
                    <th width="8%">어댑터 그룹명</th>
                    <td width="17%"><input type="text" name="searchAdapterGroupName" value="${param.searchAdapterGroupName}"></td>
                    <th width="8%">어댑터 그룹설명</th>
                    <td width="17%"><input type="text" name="searchAdapterGroupDesc" value="${param.searchAdapterGroupDesc}"></td>
                    <th width="8%">인스턴스명</th>
                    <td width="17%"><input type="text" name="searchInstanceName" value="${param.searchInstanceName}"></td>
                    <th width="8%">상태</th>
                    <td width="17%">
                        <div class="select-style">
                            <select name="searchStatus" id="searchStatus">
                                <option value="">ALL</option>
                                <option value="true">true</option>
                                <option value="false">false</option>
                            </select>
                        </div>
                    </td>
                </tr>
                </tbody>
            </table>
        </form>
        <table id="grid"></table>
    </div><!-- end content_middle -->
</div><!-- end right_box -->
</body>
</html>
