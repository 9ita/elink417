<%@ page language="java" contentType="text/html; charset=utf-8" %>
<%@ page import="java.io.*" %>
<%@ page import="com.eactive.eai.rms.common.login.SessionManager" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
    response.setHeader("Pragma", "No-cache");
    response.setHeader("Cache-Control", "no-cache");
    response.setHeader("Expires", "0");
    String userId = SessionManager.getUserId(request);
    String userNm = SessionManager.getUserName(request);
    String rollId = SessionManager.getRoleIdString(request);

    String arr[] = rollId.split(",");
    for (int i = 0; i < arr.length; i++) {
        rollId = arr[i];
        if ("admin".equals(arr[i]) || "dept_admin".equals(arr[i])) {
            rollId = "admin";
        }
    }
%>

<html>
<head>
    <title></title>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">
    <jsp:include page="/jsp/common/include/css.jsp"/>
    <jsp:include page="/jsp/common/include/script.jsp"/>
    <script language="javascript" src="<c:url value="/js/jexcel.js"/>"></script>
    <%-- <script language="javascript" src="<c:url value="/js/jsuites.js"/>"></script>
<script language="javascript" src="<c:url value="/js/jsuites.webcomponents.js"/>"></script> --%>
    <link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/jexcel.css"/>"></link>
    <%-- <link rel="stylesheet" type="text/css" media="screen" href="<c:url value="/css/jsuites.css"/>" ></link> --%>

    <style>
        /** Simple Modal **/
        .modal {
            display: none;
            position: fixed;
            z-index: 5;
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
            background-color: rgba(0,0,0,0.1);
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

    <script language="javascript">

        var roleString = "<%=SessionManager.getRoleIdString(request)%>";
        var isDetail = false;
        var isTemp = false;   //임시저장 여부

        var url = '<c:url value="/bat/admin/interface/interfaceMan2.json" />';
        var url_view = '<c:url value="/bat/admin/interface/interfaceMan2.view" />';

        var dat = {};
        var delFlag = "";
        var ex1 = /^[0-9]{2,2}[0-9]{2,2}$/;
        var delYN = "N";  //삭제버튼 클릭시 Y로 변경

        var gridArray = [];
        var columns;
        var columnNames;
        var dataType;
        var toolbarHtml;

        var sourceAdapters = [];
        var targetAdapters = [];

        function unformatterFunction(cellvalue, options, rowObject) {
            return "";
        }

        function formatterFunction(cellvalue, options, rowObject) {
            var rowId = options["rowId"];
            return "<img id='btn_pop_delete' name='img_" + rowId + "' src=<c:url value='/images/bt/pop_delete.gif' /> />";
        }

        $(function () {
            $(document).tooltip({
                content: function () {
                    return $(this).prop('title');
                }
            })
        });

        $(document).ready(function () {

            var modal2 = document.getElementById("modal2");
            window.onclick = function (event) {
                if (event.target == modal2) {
                    modal2.style.display = "none";
                }
            }

            var returnUrl = getReturnUrlForReturn();

            $("input[name=sndrcvstarthms]").val("0005");
            $("input[name=sndrcvendhms]").val("2359");
            $("input[name=daycycletime]").val("0001");
            $("input[name=sndrcvstarthms]").inputmask("99:99", {'autoUnmask': true});
            $("input[name=sndrcvendhms]").inputmask("99:99", {'autoUnmask': true});
            $("input[name=daycycletime]").inputmask("99:99", {'autoUnmask': true});

            var key = "${param.intfId}";
            delFlag = "${param.delFlag}";

            if (key != "" && key != "null") {
                isDetail = true;
            }
            delFlag = "${param.delFlag}";

            // jexcel grid 초기화
            const file2dbGrid = initializeEditGrid('file2dbGrid');
            const db2fileGrid = initializeEditGrid('db2fileGrid');
            const db2dbGrid_source = initializeEditGrid('db2dbGrid_source');
            const db2dbGrid_target = initializeEditGrid('db2dbGrid_target');

            selectAdapters();

            //처리유형 선택 이벤트
            $("#batchtype").on('change', function () {

                // 타입을 4 개로 분류
                // FF : FILE2FILE, DD : DB2DB, FD : FILE2DB, DF : DB2FILE, DN : DB2DB-대용량
                if ($("#batchtype").val() == "FF") {
                    // file2file
                    $("#step_head").attr("rowspan", "9");
                    $("tr[name='trFile2file']").show();
                    $("tr[name='trDb2db']").hide();
                    $("tr[name='trDb2file']").hide();
                    $("tr[name='trFile2db']").hide();
                } else if ($("#batchtype").val() == "DD") {
                    // db2db
                    $("#step_head").attr("rowspan", "7");
                    $("tr[name='trFile2file']").hide();
                    $("tr[name='trDb2db']").show();
                    $("tr[name='trDb2file']").hide();
                    $("tr[name='trFile2db']").hide();
                } else if ($("#batchtype").val() == "DN") {
                    // db2db
                    $("#step_head").attr("rowspan", "7");
                    $("tr[name='trFile2file']").hide();
                    $("tr[name='trDb2db']").show();
                    $("tr[name='trDb2file']").hide();
                    $("tr[name='trFile2db']").hide();
                    $(".db2db-layout").hide();
                } else if ($("#batchtype").val() == "DF") {
                    // db2file
                    $("#step_head").attr("rowspan", "9");
                    $("tr[name='trFile2file']").hide();
                    $("tr[name='trDb2db']").hide();
                    $("tr[name='trDb2file']").show();
                    $("tr[name='trFile2db']").hide();
                } else if ($("#batchtype").val() == "FD") {
                    // file2db
                    $("#step_head").attr("rowspan", "9");
                    $("tr[name='trFile2file']").hide();
                    $("tr[name='trDb2db']").hide();
                    $("tr[name='trDb2file']").hide();
                    $("tr[name='trFile2db']").show();
                }

                console.log("batchtype Changed:" + Date.now());
                resetPopAdaptersList("src");
                resetPopAdaptersList("tgt");

                //setPollingCycle();
            });
            //기동유형 선택 이벤트
            $("#eventCallVal").on('change', function () {
                if ($("#eventCallVal").val() == "0") {  //스케줄(디퍼드)
                    $("#sndrcvstarthms").prop("disabled", false);       //폴링시작시간
                    $("#sndrcvendhms").prop("disabled", false);       //폴링종료시간
                    $("#daycycletime").prop("disabled", false);            //폴링주기
                } else {
                    $("#sndrcvstarthms").prop("disabled", true);       //폴링시작시간
                    $("#sndrcvendhms").prop("disabled", true);       //폴링종료시간
                    $("#daycycletime").prop("disabled", true);            //폴링주기
                    $("#sndrcvstarthms").val("");       //폴링시작시간
                    $("#sndrcvendhms").val("");       //폴링종료시간
                    $("#daycycletime").val("");            //폴링주기
                }
                //setPollingCycle();
            });

            $.ajax({
                type: "POST",
                url: url,
                dataType: "json",
                data: {
                    cmd: 'DETAIL_INIT_COMBO'   //화면의 셀렉트박스 리스트 조회
                    , gubun: 'BATCH'
                },
                success: function (json) {
                    new makeOptions("PRPTYID", "PRPTYDETAIL").setObj($("select[name=srcBzSystemCd]")).setNoValueInclude(true).setNoValue('', '<%= localeMessage.getString("combo.all")%>').setData(json.bzSysList).setFormat(codeNameOptionFormat).rendering();          //소스정보.시스템코드
                    new makeOptions("PRPTYID", "PRPTYDETAIL").setObj($("select[name=tgtBzSystemCd]")).setNoValueInclude(true).setNoValue('', '<%= localeMessage.getString("combo.all")%>').setData(json.bzSysList).setFormat(codeNameOptionFormat).rendering();          //터갯정보.시스템코드
                    new makeOptions("CODE", "NAME").setObj($("select[name=workgrpcd]")).setNoValueInclude(true).setNoValue('', '<%= localeMessage.getString("combo.all")%>').setData(json.bizList).setFormat(codeNameOptionFormat).rendering();

                    $("#workgrpcd").val(dat.APP_CD);                          //APP코드
                    $("#workgrpcd").change();

                    $("#srcBzSystemCd").val(dat.SRC_BZ_SYSTEM_CD);        //소스정보.시스템코드
                    $("#srcBzSystemCd").change();
                    $("#tgtBzSystemCd").val(dat.TGT_BZ_SYSTEM_CD);        //타겟정보.시스템코드
                    $("#tgtBzSystemCd").change();

                    init(url, key, detail);
                },
                error: function (e) {
                    alert(e.responseText);
                }
            });

            //임시저장
            $("#btn_temp").on('click', function () {
                var postData = $('#ajaxForm').serializeArray();
                postData.push({name: "author", value: $("#authorId").val()}
                    , {name: "gubun", value: "INB"}           //구분 : INB(대내배치)
                    , {name: "cmd", value: "UPDATE_TEMP"}
                );
                $.ajax({
                    type: "POST",
                    url: url,
                    data: postData,
                    success: function (args) {
                        if (args.result == "0") {
                            dat = args;
                            editDisp(args, false);
                            alert("<%= localeMessage.getString("interface.message1") %>".formatLocale(args.intfid));
                        } else {
                            alert("<%= localeMessage.getString("interface.message2") %>");
                        }

                        //goNav(returnUrl);//LIST로 이동
                    },
                    error: function (e) {
                        alert(e.responseJSON.errorMsg);
                    }
                });
            });

            $("#btn_modify").on('click', function () {
                var vCmd = "";
                if (isDetail) {
                    vCmd = "UPDATE";
                } else {
                    vCmd = "INSERT";
                }

                if (isTemp) {
                    vCmd = "INSERT";
                }

                if (!isValid()) {
                    return;
                }
                var postData = $('#ajaxForm').serializeArray();
                if (vCmd == "UPDATE") {
                    postData.push({name: "cmd", value: vCmd}
                        , {name: "intfId", value: $("#intfId").val()}
                        , {name: "batchtype", value: $("#batchtype").val()}
                    );
                } else {
                    postData.push({name: "cmd", value: vCmd});
                }

                let batchType = $("#batchtype").val();

                const f2dGStr = JSON.stringify(gridArray['file2dbGrid'].getJson()).replaceAll('\\u0000', '');
                gridArray['file2dbGrid'].setData(JSON.parse(f2dGStr));

                const d2fGStr = JSON.stringify(gridArray['db2fileGrid'].getJson()).replaceAll('\\u0000', '');
                gridArray['db2fileGrid'].setData(JSON.parse(d2fGStr));

                const d2dGStrSrc = JSON.stringify(gridArray['db2dbGrid_source'].getJson()).replaceAll('\\u0000', '');
                const d2dGStrTgt = JSON.stringify(gridArray['db2dbGrid_target'].getJson()).replaceAll('\\u0000', '');
                gridArray['db2dbGrid_source'].setData(JSON.parse(d2dGStrSrc));
                gridArray['db2dbGrid_target'].setData(JSON.parse(d2dGStrTgt));

                if (batchType == "FD") {
                    postData.push({name: "checkYn", value: $("#fd_checkYn").val()});
                    postData.push({name: "gridF2d", value: JSON.stringify(gridArray['file2dbGrid'].getJson())});
                } else if (batchType == "DF") {
                    postData.push({name: "nextOption", value: $("#df_nextOption").val()});
                    postData.push({name: "gridF2d", value: JSON.stringify(gridArray['db2fileGrid'].getJson())});
                } else if (batchType == "DD") {
                    postData.push({name: "gridD2d_source", value: JSON.stringify(gridArray['db2dbGrid_source'].getJson())});
                    postData.push({name: "gridD2d_target", value: JSON.stringify(gridArray['db2dbGrid_target'].getJson())});
                } else if (batchType == "FF") {
                    postData.push({name: "checkYn", value: $("#ff_checkYn").val()});
                    postData.push({name: "nextOption", value: $("#ff_nextOption").val()});
                }

                // 결과 확인 쿼리 사용여부
                let strBatchType = $("#batchtype").val();

                if (strBatchType == "DD" || batchType == "DN") {
                    postData.push({
                        name: "trnsRsltRflctYn",
                        value: $("input[name='trnsD2dRsltRflctYn']:checked").val()
                    });
                }

                if (strBatchType == "DF") {
                    postData.push({
                        name: "trnsRsltRflctYn",
                        value: $("input[name='trnsD2fRsltRflctYn']:checked").val()
                    });
                }

                $.ajax({
                    type: "POST",
                    url: url,
                    data: postData,
                    success: function (args) {
                        dat = args;
                        alert("<%= localeMessage.getString("interface.message4") %>".formatLocale(args.intfid));
                        goNav(returnUrl);//LIST로 이동
                    },
                    error: function (e) {
                        alert(e.responseJSON.errorMsg);
                    },
                    beforeSend: function () {
                        loadingModal.style.display = "flex";
                    },
                    complete: function () {
                        loadingModal.style.display = "none";
                    }
                });
            });


            $("#btn_delete").on('click', function () {
                var vMsg = $("#intfId").val() + "를 삭제하시겠습니까?";
                var vStatus = dat.STATUS;
                var isDeployDelete = true;
                if (!confirm(vMsg)) {
                    return;
                }

                var postData = $('#ajaxForm').serializeArray();
                postData.push({name: "cmd", value: "DELETE"}
                    , {name: "delFlag", value: "Y"}
                    , {name: "userId", value: "<%= userId %>"}
                    , {name: "intfId", value: $("#intfId").val()}
                );
                $.ajax({
                    type: "POST",
                    url: url,
                    dataType: "json",
                    data: postData,
                    success: function (args) {
                        alert("삭제 되었습니다.");
                        goNav(returnUrl);//LIST로 이동
                    },
                    error: function (e) {
                        alert(e.responseJSON.errorMsg);
                        //alert(e.responseText);
                    },
                    beforeSend: function () {
                        loadingModal.style.display = "flex";
                    },
                    complete: function () {
                        loadingModal.style.display = "none";
                    }
                });
            });

            //어드민권한:삭제된 인터페이스를 정상건으로 복원하는 기능
            $("#btn_restore").on('click', function () {
                if (!confirm("<%= localeMessage.getString("interface.message16") %>".formatLocale($("#intfId").val()))) {
                    return;
                }
                var postData = $('#ajaxForm').serializeArray();
                postData.push({name: "cmd", value: "UPDATE_BATCH_RESTORE"}
                    , {name: "delFlag", value: "N"}
                    , {name: "userId", value: "<%= userId %>"}
                );

                $.ajax({
                    type: "POST",
                    url: url,
                    dataType: "json",
                    data: postData,
                    success: function (json) {
                        dat = json;
                        if (dat.result == "0") {
                            editDisp(dat, false);
                            alert("<%= localeMessage.getString("interface.message8") %>".formatLocale(dat.intfid));
                        } else {
                            alert("<%= localeMessage.getString("interface.message6") %>");
                        }

                        //goNav(returnUrl);//LIST로 이동
                    },
                    error: function (e) {
                        alert(e.responseJSON.errorMsg);
                        //alert(e.responseText);
                    }
                });
            });

            $("#btn_previous").on('click', function () {
                goNav(returnUrl);//LIST로 이동
            });

            // Excel upload
            $("#multiform").submit(fileupload);

            //소스시스템코드 선택 이벤트
            $("#srcBzSystemCd").on('change', function () {
                var idx = $("#srcBzSystemCd option").index($("#srcBzSystemCd option:selected"));
                // $("#srcBzSystemNm").html($("#srcBzSystemCd option:selected").text().substring($("#srcBzSystemCd option:selected").text().indexOf(")") + 1, $("#srcBzSystemCd option:selected").text().length));
            });
            //타겟시스템코드 선택 이벤트
            $("#tgtBzSystemCd").on('change', function () {
                var idx = $("#tgtBzSystemCd option").index($("#tgtBzSystemCd option:selected"));
                // $("#tgtBzSystemNm").html($("#tgtBzSystemCd option:selected").text().substring($("#tgtBzSystemCd option:selected").text().indexOf(")") + 1, $("#tgtBzSystemCd option:selected").text().length));
            });
            //APP코드 선택 이벤트
            $("#workgrpcd").on('change', function () {
                var idx = $("#workgrpcd option").index($("#workgrpcd option:selected"));
                $("#appNm").text($("#workgrpcd option:selected").text().substring($("#workgrpcd option:selected").text().indexOf(")") + 1, $("#workgrpcd option:selected").text().length));
            });
            //소스정보.APP코드 선택 이벤트
            $("#srcAppCd").on('change', function () {
                var idx = $("#srcAppCd option").index($("#srcAppCd option:selected"));
                $("#srcAppNm").html($("#srcAppCd option:selected").text().substring($("#srcAppCd option:selected").text().indexOf("[") + 1, $("#srcAppCd option:selected").text().indexOf("]")));
            });
            //타겟정보.APP코드 선택 이벤트
            $("#tgtAppCd").on('change', function () {
                var idx = $("#tgtAppCd option").index($("#tgtAppCd option:selected"));
                $("#tgtAppNm").html($("#tgtAppCd option:selected").text().substring($("#tgtAppCd option:selected").text().indexOf("[") + 1, $("#tgtAppCd option:selected").text().indexOf("]")));
            });

            //엑셀 업로드
            $("#btn_excel_import").on('click', function (event) {
                if (!confirm("<%= localeMessage.getString("interfaceBatch.message3") %>")) {
                    return;
                }
                if (window.FormData !== undefined) {
                    $("#file").click();
                } else {
                    if ($("#file").val() == "") {
                        return;
                    }
                }
            });

            $('#file').on('change', function () {
                if ($(this).val() == "") {
                    return;
                }

                $("#multiform").submit();
                $(this).val('');
            });


            //user리스트 팝업호출
            $("#btn_user_list").on('click', function () {
                userList($("#authorId"), $("#authorNm"));
            });

            //소스정보.담당자검색 팝업
            $("#btn_srcAuthor").on('click', function () {
                userList($("#srcAuthor"), $("#srcAuthorNm"));
            });
            //타겟정보.담당자검색 팝업
            $("#btn_tgtAuthor").on('click', function () {
                userList($("#tgtAuthor"), $("#tgtAuthorNm"));
            });

            //담당자ID EnterKey
            $("#authorId").on('keydown', function (key) {
                if (key.keyCode != 13) {
                    return;
                }
                getAuthorNm(key, $("#authorId").val(), $("#authorNm"));
            });
            //소스정보.담당자ID EnterKey
            $("#srcAuthor").on('keydown', function (key) {
                if (key.keyCode != 13) {
                    return;
                }
                getAuthorNm(key, $("#srcAuthor").val(), $("#srcAuthorNm"));
            });
            //타겟정보.담당자ID EnterKey
            $("#tgtAuthor").on('keydown', function (key) {
                if (key.keyCode != 13) {
                    return;
                }
                getAuthorNm(key, $("#tgtAuthor").val(), $("#tgtAuthorNm"));
            });

            $("#btn_sync").on('click', function () {
                if ($('#intfId').val() == "") {
                    return false;
                }

                $.ajax({
                    type: "POST",
                    url: url,
                    dataType: "json",
                    async: false,
                    data: {cmd: "TRANSACTION_SYNC_BATCH", intfId: $('#intfId').val(), deleteYN: delYN},
                    success: function (json) {
                        if (status != undefined && status == 'fail') {
                            alert(json.errorMsg);
                            return;
                        }
                        var data = "";
                        if (delYN == "Y") {
                            if (json.failCnt == 0) {
                                //$("#statusNm").text("배포");
                                dat.STATUS = "R";
                                dat.STATUS_NM = "배포";
                                //$("#deployCnt").val((Number($("#deployCnt").val())  + 1));
                                data += "삭제 되었습니다." + "\n\n";
                            } else {
                                data += "전문공유 오류로 삭제 되지 않았습니다.\n하단의 전문공유결과를 확인하세요." + "\n\n";
                                delYN = "N";
                            }
                        }
                        var data = "----result----" + "\n";
                        data += "<%= localeMessage.getString("interface.successCount") %>(" + json.succCnt + ")" + "\n";
                        data += "<%= localeMessage.getString("interface.failedCount") %>(" + json.failCnt + ")" + "\n";

                        $.each(json.result, function (key, value) {
                            data += key + "\n";
                            data += value + "\n";
                        });
                        alert(data);

                    },
                    error: function (e) {
                        //alert(e.responseJSON.errorMsg);
                        alert(e.responseText);
                    }
                });
                if (delYN == "Y") {
                    goNav(returnUrl); //LIST로 이동
                }
            });

            //전문공유로그보기
            $("#btn_sync_log").click(function () {
                var args = new Object();
                args['intfId'] = $('#intfId').val();
                var url2 = url_view + "?cmd=SYNC_LOG";
                var result = showModal(url2, args, 1070, 650, function (arg) {
                }, "YES");
            });


            //엑셀 다운로드
            $("#btn_excel_export").on('click', function (event) {
                event.stopPropagation(); // Do not propagate the event.
                if (!isDetail) {
                    return false;
                }
                $("#downloadInfId").val($("#intfId").val());

                var link = document.createElement('a');
                document.body.appendChild(link);
                link.href = "/monitoring/iim/interface/interfaceMan2.json?cmd=LIST_DOWNLOAD_EXCEL&section=EAIB&infId=" + $("#intfId").val();
                link.click();

            });

            // 데이터추출쿼리 팝업
            $("button[id$='ExtractQuery']").on('click', function (event) {
                event.stopPropagation(); // Do not propagate the event.
                var setObj = $(this).closest("tr").find("textarea[id$='ExtractQuery']");
                var args = new Object();
                args['queryGbn'] = "E";
                args['intfId'] = $('#intfId').val();
                args['query'] = setObj.val();

                var url2 = '<c:url value="/bat/admin/interface/interfaceMan2.view" />';
                url2 = url2 + "?cmd=QUERYPOPUP";
                var result = showModal(url2, args, 800, 900, function (arg) {
                    var args = null;
                    if (arg == null || arg == undefined) {//chrome
                        args = this.dialogArguments;
                        args.returnValue = this.returnValue;
                    } else {//ie
                        args = arg;
                    }

                    if (!args || !args.returnValue) return;
                    var ret = args.returnValue;
                    setObj.val(ret['query']);             //데이터추출쿼리

                });
            });

            // 결과반영쿼리조회 팝업
            $("button[id$='RsltRflctQuery']").on('click', function (event) {
                event.stopPropagation(); // Do not propagate the event.
                var setObj = $(this).closest("tr").find("textarea[id$='RsltRflctQuery']");
                var args = new Object();
                args['queryGbn'] = "R";
                args['intfId'] = $('#intfId').val();
                args['query'] = setObj.val();

                var url2 = '<c:url value="/bat/admin/interface/interfaceMan2.view" />';
                url2 = url2 + "?cmd=QUERYPOPUP";
                var result = showModal(url2, args, 800, 900, function (arg) {
                    var args = null;
                    if (arg == null || arg == undefined) {//chrome
                        args = this.dialogArguments;
                        args.returnValue = this.returnValue;
                    } else {//ie
                        args = arg;
                    }

                    if (!args || !args.returnValue) return;
                    var ret = args.returnValue;
                    setObj.val(ret['query']);         //결과반영쿼리

                });
            });

            // 데이터적재쿼리조회 팝업
            $("button[id$='LoadQuery']").on('click', function (event) {
                event.stopPropagation(); // Do not propagate the event.
                var setObj = $(this).closest("tr").find("textarea[id$='LoadQuery']");
                var args = new Object();
                args['queryGbn'] = "L";
                args['intfId'] = $('#intfId').val();
                args['query'] = setObj.val();

                var url2 = '<c:url value="/bat/admin/interface/interfaceMan2.view" />';
                url2 = url2 + "?cmd=QUERYPOPUP";
                var result = showModal(url2, args, 800, 900, function (arg) {
                    var args = null;
                    if (arg == null || arg == undefined) {//chrome
                        args = this.dialogArguments;
                        args.returnValue = this.returnValue;
                    } else {//ie
                        args = arg;
                    }

                    if (!args || !args.returnValue) return;
                    var ret = args.returnValue;
                    setObj.val(ret['query']);               //결과반영쿼리

                });
            });

            $("#btn_regex_valid_1").click(function (event) {
                modal2.style.display = "block";
                $("#modalFileNamePattern").val($("#srcF2fFileNm").val());
            });

            $("#btn_regex_valid_2").click(function (event) {
                modal2.style.display = "block";
                $("#modalFileNamePattern").val($("#srcF2dFileNm").val());
            });

            $("#btn_modal_regex_valid_check").click(function (event) {
                $.ajax({
                    url: url,
                    data: {
                        cmd: 'DETAIL_REGEX_VALID',
                        regex: $("#modalFileNamePattern").val(),
                        realFileName: $("#modalRealFileName").val()
                    },
                    dataType: "json",
                    type: "POST",
                    success: function (response) {
                        alert(response);
                    },
                    error: function (e) {
                        alert(e.responseText);
                    }
                });
            });

            // 시스템 코드 변경 이벤트
            $("select[id$='BzSystemCd']").on('change', function (event) {
                event.stopPropagation();
                resetPopAdaptersList($(this).prop("id").substring(0, 3));
            })

            $("#btn_deployFileDownload").click(function () {

                let url_deployFileDownload = '<c:url value="/deployresource" />' + "/BAT/INTERFACE/" + $("[name=intfId]").val() + "/download.do";

                console.log(url_deployFileDownload);

                /* jQuery 1.12.1 버전에서는 responseType 을 blob으로 사용할 수 없어 fetch로 대체하였습니다. 2023. 08. 23. sunwook */
                fetch(url_deployFileDownload)
                    .then(response => {
                        const contentDisposition = response.headers.get('Content-Disposition');
                        let filename = 'error.txt';
                        if (contentDisposition) {
                            const filenameMatch = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/.exec(contentDisposition);
                            if (filenameMatch && filenameMatch[1]) {
                                filename = filenameMatch[1].replace(/['"]/g, '');
                            }
                        }

                        return response.blob().then(blob => {
                            return {blob, filename};
                        });
                    })
                    .then(({blob, filename}) => {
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

            });

            buttonControl(isDetail);
            titleControl(isDetail);

            if(!isDetail) {
                $("#batchtype").trigger('change');
                $("#eventCallVal").trigger('change');
            }

            if (roleString.includes('admin')) {
                $("#btn_deployFileDownload").show();
            } else {
                // $("#intfId").prop("disabled", true);
            }

        });

        //JEXCEL 관련 함수 시작

        function initializeEditGrid(gridId) {
            const itemTypes = ['Field'];
            const dataTypes = [
                {id: '1', name: 'varchar'}
                , {id: '2', name: 'number'}
            ]
            columns = [ // for columnData prop
                {
                    title: '한글명',
                    name: 'coldesc',
                    type: 'text',
                    width: 150,
                },
                {
                    title: '영문명',
                    name: 'coldesceng',
                    type: 'text',
                    width: 150,
                },
                {
                    title: '데이터 타입',
                    name: 'coltype',
                    type: 'autocomplete',
                    source: dataTypes,
                    width: 110,
                },
                {
                    title: '데이터길이',
                    name: 'colsize',
                    type: 'numeric',
                    width: 110,
                    align: 'center',
                }
            ];
            columnNames = [];
            for (let i = 0; i < columns.length; i++) {
                columnNames[i] = columns[i].name;
            }
            var grid = jexcel(document.getElementById(gridId), {
                data: [[]],
                columns: columns,
                rowResize: false,
                rowDrag: true,
                columnResize: false,
                columnDrag: false,
                columnSorting: false,
                autoIncrement: false,
                allowInsertColumn: false,
                allowInsertOnTab: true,
                tableOverflow: true,
                allowManualInsertRow: false,
                tableHeight: 2500,
                onbeforepaste: beforePaste,
                onchange: {},
                allowDeletingAllRows: true,
                updateTable: customUpdateTable,
                contextMenu: function (obj, x, y, e) {
                    var items = [];

                    if (y == null) {
                        // Insert a new column
                        if (obj.options.allowInsertColumn == true) {
                            items.push({
                                title: obj.options.text.insertANewColumnBefore,
                                onclick: function () {
                                    obj.insertColumn(1, parseInt(x), 1);
                                }
                            });
                        }

                        if (obj.options.allowInsertColumn == true) {
                            items.push({
                                title: obj.options.text.insertANewColumnAfter,
                                onclick: function () {
                                    obj.insertColumn(1, parseInt(x), 0);
                                }
                            });
                        }

                        // Delete a column
                        if (obj.options.allowDeleteColumn == true) {
                            items.push({
                                title: obj.options.text.deleteSelectedColumns,
                                onclick: function () {
                                    obj.deleteColumn(obj.getSelectedColumns().length ? undefined : parseInt(x));
                                }
                            });
                        }

                        // Rename column
                        if (obj.options.allowRenameColumn == true) {
                            items.push({
                                title: obj.options.text.renameThisColumn,
                                onclick: function () {
                                    obj.setHeader(x);
                                }
                            });
                        }

                        // Sorting
                        if (obj.options.columnSorting == true) {
                            // Line
                            items.push({type: 'line'});

                            items.push({
                                title: obj.options.text.orderAscending,
                                onclick: function () {
                                    obj.orderBy(x, 0);
                                }
                            });
                            items.push({
                                title: obj.options.text.orderDescending,
                                onclick: function () {
                                    obj.orderBy(x, 1);
                                }
                            });
                        }
                    } else {
                        // Insert new row
                        if (obj.options.allowInsertRow == true) {
                            items.push({
                                title: '행 삽입',
                                onclick: function () {
                                    const selectedCell = obj.selectedCell;
                                    if (selectedCell == null) {
                                        obj.insertRow(1, parseInt(y), 1);
                                    } else {
                                        const y1 = Number(selectedCell[1]);
                                        const y2 = Number(selectedCell[3]);
                                        const top = y1 < y2 ? y1 : y2;
                                        const gap = (y1 < y2 ? y2 - y1 : y1 - y2) + 1;
                                        obj.insertRow(gap, top, 1);
                                    }
                                }
                            });

                            items.push({
                                title: '행 추가',
                                onclick: function () {
                                    const selectedCell = obj.selectedCell;
                                    if (selectedCell == null) {
                                        obj.insertRow(1, parseInt(y), 1);
                                    } else {
                                        const y1 = Number(selectedCell[1]);
                                        const y2 = Number(selectedCell[3]);
                                        const bottom = y1 > y2 ? y1 : y2;
                                        const gap = (y1 < y2 ? y2 - y1 : y1 - y2) + 1;
                                        obj.insertRow(gap, bottom);
                                    }
                                }
                            });
                        }

                        if (obj.options.allowDeleteRow == true) {
                            items.push({
                                title: '행 삭제',
                                onclick: function () {
                                    obj.deleteRow(obj.getSelectedRows().length ? undefined : parseInt(y));
                                }
                            });
                        }
                    }

                    // Line
                    items.push({type: 'line'});

                    /* // Copy
         items.push({
            title: obj.options.text.copy,
            shortcut: 'Ctrl + C',
            onclick: function () {
               obj.copy();
            }
         });
         // Paste
         items.push({
            title: obj.options.text.paste,
            shortcut: 'Ctrl + V',
            onclick: function () {
               obj.paste();
            }
         });
         // Line
         items.push({ type:'line' }); */

                    items.push({
                        title: '행 이동',
                        submenu: [
                            {
                                title: '위로이동',
                                shortcut: 'Alt + ↑',
                                onclick: function () {
                                    moveSelectionRow(gridId, true);
                                }
                            },
                            {
                                title: '아래로이동',
                                shortcut: 'Alt + ↓',
                                onclick: function () {
                                    moveSelectionRow(gridId, false);
                                }
                            },
                        ]
                    });

                    return items;
                }
            });

            $('#' + gridId).on("keydown", function (e) {
                if (e.altKey) {
                    if (e.keyCode == 39) {
                        updateSelectedDepth(gridId, true);
                        return false;
                    }
                    if (e.keyCode == 37) {
                        updateSelectedDepth(gridId, false);
                        return false;
                    }
                    if (e.keyCode == 38) {
                        moveSelectionRow(gridId, true);
                        return false;
                    }
                    if (e.keyCode == 40) {
                        moveSelectionRow(gridId, false);
                        return false;
                    }
                }
                if (!e.shiftKey && e.keyCode == 9) {
                    onTabKey(gridId, e);
                }
            });

            toolbarHtml = '<button type="button" class="cssbtn smallBtn" id="btn_item_add" onClick="itemAdd(\'' + gridId + '\')" style="margin-right:5px; vertical-align:middle; font-weight:bold;"><i class="material-icons">add</i><%= localeMessage.getString("common.itemAdd") %></button>'
                + '<button type="button" class="cssbtn smallBtn" id="btn_item_delete" onClick="itemDel(\'' + gridId + '\')" style="margin-right:5px; vertical-align:middle; font-weight:bold;"><i class="material-icons">delete</i><%= localeMessage.getString("common.itemRemove") %></button>'
                + '<br/>';
            $('#' + gridId).children().first().before(toolbarHtml);

            initDialog();

            gridArray[gridId] = '';
            gridArray[gridId] = grid;

            return grid;
        }

        var customUpdateTable = function (instance, cell, col, row, val, label, cellName) {
            if (gridArray != undefined) {
                var gridId = $(instance).prop("id");
                var customUpdateTableGrid = gridArray[gridId];
                if (col == 0 && val != null && val != '') {
                    //cell.style.backgroundColor = '#f46e42';
                    cell.style.textAlign = 'left';
                    var rowData = customUpdateTableGrid.getRowData(Number(row));
                    if (rowData.length > 1) {
                        const itemLenIndex = columnNames.indexOf('LOUTITEMDEPTH');
                        console.log(itemLenIndex);
                        const depth = Number(rowData[itemLenIndex]);
                        cell.style.textAlign = 'left';
                        const padding = depth == 1 ? 5 : (depth * 10);
                        cell.style.paddingLeft = padding + 'px';
                    }
                }
            }
        }

        const beforePaste = function (instance, data) {
            console.log('beforePaste');

            var gridId = $(instance).prop("id");
            var beforePasteleGrid = gridArray[gridId];

            const selectedCell = beforePasteleGrid.selectedCell;
            const obj = beforePasteleGrid;


            var ax = Number(selectedCell[0]),
                ay = Number(selectedCell[1]),
                bx = Number(selectedCell[2]),
                by = Number(selectedCell[3]);

            // Paste filter
            var x = ax,
                y = ay,
                w = bx - x + 1,
                h = by - y + 1;

            // change paste range if select is from right to left
            if (bx < ax) {
                x = bx;
                w = ax - x + 1;
            }
            // change paste range if select is from down to up
            if (by < ay) {
                y = by;
                h = ay - y + 1;
            }

            // Controls
            var hash = obj.hash(data);
            var style = (hash == obj.hashString) ? obj.style : null;

            // Depending on the behavior
            if (obj.options.copyCompatibility == true && hash == obj.hashString) {
                var data = obj.data;
            }

            // Split new line
            var data = obj.parseCSV(data, "\t");

            //modify data to allow wor extending paste range in multiples of input range
            if (w > 1 & Number.isInteger(w / data[0].length)) {
                style = null;
                repeats = w / data[0].length;

                var arrayB = data.map(function (row, i) {
                    var arrayC = Array.apply(null, {length: repeats * row.length})
                        .map(function (e, i) {
                            return row[i % row.length]
                        });
                    return arrayC
                });
                data = arrayB;

            }
            if (h > 1 & Number.isInteger(h / data.length)) {
                style = null;
                var repeats = h / data.length;
                var arrayB = Array.apply(null, {length: repeats * data.length})
                    .map(function (e, i) {
                        return data[i % data.length]
                    });
                data = arrayB;
            }

            if (x != null && y != null && data) {
                // Records
                var i = 0;
                var j = 0;
                var records = [];
                var newStyle = {};
                var oldStyle = {};
                var styleIndex = 0;

                // Index
                var colIndex = parseInt(x);
                var rowIndex = parseInt(y);
                var row = null;

                // Go through the columns to get the data
                while (row = data[j]) {
                    i = 0;
                    var colIndex = parseInt(x);

                    while (row[i] != null) {
                        // Update and keep history
                        var record = obj.updateCell(colIndex, rowIndex, row[i]);
                        // Keep history
                        records.push(record);
                        // Style
                        if (style) {
                            var columnName = jexcel.getColumnNameFromId([colIndex, rowIndex]);
                            newStyle[columnName] = style[styleIndex];
                            oldStyle[columnName] = obj.getStyle(columnName);
                            obj.records[rowIndex][colIndex].setAttribute('style', style[styleIndex]);
                            styleIndex++
                        }
                        i++;
                        if (row[i] != null) {
                            if (colIndex >= obj.headers.length - 1) {
                                obj.insertColumn();
                            }
                            colIndex = obj.right.get(colIndex, rowIndex);
                        }
                    }

                    j++;
                    if (data[j]) {
                        if (rowIndex >= obj.rows.length - 1) {
                            obj.insertRow();
                        }
                        var rowIndex = obj.down.get(x, rowIndex);
                    }
                }

                // Select the new cells
                obj.updateSelectionFromCoords(x, y, colIndex, rowIndex);

                // Update history
                obj.setHistory({
                    action: 'setValue',
                    records: records,
                    selection: obj.selectedCell,
                    newStyle: newStyle,
                    oldStyle: oldStyle,
                });

                // Update table
                obj.updateTable();
            }
            return false;
        };

        function moveSelectionRow(gridId, up) {

            var moveSelectionRowGrid = gridArray[gridId];

            const selectedCell = moveSelectionRowGrid.selectedCell;

            const correction = up ? -1 : 1;
            const selectionCorrection = up ? 0 : 2;

            if (selectedCell != null) {
                const x1 = Number(selectedCell[0]);
                const y1 = Number(selectedCell[1]);
                const x2 = Number(selectedCell[2]);
                const y2 = Number(selectedCell[3]);
                if (up) {
                    if (y1 === 0)
                        return;
                    moveSelectionRowGrid.moveRow(y1 + correction, y2);
                } else {
                    const rowSize = moveSelectionRowGrid.getData().length;
                    if (y2 + 1 === rowSize)
                        return;
                    moveSelectionRowGrid.moveRow(y2 + correction, y1);
                }

                const CODE_A = 65;
                const x1Code = String.fromCharCode(CODE_A + x1);
                const x2Code = String.fromCharCode(CODE_A + x2);
                const startCellCode = x1Code + (y1 + selectionCorrection);
                const endCellCode = x2Code + (y2 + selectionCorrection);

                moveSelectionRowGrid.updateSelection(moveSelectionRowGrid.getCell(startCellCode), moveSelectionRowGrid.getCell(endCellCode));
                //
                // const cells = [];
                // for (let i = 0; i < gap; i++) {
                //    const cellNum = 'C'+(top+i+1);
                //    let value = Number(grid.getValue(cellNum));
                //    value = increse ? value + 1 : (value === 1 ? 1 : value - 1);
                //    values[i] = String(value);
                // }
            }
        }

        function updateSelectedDepth(gridId, increse) {

            var updateSelectedDepthGrid = gridArray[gridId];

            const selectedCell = updateSelectedDepthGrid.selectedCell;
            const depthColumn = 2;

            if (selectedCell != null) {
                const y1 = Number(selectedCell[1]);
                const y2 = Number(selectedCell[3]);
                const top = y1 < y2 ? y1 : y2;
                const gap = (y1 < y2 ? y2 - y1 : y1 - y2) + 1;

                const values = [];
                for (let i = 0; i < gap; i++) {
                    const cellNum = 'C' + (top + i + 1);
                    let value = Number(updateSelectedDepthGrid.getValue(cellNum));
                    value = increse ? value + 1 : (value === 1 ? 1 : value - 1);
                    values[i] = String(value);
                }
                updateValues(gridId, top, depthColumn, values);
            }
        }

        function updateValues(gridId, x, y, values) {

            var updateSelectedDepthGrid = gridArray[gridId];

            var records = [];
            for (let i = 0; i < values.length; i++) {
                const rowIndex = x + i;
                // Update and keep history
                var record = updateSelectedDepthGrid.updateCell(y, rowIndex, values[i]);
                // Keep history
                records.push(record);
            }

            // Update history
            updateSelectedDepthGrid.setHistory({
                action: 'setValue',
                records: records,
                selection: updateSelectedDepthGrid.selectedCell,
            });

            // Update table
            updateSelectedDepthGrid.updateTable();
        }

        function itemDel(gridId) {

            var itemDelGrid = gridArray[gridId];

            const selectionRows = itemDelGrid.getSelectedRows();
            if (selectionRows.length != 0) {
                const idx = selectionRows[0].rowIndex - 1;
                const len = selectionRows.length;
                itemDelGrid.deleteRow(idx, len);
            }
        }

        function onTabKey(gridId, event) {

            var onTabKeyGrid = gridArray[gridId];

            const selectedCell = onTabKeyGrid.selectedCell;
            const x = Number(selectedCell[0]) + 1;
            const y = Number(selectedCell[1]) + 1;
            const rowSize = onTabKeyGrid.getData().length;
            const colSize = columnNames.length;

            if (x === colSize) {
                if (y === rowSize) {
                    onTabKeyGrid.insertRow();
                }
                const cellNum = 'A' + (y + 1);
                onTabKeyGrid.updateSelection(onTabKeyGrid.getCell(cellNum));
                event.preventDefault();
                event.stopPropagation();
            }
            console.log(x + ',' + y + ',' + rowSize + ',' + colSize);
        }

        function closeAddRowDialog() {
            $('#add_row_dialog').dialog("close");
        }

        function addNewRow() {

            var gridId = $("#dialogGridId").val();
            var addNewRowGrid = gridArray[gridId];
            var cnt = $("input[name=add_row_count]").val();
            if (cnt == "" || cnt == undefined) return;
            const ncnt = Number(cnt);

            if (addNewRowGrid.getJson().length == 0) {
                const ncnt = Number(cnt) - 1;
                addNewRowGrid.setData([{}]);
                if (ncnt != 0) {
                    addNewRowGrid.insertRow(ncnt);
                }
            } else {
                const ncnt = Number(cnt);
                addNewRowGrid.insertRow(ncnt);
            }

            $('#add_row_dialog').dialog("close");
            closeAddRowDialog();
        }

        function initDialog() {
            $('#add_row_dialog').dialog({
                resizable: false,
                autoOpen: false,
                height: "auto",
                width: 400,
                modal: true,
                buttons: [{
                    text: "Add"
                    , click: function () {
                        addNewRow();
                    }
                },
                    {
                        text: "Cancel"
                        , click: function () {
                            closeAddRowDialog();
                        }
                    }
                ]
            });

            $("input[name=add_row_count]").keydown(function (key) {
                if (key.keyCode == 13) {
                    addNewRow();
                }
            });
        }

        function itemAdd(gridId) {

            var itemAddGrid = gridArray[gridId];

            itemAddGrid.resetSelection();
            $("input[name=add_row_count]").val("");
            $("#dialogGridId").val(gridId);
            $('#add_row_dialog').dialog("open");

        }

        /* function setPollingCycle(){
    if($("#batchtype").val() == "File"){
        if($("#eventCallVal").val() == "0"){  //스케줄(디퍼드)
//           $("#daycycletime").prop("readonly", true);
//          $("#daycycletime").val("00:01");
            return;
        }
    }
    $("#daycycletime").prop("readonly", false);
    if(dat.POLLING_CYCLE == undefined || dat.POLLING_CYCLE == ""){
        $("#daycycletime").val("");
    }
} */

        function isValid() {

            // 필수 영역 체크
            if ($('#intfname').val().trim() == "") {
                alert("<%= localeMessage.getString("interface.message23") %>");
                return false;
            }
            if ($('#intfdesc').val().trim() == "") {
                alert("<%= localeMessage.getString("interface.message24") %>");
                return false;
            }
            if ($("#workgrpcd").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message5") %>");
                return;
            }
            if ($("#authorId").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message6") %>");
                return;
            }
            if ($("#batchtype").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message7") %>");
                return;
            }
            if ($("#eventCallVal").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message8") %>");
                return false;
            }
            if ($("#srcBzSystemCd").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message9") %>");
                return false;
            }
            if ($("#srcAppCd").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message10") %>");
                return false;
            }
            if ($("#srcAuthor").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message11") %>");
                return false;
            }
            if ($("#tgtBzSystemCd").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message12") %>");
                return false;
            }
            if ($("#tgtAppCd").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message13") %>");
                return false;
            }
            if ($("#tgtAuthor").val() == "") {
                alert("<%= localeMessage.getString("interfaceBatch.message14") %>");
                return false;
            }

            // 기동유형별 필수값 체크
            if ($("#eventCallVal").val() == "S") {
                //스케줄(디퍼드)
                if ($("#sndrcvstarthms").val() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message27") %>");
                    return false;
                }
                if ($("#sndrcvendhms").val() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message28") %>");
                    return false;
                }
                if ($("#daycycletime").val() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message29") %>");
                    return false;
                }
                if ($("#daycycletime").val() == "00:00") {
                    alert("<%= localeMessage.getString("interfaceBatch.message29") %>");
                    return false;
                }
                if (!$("#daycycletime").val().match(ex1)) {
                    alert("<%= localeMessage.getString("interfaceBatch.message31") %>");
                    return false;
                }

                if (!$("#sndrcvstarthms").val().match(ex1)) {
                    alert("<%= localeMessage.getString("interfaceBatch.message27") %>");
                    return false;
                }
                if (!$("#sndrcvendhms").val().match(ex1)) {
                    alert("<%= localeMessage.getString("interfaceBatch.message28") %>");
                    return false;
                }
                if ($("#sndrcvstarthms").val() == $("#sndrcvendhms").val()) {
                    alert("<%= localeMessage.getString("interfaceBatch.message34") %>");
                    return false;
                }
            }

            // 처리 유형별 필수값 체크
            if ($("#batchtype").val() == "DD" || $("#batchtype").val() == "DN") {
                // DB2DB
                if ($("#srcD2dDbExtractQuery").val() == "" || $("#srcD2dDbExtractQuery").length == 0) {
                    alert("<%= localeMessage.getString("interfaceBatch.message18") %>");
                    return false;
                }
                if ($("#tgtD2dDbLoadQuery").val() == "" || $("#tgtD2dDbLoadQuery").length == 0) {
                    alert("<%= localeMessage.getString("interfaceBatch.message21") %>");
                    return false;
                }
                var trnsRsltRflctYn = $("[name='trnsD2dRsltRflctYn']:checked").val();  //전송결과반영여부
                if (trnsRsltRflctYn == undefined || trnsRsltRflctYn == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message22") %>");
                    return;
                } else {
                    if (trnsRsltRflctYn == "Y") {
                        if ($("#srcD2dDbRsltRflctQuery").val() == "" || $("#srcD2dDbRsltRflctQuery").length == 0) {
                            alert("<%= localeMessage.getString("interfaceBatch.message23") %>");
                            return false;
                        }
                    }
                }
            } else if ($("#batchtype").val() == "FF") {
                // File2File
                if ($("#srcF2fFilePath").val().trim() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message24") %>");
                    return false;
                }
                if ($("#tgtF2fFilePath").val().trim() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message25") %>");
                    return false;
                }
                if ($("#srcF2fFileNm").val().trim() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message26") %>");
                    return false;
                }
            } else if ($("#batchtype").val() == "FD") {
                // File2DB
                if ($("#srcF2dFilePath").val().trim() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message24") %>");
                    return false;
                }
                if ($("#srcF2dFileNm").val().trim() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message26") %>");
                    return false;
                }
                if ($("#srcF2dFileEnc").val().trim() == "") {
                    alert("File Encoding을 입력해주세요.");
                    return false;
                }
                if ($("#tgtF2dDbLoadQuery").val() == "" || $("#tgtF2dDbLoadQuery").length == 0) {
                    alert("<%= localeMessage.getString("interfaceBatch.message23") %>");
                    return false;
                }

                // grid val validation
                // row 값 중 값이 없는 필드가 있을 경우 break
                let tmpList = gridArray['file2dbGrid'].getJson();
                let chkColumn = "";
                let chkRow = 0;
                $.each(tmpList, function (i, v) {
                    if (v.coldesc == '') {
                        chkColumn = "한글명";
                        chkRow = i + 1;
                    }

                    if (v.coldesceng == '') {
                        chkColumn = "영문명";
                        chkRow = i + 1;
                    }

                    if (v.coltype == '') {
                        chkColumn = "데이터타입";
                        chkRow = i + 1;
                    }

                    if (v.colsize == '') {
                        chkColumn = "데이터길이";
                        chkRow = i + 1;
                    }
                });

                if (chkRow != 0) {
                    alert("그리드 내 " + chkRow + " row의 " + chkColumn + " 데이터가 입력되지 않았습니다.");
                    return false;
                }

            } else if ($("#batchtype").val() == "DF") {
                // DB2File
                if ($("#srcD2fDbExtractQuery").val() == "" || $("#srcD2fDbExtractQuery").length == 0) {
                    alert("<%= localeMessage.getString("interfaceBatch.message18") %>");
                    return false;
                }
                var trnsRsltRflctYn = $("[name='trnsD2fRsltRflctYn']:checked").val();  //전송결과반영여부
                if (trnsRsltRflctYn == undefined || trnsRsltRflctYn == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message22") %>");
                    return;
                } else {
                    if (trnsRsltRflctYn == "Y") {
                        if ($("#srcD2fDbRsltRflctQuery").val() == "" || $("#srcD2fDbRsltRflctQuery").length == 0) {
                            alert("<%= localeMessage.getString("interfaceBatch.message23") %>");
                            return false;
                        }
                    }
                }
                if ($("#tgtD2fFilePath").val().trim() == "") {
                    alert("<%= localeMessage.getString("interfaceBatch.message24") %>");
                    return false;
                }
                if ($("#tgtD2fFileEnc").val().trim() == "") {
                    alert("File Encoding을 입력해주세요.");
                    return false;
                }

                // grid val validation
                // row 값 중 값이 없는 필드가 있을 경우 break
                let tmpList = gridArray['db2fileGrid'].getJson();
                let chkColumn = "";
                let chkRow = 0;
                $.each(tmpList, function (i, v) {
                    if (v.coldesc == '') {
                        chkColumn = "한글명";
                        chkRow = i + 1;
                    }

                    if (v.coldesceng == '') {
                        chkColumn = "영문명";
                        chkRow = i + 1;
                    }

                    if (v.coltype == '') {
                        chkColumn = "데이터타입";
                        chkRow = i + 1;
                    }

                    if (v.colsize == '') {
                        chkColumn = "데이터길이";
                        chkRow = i + 1;
                    }
                });

                if (chkRow != 0) {
                    alert("그리드 내 " + chkRow + " row의 " + chkColumn + " 데이터가 입력되지 않았습니다.");
                    return false;
                }
            }

            return true;
        }

        function init(url, key, callback) {

            if (typeof callback === 'function') {
                callback(url, key);
            }
        }

        function detail(url, key) {
            //if (!isDetail)return;
            if (!isDetail) {
                $("input[name='trnsRsltRflctYn'][value='Y']").prop("checked", true);  //전송결과반영여부
                return;
            }
            $.ajax({
                type: "POST",
                url: url,
                dataType: "json",
                data: {cmd: 'DETAIL', intfId: key, delFlag: delFlag},
                success: function (json) {
                    var data = json;

                    dat = data;
                    editDisp(dat, false);  //화면편집

                },
                error: function (e) {
                    alert(e.responseText);
                },
                beforeSend: function () {
                    loadingModal.style.display = "flex";
                },
                complete: function () {
                    loadingModal.style.display = "none";
                }
            });
        }


        //Excel Upload 실행함수.
        function fileupload(e, successcallback, errorcallback) {
            var formObj = $(this);
            var formURL = formObj.attr("action");

            if (window.FormData !== undefined)  // for HTML5 browsers
            {
                var formData = new FormData(this);
                dat = {};
                $.ajax({
                    url: formURL,
                    type: 'POST',
                    data: formData,
                    mimeType: "multipart/form-data",
                    contentType: false,
                    cache: false,
                    processData: false,
                    success: function (json, textStatus, jqXHR) {
                        dat = JSON.parse(json);
                        if ((dat.message != null && dat.message != "null") || dat.rows.length == 0) {
                            alert(dat.message);
                            return;
                        }

                        dat = dat.rows[0];
                        editDisp(dat, true);     //화면 편집

                        alert("<%= localeMessage.getString("interface.message46") %>");

                        if (typeof callback === 'function') {
                            successcallback(data, textStatus, jqXHR);
                        }
                    },
                    error: function (jqXHR, textStatus, errorThrown) {
                        if (typeof callback === 'function') {
                            errorcallback(jqXHR, textStatus, errorThrown);
                        }
                    }
                });
                e.preventDefault();
                if (e.unbind)
                    e.unbind();
            } else  //for olden browsers
            {
                formObj.append($("<input type='hidden' name='serviceType' value='" + sessionStorage["serviceType"] + "' />"));
                //generate a random id
                var iframeId = 'unique' + (new Date().getTime());

                //create an empty iframe
                var iframe = $('<iframe src="javascript:false;" name="' + iframeId + '" />');

                //hide it
                iframe.hide();

                //set form target to iframe
                formObj.attr('target', iframeId);
                formObj.attr('action', '<c:url value="/iim/interface/interfaceMan2.file" />');

                //Add iframe to body
                iframe.appendTo('body');
                iframe.load(function (e) {
                    var doc = getDoc(iframe[0]);
                    var docRoot = doc.body ? doc.body : doc.documentElement;
                    var data = docRoot.innerHTML;
                    var k = JSON.parse(data);

                    $("input[name=file]").val("");
                    if (k.rows.length == 0) {
                        alert(k.message);
                        return;
                    }

                    dat = data.rows[0];
                    editDisp(dat, true);     //화면 편집

                    alert("<%= localeMessage.getString("interface.message46") %>");

                    //data is returned from server.
                    if (typeof callback === 'function') {
                        //successcallback(data);
                    }
                });
            }
        }

        function editDisp(dat, isNew) {
            if (dat.STATUS != "T") {
                isTemp = false;
            } else {
                isTemp = true;
            }

            let detail = dat.detail;
            let dbList = dat.dbList;
            let fileList = dat.fileList;
            let scheduleInfo = dat.scheduleInfo;
            let fileInfoList = dat.fileInfoList;

            // 기존 데이터 load 시 disable 되는 영역 체크 필요
            $("#infDstCd").val(detail.intfid);                   //인터페이스구분(IN:대내 OUT:대외)

            $("#tdUpdateBy").text(detail.reguserid);//작성자
            $("#tdUpdateYmd").text(detail.moddate);               //최종작성일시
            $("#updateBy").val(detail.reguserid);                 //작성자
            $("#updateYmd").val(detail.reguserid);                //최종작성일시
            //$("#deployCnt").val(dat.DEPLOY_CNT);                //배포횟수

            $("#intfId").val(detail.intfid);                      //인터페이스 ID(물리)
            //$("#logicalInfId").val(dat.LOGICAL_INF_ID);         //인터페이스 ID(논리)
            //$("#asisInfId").val(dat.ASIS_INF_ID);               //ASIS 인터페이스 ID

            $("#intfname").val(detail.intfname);                  //인터페이스명
            $("#intfdesc").val(detail.intfdesc);                  //인터페이스 설명

            $("#workgrpcd").val(detail.workgrpcd);                //APP코드
            $("#workgrpcd").change();
            //$("#appNm").text(dat.APP_NM);                       //APP명
            $("#batchtype").val(detail.batchtype);                //처리유형
            $("#eventCallVal").val(detail.eventcallval);          //기동유형
            $("#delyn").val(detail.delyn);                     //사용여부

            if (detail.eventcallval == "0") {
                //$("#trnsmsnCycle").val(dat.TRNSMSN_CYCLE);            //전송주기
                $("#daycycletime").val(scheduleInfo.daycycletime);            //폴링주기
                $("#sndrcvstarthms").val(scheduleInfo.sndrcvstarthms);       //폴링시작시간
                $("#sndrcvendhms").val(scheduleInfo.sndrcvendhms);         //폴링종료시간
            } else {
                $("#daycycletime").val("");            //폴링주기
                $("#sndrcvstarthms").val("");       //폴링시작시간
                $("#sndrcvendhms").val("");         //폴링종료시간
            }

            $("#authorId").val(detail.moduserid);                       //담당자ID
            //$("#authorNm").text($.trim(dat.AUTHOR_NM));           //담당자명

            let arrBzSystemCd = detail.intfid.split("_");

            $("#srcBzSystemCd").val(arrBzSystemCd[0]);
            $("#tgtBzSystemCd").val(arrBzSystemCd[1]);

            $("#batchtype").trigger('change');
            $("#eventCallVal").trigger('change');

            // 여기부터는 각 케이스별 SET
            if (detail.batchtype == "DD") {
                let srcDb = dbList[0];
                let tgtDb = dbList[1];
                let extDb = "";

                $("#srcAdapter").val(srcDb.adptrcd);
                $("#tgtAdapter").val(tgtDb.adptrcd);

                // source info
                $("#srcD2dDbExtractQuery").val(srcDb.dbsql);

                // target info
                $("#tgtD2dDbLoadQuery").val(tgtDb.dbsql);

                if (dbList.length == 3) {
                    extDb = dbList[2];
                    $("#trnsRsltRflctN").removeAttr("checked");
                    $("#trnsRsltRflctY").attr("checked", true);
                    $("#srcD2dDbRsltRflctQuery").val(extDb.dbsql);
                } else {
                    $("#trnsRsltRflctY").removeAttr("checked")
                    $("#trnsRsltRflctN").attr("checked", true);
                }

                gridArray['db2dbGrid_source'].setData(fileInfoList.filter(row => row.intfidseq === 1));
                gridArray['db2dbGrid_target'].setData(fileInfoList.filter(row => row.intfidseq === 2));

            } else if (detail.batchtype == "DN") {
                let srcDb = dbList[0];
                let tgtDb = dbList[1];
                let extDb = "";

                $("#srcBzSystemCd").val(srcDb.adptrcd.substring(0, 3));
                $("#tgtBzSystemCd").val(tgtDb.adptrcd.substring(0, 3));

                $("#batchtype").trigger('change');
                $("#eventCallVal").trigger('change');

                $("#srcAdapter").val(srcDb.adptrcd);
                $("#tgtAdapter").val(tgtDb.adptrcd);

                // source info
                $("#srcD2dDbExtractQuery").val(srcDb.dbsql);

                // target info
                $("#tgtD2dDbLoadQuery").val(tgtDb.dbsql);

                if (dbList.length == 3) {
                    extDb = dbList[2];
                    $("#trnsRsltRflctN").removeAttr("checked");
                    $("#trnsRsltRflctY").attr("checked", true);
                    $("#srcD2dDbRsltRflctQuery").val(extDb.dbsql);
                } else {
                    $("#trnsRsltRflctY").removeAttr("checked")
                    $("#trnsRsltRflctN").attr("checked", true);
                }
            } else if (detail.batchtype == "FF") {
                let srcFile = fileList[0];
                let tgtFile = fileList[1];

                $("#srcAdapter").val(srcFile.adptrcd);
                $("#tgtAdapter").val(tgtFile.adptrcd);

                // source info
                $("#srcF2fFilePath").val(srcFile.ftparchivedir);
                $("#srcF2fChkFilePath").val(srcFile.ftpcheckdir);
                $("#srcF2fBackupFilePath").val(srcFile.ftpbackupdir);
                $("#srcF2fFileNm").val(srcFile.ftpstorefilepattern);
                $("#ff_checkYn").val(srcFile.checkyn);

                // target info
                $("#tgtF2fFilePath").val(tgtFile.ftparchivedir);
                $("#tgtF2fChkFilePath").val(tgtFile.ftpcheckdir);
                $("#tgtF2fBackupFilePath").val(tgtFile.ftpbackupdir);
                $("#tgtF2fFileNm").val(tgtFile.ftpstorefilepattern);
                $("#ff_nextOption").val(tgtFile.nextoption);

            } else if (detail.batchtype == "FD") {
                let srcFile = fileList[0];
                let tgtDb = dbList[0];

                $("#srcAdapter").val(srcFile.adptrcd);
                $("#tgtAdapter").val(tgtDb.adptrcd);

                // source info
                $("#srcF2dFilePath").val(srcFile.ftparchivedir);
                $("#srcF2dChkFilePath").val(srcFile.ftpcheckdir);
                $("#srcF2dBackupFilePath").val(srcFile.ftpbackupdir);
                $("#srcF2dFileNm").val(srcFile.ftpstorefilepattern);
                $("#srcF2dFileEnc").val(srcFile.fileenc);
                $("#fd_checkYn").val(srcFile.checkyn);

                // grid data set ! 확인 필요
                gridArray['file2dbGrid'].setData(fileInfoList);

                // target info
                $("#tgtF2dDbLoadQuery").val(tgtDb.dbsql);

            } else if (detail.batchtype == "DF") {
                let srcDb = dbList[0];
                let extDb = "";
                let tgtFile = fileList[0];

                $("#srcBzSystemCd").val(srcDb.adptrcd.substring(0, 3));
                $("#tgtBzSystemCd").val(tgtFile.adptrcd.substring(0, 3));

                $("#batchtype").trigger('change');
                $("#eventCallVal").trigger('change');

                resetPopAdaptersList("src");
                resetPopAdaptersList("tgt");

                // source info
                $("#srcD2fDbExtractQuery").val(srcDb.dbsql);

                if (dbList.length == 2) {
                    extDb = dbList[1];
                    $("#trnsD2fRsltRflctN").removeProp("checked");
                    $("#trnsD2fRsltRflctY").prop("checked", true);
                    $("#srcD2fDbRsltRflctQuery").val(extDb.dbsql);
                } else {
                    $("#trnsD2fRsltRflctY").removeProp("checked");
                    $("#trnsD2fRsltRflctN").prop("checked", true);
                }

                $("#tgtD2fFilePath").val(tgtFile.ftparchivedir);
                $("#tgtD2fChkFilePath").val(tgtFile.ftpcheckdir);
                $("#tgtD2fBackupFilePath").val(tgtFile.ftpbackupdir);
                $("#tgtD2fFileNm").val(tgtFile.ftpstorefilepattern);
                $("#tgtD2fFileEnc").val(tgtFile.fileenc);
                $("#df_nextOption").val(tgtFile.nextoption);

                gridArray['db2fileGrid'].setData(fileInfoList);
            }

            $("#ver").val(dat.VER);
            $("#eventCallVal").change();
            $("#status").val(dat.STATUS);

            //소스정보.APP코드 선택 이벤트
            $("#srcAppCd").change();
            //타겟정보.APP코드 선택 이벤트
            $("#tgtAppCd").change();

            // disabled 처리
            $("#intfId").prop("disabled", true);
            $("#workgrpcd").prop("disabled", true);
            $("#batchtype").prop("disabled", true);
            $("#srcBzSystemCd").prop("disabled", true);
            $("#tgtBzSystemCd").prop("disabled", true);

            //isDetail = true;
            isDetail = !isNew;
            setButton(isNew);
        }

        function setButton(isNew) {
            $("img[id^='btn']").hide();
            $("img[id^='btn_srcAuthor']").show();
            $("img[id^='btn_user_list']").show();
            $("img[id^='btn_tgtAuthor']").show();
            if (isTemp) {
                $("#btn_temp").show();
                $("#btn_modify").show();
                $("#btn_delete").show();
                $("#btn_excel_export").hide();
                $("#btn_previous").show();
//        $("img[id^='btn_sync_log']").hide();
//        $("img[id^='btn_sync']").hide();
            } else if (isNew) {
                $("#btn_temp").show();
                $("#btn_modify").show();
                $("#btn_previous").show();
            } else {
                $("#btn_modify").show();
                $("#btn_delete").show();
                $("#btn_sync").show();
                $("#btn_sync_log").show();
                $("#btn_excel_export").show();
                $("#btn_previous").show();

//        $("img[id^='btn_temp']").hide();
            }
            <%--if ("<%= rollId %>" != "admin") {--%>
            <%--    if ("<%= userId %>" != $("#authorId").val() && "<%= userId %>" != $("#updateBy").val()) {--%>
            <%--        $("#btn_modify").hide();--%>
            <%--        $("#btn_delete").hide();--%>
            <%--        $("#btn_sync").hide();--%>
            <%--    }--%>
            <%--}--%>
            if (dat.DEL_FLAG == "Y") {
                $("img[delFlg]").hide();
                $("#btn_restore").show();
            } else {
                $("#btn_restore").hide();
            }

        }

        function getAuthorNm(key, userId, obj) {
            if (userId == "") {
                return;
            }
            var url2 = '<c:url value="/common/acl/user/userMan.json"/>';
            var postData = $('#ajaxForm').serializeArray();
            postData.push({name: "cmd", value: "DETAIL"}
                , {name: "userId", value: userId}
            );
            $.ajax({
                type: "POST",
                url: url2,
                data: postData,
                success: function (json) {
                    var dat = json;
                    if (dat.USERID == undefined || dat.USERID == null) {
                        alert("<%= localeMessage.getString("interface.message55") %>");
                        dat.USERNAME = "";
                    }
                    $(obj).text(dat.USERNAME);
//            if(typeof callback === 'function') {
//                callback(dat.USERNAME);
//            }
                },
                error: function (e) {
                    alert(e.responseText);
                }
            });
        }

        function userList(col1, col2) {
            var args = new Object();
            var url2 = '<c:url value="/common/acl/user/userMan.view"/>';
            url2 = url2 + "?cmd=LIST_POPUP";
            var result = showModal(url2, args, 600, 674, function (arg) {
                var args = null;
                if (arg == null || arg == undefined) {//chrome
//            args = this.dialogArguments;
                    args = this.returnValue;
                } else {//ie
                    args = arg;
                }
//        if( !args || !args.returnValue ){
                if (args != "" && args != undefined) {
                    col1.val(args.userId);
                    col2.text(args.userNm);
                }

                //return;
            });
            return result;
        }

        // adapter list 관리
        // 선택한 시스템 코드에 따라 adapter select box를 변경 처리
        function selectAdapters() {

            $.ajax({
                type: "POST",
                url: '<c:url value="/bat/admin/interface/interfaceMan2.json" />',
                dataType: "json",
                async: false,
                data: {
                    cmd: 'LIST_NEW_ADAPTERS'
                },
                success: function (response) {
                    sourceAdapters = response.sourceAdapters;
                    targetAdapters = response.targetAdapters;
                },
                error: function (jqXHR, textStatus, errorThrown) {
                    alert("ERROR: " + jqXHR.responseText);
                },
                beforeSend: function () {
                    loadingModal.style.display = "flex";
                },
                complete: function () {
                    loadingModal.style.display = "none";
                }
            });
        }

        function resetPopAdaptersList(type) {

            let srcAdapters = sourceAdapters;
            let tgtAdapters = targetAdapters;
            let rstAdapters = targetAdapters;

            let procTypeVal = $("#batchtype").val();

            if (procTypeVal == null) {
                procTypeVal = "FF";
            }

            let srcUsagnm = procTypeVal.substring(0, 1) == 'F' ? 'AP' : procTypeVal.substring(0, 1) == 'D' ? 'DB' : '';
            let tgtUsagnm = procTypeVal.substring(1, 2) == 'F' ? 'AP' : (procTypeVal.substring(1, 2) == 'D' || procTypeVal.substring(1, 2) == 'N') ? 'DB' : '';

            if (type == "src") {
                $("#srcAdapter").html("");
                $("#rstAdapter").html("");
                $("#rstD2fAdapter").html("");

                srcAdapters = srcAdapters.filter(item => item.USAGNM == srcUsagnm && item.ADPTRCD.substr(7, 2) == 'IN' && item.SYSDVSNCD == $("#srcBzSystemCd").val());

                if (srcAdapters.length != 0) {
                    srcAdapters.forEach(item => $("#srcAdapter").append($(document.createElement('option')).attr({value: item.ADPTRCD}).text(item.OPTION_TEXT)));
                } else {
                    $("#srcAdapter").append('<option>등록된 어댑터가 없습니다. 관리자에게 문의 바랍니다.</option>');
                }

                rstAdapters = rstAdapters.filter(item => item.USAGNM == "DB" && item.ADPTRCD.substr(7, 2) == 'OT' && item.SYSDVSNCD == $("#srcBzSystemCd").val());

                if (rstAdapters.length != 0) {
                    rstAdapters.forEach(item => $("#rstAdapter").append($(document.createElement('option')).attr({value: item.ADPTRCD}).text(item.OPTION_TEXT)));
                    rstAdapters.forEach(item => $("#rstD2fAdapter").append($(document.createElement('option')).attr({value: item.ADPTRCD}).text(item.OPTION_TEXT)));
                } else {
                    $("#rstAdapter").append('<option>등록된 어댑터가 없습니다. 관리자에게 문의 바랍니다.</option>');
                    $("#rstD2fAdapter").append('<option>등록된 어댑터가 없습니다. 관리자에게 문의 바랍니다.</option>');
                }
            } else if (type == "tgt") {
                $("#tgtAdapter").html("");

                tgtAdapters = tgtAdapters.filter(item => item.USAGNM == tgtUsagnm && item.ADPTRCD.substr(7, 2) == 'OT' && item.SYSDVSNCD == $("#tgtBzSystemCd").val());

                if (tgtAdapters.length != 0) {
                    tgtAdapters.forEach(item => $("#tgtAdapter").append($(document.createElement('option')).attr({value: item.ADPTRCD}).text(item.OPTION_TEXT)));
                } else {
                    $("#tgtAdapter").append('<option>등록된 어댑터가 없습니다. 관리자에게 문의 바랍니다.</option>');
                }
            }

        }

        function isNumeric(val) {
            var regExp = /^[0-9]+$/g;
            return regExp.test(val);
        }
    </script>
</head>
<body>
<div class="right_box">
    <!-- path -->
    <div class="content_top">
        <ul class="path">
            <li><a href="#">${rmsMenuPath}</a></li>
        </ul>
    </div><!-- end content_top -->
    <div class="content_middle" id="content_middle">
        <!-- 엑셀Upload -->
        <form id="multiform" method="POST" enctype="multipart/form-data"
              action="<c:url value="/iim/interface/interfaceMan.file" />">
            <input type="file" name="file" id="file" accept=".xlsx" style="display:none"/>
            <input type="text" name="cmd" style="display:none" value="UPLOAD"/>
            <input type="text" name="section" style="display:none" value="EAIB"/>
        </form>
        <div class="search_wrap">
            <button type="button" class="cssbtn" id="btn_deployFileDownload" level="W" status="DETAIL" style="display: none;"><i
                    class="material-icons">download</i> <%=localeMessage.getString("button.exportJson")%>
            </button>
            <%--<% if ("admin".equals(rollId)) {%>
            <button type="button" class="cssbtn" id="btn_restore" level="W" status="DETAIL"><i class="material-icons">rotate_left</i><%= localeMessage.getString("button.restore") %>
            </button><!-- 복원 -->
            <% } %>--%>
            <button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW" delFlg="true" style="display: none;"><i
                    class="material-icons">save</i><%= localeMessage.getString("button.modify") %>
            </button><!-- 수정 -->
            <button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL" style="display: none;"><i class="material-icons">delete</i><%= localeMessage.getString("button.delete") %>
            </button><!-- 삭제 -->
            <button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW" style="display: none;">
                <i class="material-icons">arrow_back</i><%= localeMessage.getString("button.previous") %>
            </button><!-- 이전화면 -->
        </div>

        <!-- title -->
        <div class="title"><%= localeMessage.getString("interface.titleBatchInterface") %>
        </div>

        <!-- detail -->
        <form id="ajaxForm" onsubmit="return false;">
            <input type="hidden" name="ver" id="ver"/>
            <input type="hidden" name="infDstCd" id="infDstCd" value="IN"/>
            <input type="hidden" name="status" id="status"/>
            <input type="hidden" name="updateBy" id="updateBy" value=""/>
            <input type="hidden" name="updateYmd" id="updateYmd" value=""/>
            <!-- <input type="hidden" name="deployCnt" id="deployCnt" value="" />  인터페이스배포여부  -->
            <table>
                <tr>
                    <th style="width:100px ; min-width: 100px;"><%= localeMessage.getString("layout.editorId") %> :</th>
                    <td id="tdUpdateBy" style="align:left ;"></td>
                    <th style="width:100px ; min-width: 100px;"><%= localeMessage.getString("common.lastUpdateDate") %>
                        :
                    </th>
                    <td id="tdUpdateYmd"></td>
                </tr>
            </table>
            <table class="search_condition" cellspacing=0;>
                <tbody>
                <tr>
                    <th style="width:100px; border-right:1px solid #a3a9b1;"
                        rowspan="6"><%= localeMessage.getString("common.interface") %>
                        <br><%= localeMessage.getString("common.defaultInformation") %>
                    </th>
                    <th style="width:10%; min-width: 120px;"><%= localeMessage.getString("interface.titleInterfaceId") %>
                    </th>
                    <td colspan="3">
                        <%-- <input type="text" name="infId" id="infId" style="width:100%" readonly="readonly" placeholder="<%= localeMessage.getString("interfaceBatch.infIdPlaceHolder") %>"/> --%>
                        <input type="text" name="intfId" id="intfId" style="width:100%" readonly="readonly"
                               placeholder="소스시스템 + 타겟시스템 + 일련번호5자리"/>
                    </td>
                </tr>
                <tr>
                    <th><%= localeMessage.getString("interface.interfaceName") %>
                    </th>
                    <td colspan="3">
                        <input type="text" name="intfname" id="intfname" style="width:100%"/>
                    </td>
                </tr>
                <tr>
                    <th><%= localeMessage.getString("interface.interfaceDesc") %>
                    </th>
                    <td colspan="3">
                        <input type="text" name="intfdesc" id="intfdesc" style="width:100%"/>
                    </td>
                </tr>
                <tr>
                    <th style="width:10%; min-width:100px;"><%= localeMessage.getString("common.appCode") %>
                    </th>
                    <td id="tdAppCd">
                        <div class="select-style">
                            <select name="workgrpcd" id="workgrpcd">
                            </select>
                        </div>
                    </td>
                    <th style="width:10%; min-width:100px;"><%= localeMessage.getString("interface.appName") %>
                    </th>
                    <td id="appNm">
                        <!-- <input type="text" name="appNm" id="appNm" style="width:100%" /> -->
                    </td>
                </tr>
                <tr>
                    <th><%= localeMessage.getString("interface.processingType") %>
                    </th>
                    <td>
                        <div class="select-style">
                            <select name="batchtype" id="batchtype">
                                <option selected value="FF">FILE2FILE</option>
                                <option value="DD">DB2DB</option>
                                <option value="FD">FILE2DB</option>
                                <option value="DF">DB2FILE</option>
                                <option value="DN">DB2DB-대용량</option>
                            </select>
                        </div>
                    </td>
                    <th style="width:15%;">사용여부</th>
                    <td colspan="3">
                        <div class="select-style">
                            <select id="delyn" name="delyn">
                                <option value="1">사용</option>
                                <option value="0">사용안함</option>
                            </select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
                <tr>
                    <th><%= localeMessage.getString("common.ownerId") %>
                    </th>
                    <td colspan="3">
                                <span style="width:83%; display: inline-block;">
                                    <input type="text" name="authorId" id="authorId" style="width:60%" value="<%=userId %>">
                                </span>
                    </td>
                </tr>
                <tr>
                    <th style="width:10%; border-right:1px solid #a3a9b1;" rowspan="2">기동유형<br>(이벤트/스케쥴)</th>
                    <th><%= localeMessage.getString("interface.runningType") %>
                    </th>
                    <td>
                        <div class="select-style">
                            <select name="eventCallVal" id="eventCallVal">
                                <option value="1"><%= localeMessage.getString("interface.batchRunTypeEvent") %>
                                </option>
                                <option value="0"><%= localeMessage.getString("interface.batchRunTypeSchedule") %>
                                </option>
                            </select>
                        </div>
                    </td>
                    <th><%= localeMessage.getString("interface.batchPollingCycle") %>
                    </th>
                    <td>
                        <input type="text" name="daycycletime" id="daycycletime" maxlength="5"
                               title="시분[00:00]형식으로 입력해주세요"
                               placeholder="<%= localeMessage.getString("interfaceBatch.pollingCyclePlaceHolder") %>"/>
                    </td>
                </tr>
                <tr>

                    <th><%= localeMessage.getString("interface.batchPollingStartTime") %>
                    </th>
                    <td>
                        <input type="text" name="sndrcvstarthms" id="sndrcvstarthms" maxlength="5"
                               title="시분[00:00]형식으로 입력해주세요"
                               placeholder="<%= localeMessage.getString("interfaceBatch.pollingCyclePlaceHolder") %>"/>
                    </td>
                    <th><%= localeMessage.getString("interface.batchPollingEndTime") %>
                    </th>
                    <td>
                        <input type="text" name="sndrcvendhms" id="sndrcvendhms" maxlength="5"
                               title="시분[00:00]형식으로 입력해주세요"
                               placeholder="<%= localeMessage.getString("interfaceBatch.pollingCyclePlaceHolder") %>"/>
                    </td>
                </tr>
                <tr height="30px">
                    <th id="step_head" style="width:10%; border-right:1px solid #a3a9b1;" rowspan="9">실행 단계</th>
                    <th style="border-right:1px solid #a3a9b1;" colspan="2">
                        <big><font color="blue">-- <%= localeMessage.getString("interface.sourceInformation") %>
                            --</font></big>
                    </th>
                    <th style="border-right:1px solid #a3a9b1;" colspan="2">
                        <big><font color="blue">-- <%= localeMessage.getString("interface.targetInformation") %>
                            --</font></big>
                    </th>
                </tr>
                <tr>
                    <th><%= localeMessage.getString("common.systemCode") %>
                    </th>
                    <td>
                        <div class="select-style">
                            <select name="srcBzSystemCd" id="srcBzSystemCd" style="width: 100%;">
                            </select>
                        </div>
                        <%--<div id="srcBzSystemNm" style="display: inline-block;">
                        </div>--%>
                    </td>
                    <th><%= localeMessage.getString("common.systemCode") %>
                    </th>
                    <td>
                        <div class="select-style">
                            <select name="tgtBzSystemCd" id="tgtBzSystemCd" style="width: 100%;">
                            </select>
                        </div>
                        <%--<div id="tgtBzSystemNm" style="display: inline-block;">
                        </div>--%>
                    </td>
                </tr>
                <tr>
                    <th>SOURCE 어댑터</th>
                    <td>
                        <div class="select-style">
                            <select name="srcAdapter" id="srcAdapter" style="width: 100%;">
                            </select>
                        </div>
                    </td>
                    <th>TARGET 어댑터</th>
                    <td>
                        <div class="select-style">
                            <select name="tgtAdapter" id="tgtAdapter" style="width: 100%;">
                            </select>
                        </div>
                    </td>
                </tr>
                <tr name="trDb2db" style="display: none">
                    <th><!-- 데이터추출쿼리 -->
                        <button id="btn_D2dExtractQuery" class="ui-button ui-widget ui-corner-all"
                                title="데이터추출쿼리조회"><%= localeMessage.getString("interfaceBatch.extractDataQuery") %>
                        </button>
                    </th>
                    <td style="width:35%">
                        <textarea name="srcD2dDbExtractQuery" id="srcD2dDbExtractQuery"
                                  style="width:100%; height:85%; resize:none;" rows="5"
                                  title="select emp_name from table1"
                                  placeholder="select emp_name from table1"></textarea>
                    </td>
                    <th rowspan="4">
                        <button id="btn_D2dLoadQuery" class="ui-button ui-widget ui-corner-all"
                                title="데이터적재쿼리조회"><%= localeMessage.getString("interfaceBatch.storeDataQuery") %>
                        </button>
                    </th>
                    <td style="width:35%" rowspan="4">
                        <textarea name="tgtD2dDbLoadQuery" id="tgtD2dDbLoadQuery"
                                  style="width:100%; height:85%; resize:none;" rows="12"
                                  title="insert table2 (emp_name) values(#1#)"
                                  placeholder="insert table2 (emp_name) values(#1#)"></textarea>
                    </td>
                </tr>
                <tr name="trDb2db" style="display: none">
                    <th><%= localeMessage.getString("interfaceBatch.isStoreTranResult") %>
                    </th>
                    <td>
                        <input type="radio" id="trnsRsltRflctY" name="trnsD2dRsltRflctYn" value="Y" checked/> <label for="trnsRsltRflctY">Y</label>
                        <input type="radio" id="trnsRsltRflctN" name="trnsD2dRsltRflctYn" value="N"/> <label for="trnsRsltRflctN">N</label>
                    </td>
                </tr>
                <tr name="trDb2db" style="display: none">
                    <th>전송결과반영 어댑터</th>
                    <td>
                        <div class="select-style">
                            <select name="rstAdapter" id="rstAdapter" style="width: 60%;">
                            </select>
                        </div>
                    </td>
                </tr>
                <tr name="trDb2db" style="display: none">
                    <th><!-- 결과반영쿼리 -->
                        <button id="btn_D2dRsltRflctQuery" class="ui-button ui-widget ui-corner-all"
                                title="결과반영쿼리조회"><%= localeMessage.getString("interfaceBatch.storeResultQuery") %>
                        </button>
                    </th>
                    <td style="width:35%">
                        <textarea name="srcD2dDbRsltRflctQuery" id="srcD2dDbRsltRflctQuery"
                                  style="width:100%; height:85%; resize:none;" rows="5"
                                  title="update table1 set status = #1# where cond1 = #2#"
                                  placeholder="update table1 set status = #1# where cond1 = #2#"></textarea>
                    </td>
                </tr>
                <tr name="trDb2db" class="db2db-layout" style="display: none">
                    <th style="width:10%; border-right:1px solid #a3a9b1;">레이아웃</th>
                    <th>SOURCE</th>
                    <td style="width:35%">
                        <div id="db2dbGrid_source"></div>
                    </td>
                    <th>TARGET</th>
                    <td style="width:35%">
                        <div id="db2dbGrid_target"></div>
                    </td>
                </tr>
                <tr name="trFile2file" style="display: none">
                    <th><%= localeMessage.getString("interfaceBatch.filePath") %>
                    </th>
                    <td>
                        <input type="text" name="srcF2fFilePath" id="srcF2fFilePath" style="width:100%"/>
                    </td>
                    <th><%= localeMessage.getString("interfaceBatch.filePath") %>
                    </th>
                    <td style="width:35%">
                        <input type="text" name="tgtF2fFilePath" id="tgtF2fFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trFile2file" style="display: none">
                    <th>체크파일경로</th>
                    <td>
                        <input type="text" name="srcF2fChkFilePath" id="srcF2fChkFilePath" style="width:100%"/>
                    </td>
                    <th>체크파일경로</th>
                    <td style="width:35%">
                        <input type="text" name="tgtF2fChkFilePath" id="tgtF2fChkFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trFile2file" style="display: none">
                    <th>백업파일경로</th>
                    <td>
                        <input type="text" name="srcF2fBackupFilePath" id="srcF2fBackupFilePath" style="width:100%"/>
                    </td>
                    <th>백업파일경로</th>
                    <td style="width:35%">
                        <input type="text" name="tgtF2fBackupFilePath" id="tgtF2fBackupFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trFile2file" style="display: none">
                    <th style="width:10%; min-width: 120px;"><%= localeMessage.getString("interfaceBatch.fileNamePattern") %>
                    </th>
                    <td style="width:35%;">
                        <input type="text" name="srcF2fFileNm" id="srcF2fFileNm" title="regular expression 사용"
                               placeholder="<%= localeMessage.getString("interfaceBatch.srcFileNmPlaceHolder") %>"
                               style="width:calc(100% - 110px);"/>
                        <button type="button" class="cssbtn btn_regex_valid" id="btn_regex_valid_1" level="W"
                                status="NEW,DETAIL" style=""><i class="material-icons">search</i>검증
                        </button>
                    </td>
                    <th style="width:10%; min-width: 120px;">파일명/패턴</th>
                    <td style="width:35%;">
                        <input type="text" name="tgtF2fFileNm" id="tgtF2fFileNm" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trFile2file" style="display: none">
                    <th style="width:10%; min-width: 120px;">체크파일 검사여부</th>
                    <td>
                        <div class="select-style">
                            <select id="ff_checkYn">
                                <option value="Y">체크파일 검사 사용함</option>
                                <option value="N">체크파일 검사 사용안함</option>
                                <option value="E">내용없는 체크파일 검사 사용함</option>
                            </select>
                        </div>
                    </td>
                    <th style="width:10%; min-width: 120px;">수신후 처리옵션</th>
                    <td style="width:35%;">
                        <div class="select-style">
                            <select id="ff_nextOption">
                                <option value="1">체크파일 생성함</option>
                                <option value="2">체크파일 생성안함</option>
                                <option value="3">내용없는 체크파일 생성함</option>
                            </select>
                        </div>
                    </td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th><%= localeMessage.getString("interfaceBatch.filePath") %>
                    </th>
                    <td style="width:35%">
                        <input type="text" name="srcF2dFilePath" id="srcF2dFilePath" style="width:100%"/>
                    </td>
                    <th rowspan="6"><!-- 데이터적재쿼리 -->
                        <button id="btn_F2dDbLoadQuery" class="ui-button ui-widget ui-corner-all"
                                title="데이터적재쿼리조회"><%= localeMessage.getString("interfaceBatch.storeDataQuery") %>
                        </button>
                    </th>
                    <td style="width:35%" rowspan="6">
                        <textarea name="tgtF2dDbLoadQuery" id="tgtF2dDbLoadQuery"
                                  style="width:100%; height:85%; resize:none;" rows="8"
                                  title="insert table2 (emp_name) values(#1#)"
                                  placeholder="insert table2 (emp_name) values(#1#)"></textarea>
                    </td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th>체크파일경로</th>
                    <td style="width:35%">
                        <input type="text" name="srcF2dChkFilePath" id="srcF2dChkFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th>백업파일경로</th>
                    <td style="width:35%">
                        <input type="text" name="srcF2dBackupFilePath" id="srcF2dBackupFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th style="width:10%; min-width: 120px;"><%= localeMessage.getString("interfaceBatch.fileNamePattern") %>
                    </th>
                    <td style="width:35%;">
                        <input type="text" name="srcF2dFileNm" id="srcF2dFileNm" title="regular expression 사용"
                               placeholder="<%= localeMessage.getString("interfaceBatch.srcFileNmPlaceHolder") %>"
                               style="width:calc(100% - 110px);"/>
                        <button type="button" class="cssbtn btn_regex_valid" id="btn_regex_valid_2" level="W"
                                status="NEW,DETAIL" style=""><i class="material-icons">search</i>검증
                        </button>
                    </td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th>File Encoding</th>
                    <td><input type="text" id="srcF2dFileEnc" name="srcF2dFileEnc"></td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th style="width:10%; min-width: 120px;">체크파일 검사여부</th>
                    <td>
                        <div class="select-style">
                            <div class="select-style">
                                <select id="fd_checkYn">
                                    <option value="Y">체크파일 검사 사용함</option>
                                    <option value="N">체크파일 검사 사용안함</option>
                                    <option value="E">내용없는 체크파일 검사 사용함</option>
                                </select>
                            </div>
                        </div>
                    </td>
                </tr>
                <tr name="trFile2db" style="display: none">
                    <th style="width:10%; border-right:1px solid #a3a9b1;">레이아웃</th>
                    <th>SOURCE</th>
                    <td style="width:35%">

                    </td>
                    <th>TARGET</th>
                    <td style="width:35%">
                        <div id="file2dbGrid"></div>
                    </td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th rowspan="3"><!-- 데이터추출쿼리 -->
                        <button id="btn_D2fDbExtractQuery" class="ui-button ui-widget ui-corner-all"
                                title="데이터추출쿼리조회"><%= localeMessage.getString("interfaceBatch.extractDataQuery") %>
                        </button>
                    </th>
                    <td rowspan="3" style="width:35%">
                        <textarea name="srcD2fDbExtractQuery" id="srcD2fDbExtractQuery"
                                  style="width:100%; height:85%; resize:none;" rows="5"
                                  title="select emp_name from table1"
                                  placeholder="select emp_name from table1"></textarea>
                    </td>
                    <th><%= localeMessage.getString("interfaceBatch.filePath") %>
                    </th>
                    <td style="width:35%">
                        <input type="text" name="tgtD2fFilePath" id="tgtD2fFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th>체크파일경로</th>
                    <td style="width:35%">
                        <input type="text" name="tgtD2fChkFilePath" id="tgtD2fChkFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th>백업파일경로</th>
                    <td style="width:35%">
                        <input type="text" name="tgtD2fBackupFilePath" id="tgtD2fBackupFilePath" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th><%= localeMessage.getString("interfaceBatch.isStoreTranResult") %>
                    </th>
                    <td>
                        <input type="radio" id="trnsD2fRsltRflctY" name="trnsD2fRsltRflctYn" value="Y" checked/> <label
                            for="trnsD2fRsltRflctY">Y</label>
                        <input type="radio" id="trnsD2fRsltRflctN" name="trnsD2fRsltRflctYn" value="N"/> <label
                            for="trnsD2fRsltRflctN">N</label>
                    </td>
                    <th style="width:10%; min-width: 120px;"><%= localeMessage.getString("interfaceBatch.fileNamePattern") %>
                    </th>
                    <td style="width:35%;"><input type="text" name="tgtD2fFileNm" id="tgtD2fFileNm" style="width:100%"/>
                    </td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th>전송결과반영 어댑터</th>
                    <td>
                        <select name="rstD2fAdapter" id="rstD2fAdapter" style="width: 50%;">
                        </select>
                    </td>
                    <th>File Encoding</th>
                    <td><input type="text" id="tgtD2fFileEnc" name="tgtD2fFileEnc"></td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th><!-- 결과반영쿼리 -->
                        <button id="btn_D2fRsltRflctQuery" class="ui-button ui-widget ui-corner-all"
                                title="결과반영쿼리조회"><%= localeMessage.getString("interfaceBatch.storeResultQuery") %>
                        </button>
                    </th>
                    <td style="width:35%">
                        <textarea name="srcD2fDbRsltRflctQuery" id="srcD2fDbRsltRflctQuery"
                                  style="width:100%; height:85%; resize:none;" rows="5"
                                  title="update table1 set status = #1# where cond1 = #2#"
                                  placeholder="update table1 set status = #1# where cond1 = #2#"></textarea>
                    </td>
                    <th style="width:10%; min-width: 120px;">수신후 처리옵션</th>
                    <td style="width:35%;">
                        <div class="select-style">
                            <select id="df_nextOption">
                                <option value="1">체크파일 생성함</option>
                                <option value="2">체크파일 생성안함</option>
                                <option value="3">내용없는 체크파일 생성함</option>
                            </select>
                        </div>
                    </td>
                </tr>
                <tr name="trDb2file" style="display: none">
                    <th style="width:10%; border-right:1px solid #a3a9b1;">레이아웃</th>
                    <th>SOURCE</th>
                    <td style="width:35%">
                        <div id="db2fileGrid"></div>
                    </td>
                    <th>TARGET</th>
                    <td style="width:35%">

                    </td>
                </tr>
                </tbody>
            </table>
        </form>
    </div><!-- end content_middle -->
</div><!-- end right_box -->
<div id="add_row_dialog" title="항목 추가">
    <input type="hidden" id="dialogGridId"/>
    추가 행 : <input type="text" name="add_row_count" style="width:30px"/>갯수
</div>
<div id="modal2" class="modal">
    <div class="modal-content" style="display: block;">
        <div align="right" style="margin-bottom: 10px;">
            <table class="search_condition" style="margin-bottom: 0" cellspacing=0;>
                <tbody>
                <tr>
                    <th>파일명 패턴</th>
                    <td>
                        <input id="modalFileNamePattern" name="modalFileNamePattern" type="text" readonly="readonly"/>
                    </td>
                    <th>실제 파일명</th>
                    <td>
                        <input id="modalRealFileName" name="modalRealFileName" type="text"/>
                    </td>
                    <th>검색</th>
                    <td align="center" style="width: 10%;">
                        <button style="display: none;" type="button" class="cssbtn" id="btn_modal_regex_valid_check"
                                level="W" status="DETAIL,NEW"><i
                                class="material-icons">search</i><%=localeMessage.getString("button.search")%>
                        </button>
                    </td>
                </tr>
                </tbody>
            </table>
        </div>
    </div>
</div>
<div id="loadingModal" class="loadingModal">
    <div class="spinner"></div>
</div>
</body>
</html>

