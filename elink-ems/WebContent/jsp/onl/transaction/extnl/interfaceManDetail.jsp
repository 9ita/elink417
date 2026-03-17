<%@ page language="java" contentType="text/html; charset=utf-8" %>
<%@ page import="java.io.*" %>
<%@ page import="com.eactive.eai.rms.common.datasource.DataSourceContextHolder" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
    response.setHeader("Pragma", "No-cache");
    response.setHeader("Cache-Control", "no-cache");
    response.setHeader("Expires", "0");

    String curDataSourceName = DataSourceContextHolder.getDataSourceType().getName();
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
            z-index: 1;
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
            background-color: rgba(0,0,0,0.4);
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
        var isDetail = false;
        var selectName = "eaiBzwkDstcd,extBizList";   // selectBox Name

        function getAdapters(obj, adptrIoDstcd, type) {
            var postData = [];
            if ($("input[name=eaiTranName]").val() == "") return;
            if ($("select[name=eaiBzwkDstcd]").val() == "") return;
            if (adptrIoDstcd == "IN") {
                queryType = "1";
            } else {
                queryType = "3";
            }

            var eaiTranName = $("input[name=eaiTranName]").val();
            postData.push({name: "cmd", value: "LIST_ADAPTER_COMBO"});
            postData.push({name: "adptrIoDstcd", value: adptrIoDstcd});
            //postData.push({name:"queryType",value:queryType});
            //postData.push({name:"chnlCd",value:eaiTranName.substring(0,3)});
            //postData.push({name:"chnlCd2",value:eaiTranName.substring(eaiTranName.length-3,eaiTranName.length)});
            postData.push({name: "eaiBzwkDstcd", value: $("select[name=eaiBzwkDstcd]").val()});
            if (type != undefined) {
                postData.push({name: "asyncDstcd", value: type});
            }
            obj.find('option').remove();

            $.ajax({
                type: "POST",
                url: '<c:url value="/onl/transaction/extnl/interfaceMan.json" />',
                dataType: "json",
                async: false,
                data: postData,
                success: function (json) {
                    // new makeOptions("ADPTRBZWKGROUPNAME", "ADPTRBZWKGROUPDESC").setObj(obj).setFormat(codeName3OptionFormat).setNoValueInclude(true).setData(json.adapter).setAttr("std", "ADPTRMSGPTRNCD").rendering();
                    obj.append("<option value=''>선택안함");
                    $.each( json.adapter, function(i, v){
                        obj.append("<option value='" + v.ADPTRBZWKGROUPNAME + "' std='"+ v.ADPTRMSGPTRNCD + "' responseType='" + v.responseType + "'>" + "[" + v.ADPTRBZWKGROUPNAME + "]" + v.ADPTRBZWKGROUPDESC );
                    })

                    var io = $("select[name=io]").val();
                    var reqRes = $("select[name=splizDmndDstcd]").val();
                    let objName = $(obj).prop("name");
                    let strSvcMotivUseDstcd = $("select[name='svcMotivUseDstcd']").val();

                    $.each($(obj).children(), function(idx, val){
                        if(!checkTranRecv(strSvcMotivUseDstcd, $(val), objName)){
                            $(val).remove();
                        }
                    });

                    if ('FEP' == '<%=curDataSourceName%>') {
                        if( objName == "fromAdapter" ){
                            if( (reqRes == "S" && io == "O") || (reqRes == "R" && io == "I") ){
                                // 타발요청, 당발응답 비표준만 표시되어야 함
                                $.each($(obj).children(), function(idx, val){
                                    if( idx != 0 ){
                                        if( $(val).attr("std") == "K" ){
                                            $(val).remove();
                                        }
                                    }
                                });
                            } else if ( (reqRes == "R" && io == "O") || (reqRes == "S" && io == "I") ){
                                // 타발응답, 당발요청 표준만 표시되어야 함
                                $.each($(obj).children(), function(idx, val){
                                    if( idx != 0 ){
                                        if( $(val).attr("std") != "K" ){
                                            $(val).remove();
                                        }
                                    }
                                });
                            }
                        } else if(objName == "toAdapter"){
                            if( (reqRes == "S" && io == "O") || (reqRes == "R" && io == "I") ){
                                // 타발요청, 당발응답 표준만 표시되어야 함
                                $.each($(obj).children(), function(idx, val){
                                    if( idx != 0 ){
                                        if( $(val).attr("std") != "K" ){
                                            $(val).remove();
                                        }
                                    }
                                });
                            } else if ( (reqRes == "R" && io == "O") || (reqRes == "S" && io == "I") ){
                                // 타발응답, 당발요청 비표준만 표시되어야 함
                                $.each($(obj).children(), function(idx, val){
                                    if( idx != 0 ){
                                        if( $(val).attr("std") == "K" ){
                                            $(val).remove();
                                        }
                                    }
                                });
                            }
                        } else if(objName == "extAdapter"){
                            if( (reqRes == "S" && io == "O") || (reqRes == "R" && io == "I") ){
                                // 타발요청, 당발응답 비표준만 표시되어야 함
                                $.each($(obj).children(), function(idx, val){
                                    if( idx != 0 ){
                                        if( $(val).attr("std") == "K" ){
                                            $(val).remove();
                                        }
                                    }
                                });
                            } else if ( (reqRes == "R" && io == "O") || (reqRes == "S" && io == "I") ){
                                // 타발응답, 당발요청 표준만 표시되어야 함
                                $.each($(obj).children(), function(idx, val){
                                    if( idx != 0 ){
                                        if( $(val).attr("std") != "K" ){
                                            $(val).remove();
                                        }
                                    }
                                });
                            }
                        }
                    }
                },
                error: function (e) {
                    alert(e.responseText);
                }
            });
        }

        function checkTranRecv(type, obj, adapterType){
            if( type == "SYNC" ){
                if(obj.attr("responseType") == "SYNC"){
                    return true;
                }
            } else if( type == "ASYN" ){
                if(obj.attr("responseType") == "ASYN"){
                    return true;
                }
            } else if( type == "ASYN_SYNC" ){
                if(obj.attr("responseType") == "ASYN" && adapterType == "fromAdapter"){
                    return true;
                } else if(obj.attr("responseType") == "SYNC" && adapterType == "toAdapter"){
                    return true;
                } else if(obj.attr("responseType") == "ASYN" && adapterType == "extAdapter"){
                    return true;
                }

            } else if( type == "SYNC_ASYN" ){
                if(obj.attr("responseType") == "SYNC" && adapterType == "fromAdapter"){
                    return true;
                } else if(obj.attr("responseType") == "ASYN" && adapterType == "toAdapter"){
                    return true;
                }
            }
            return false;
        }

        function adapterChange() {
            var value = $("select[name=svcMotivUseDstcd]").val();
            var reqRes = $("select[name=splizDmndDstcd]").val();
            $("select[name=toAdapter]").attr('disabled', false);
            if (value == "SYNC") {
                $("tr[name=tr_extAdapter]").hide();
                getAdapters($("select[name=fromAdapter]"), "IN");
                getAdapters($("select[name=toAdapter]"), "OU");
            } else if (value == "ASYN") {
                $("tr[name=tr_extAdapter]").hide();
                getAdapters($("select[name=fromAdapter]"), "IN");
                getAdapters($("select[name=toAdapter]"), "OU");
            } else if (value == "ASYN_SYNC") {
                $("tr[name=tr_extAdapter]").show();
                getAdapters($("select[name=fromAdapter]"), "IN");
                getAdapters($("select[name=toAdapter]"), "OU");
                getAdapters($("select[name=extAdapter]"), "OU");
            } else if (value == "SYNC_ASYN") {
                $("tr[name=tr_extAdapter]").hide();
                if (reqRes != "R") {
                    getAdapters($("select[name=fromAdapter]"), "IN");
                    getAdapters($("select[name=toAdapter]"), "OU");
                } else {
                    getAdapters($("select[name=fromAdapter]"), "IN");
                    $("select[name=toAdapter]").attr('disabled', true);
                }
            }

            createLayoutField();
        }

        function createLayoutField(){
            // layout 및 transform 필드에 값을 SET
            // adapter 값이 설정된 상황에서 set
            let strFromAdapter = $("select[name=fromAdapter]").val();
            let strToAdapter = $("select[name=toAdapter]").val();
            let strEaiBzwkDstcd = $("select[name=eaiBzwkDstcd]").val(); // 업무구분
            let strEaiTranName = $("input[name=eaiTranName]").val(); // 인터페이스ID
            let strEaiSvcName = $("input[name=eaiSvcName]").val(); // IF서비스코드

            var value = $("select[name=svcMotivUseDstcd]").val();
            var reqRes = $("select[name=splizDmndDstcd]").val();

            if( strFromAdapter != undefined && strToAdapter != undefined ){
                // 출발지 시스템코드
                let strFromAdapterSysCd = strFromAdapter.substring(1,4);
                let strToAdapterSysCd = strToAdapter.substring(1,4);

                // service type 이 FEP 일 경우 CRD 를 제외한 코드는 EXT 로 처리
                if( "FEP" == sessionStorage["serviceType"] ) {
                    if( strFromAdapterSysCd != "CRD" ){
                        strFromAdapterSysCd = "EXT";
                    }
                    if( strToAdapterSysCd != "CRD" ){
                        strToAdapterSysCd = "EXT";
                    }
                }

                // 레이아웃 포멧
                // 업무구분 _ 인터페이스ID _ 시스템코드 + S or R

                // 변환 포멧
                // TRANSFORM _ 업무구분 _ IF서비스코드 _ REQ or RES or ERR

                // 출발지 레이아웃 SET
                $("#layoutMappingNameREQSource").val(strEaiBzwkDstcd + "_" + strEaiTranName + "_" + strFromAdapterSysCd + "S");
                $("#layoutMappingNameRESSource").val(strEaiBzwkDstcd + "_" + strEaiTranName + "_" + strFromAdapterSysCd + "R");
                $("#layoutMappingNameERRSource").val(strEaiBzwkDstcd + "_" + strEaiTranName + "_" + strFromAdapterSysCd + "E");
                // 변환 SET
                $("#cnvsnNameREQ").val("TRANSFORM_" + strEaiBzwkDstcd + "_" + strEaiSvcName + "_REQ");
                $("#cnvsnNameRES").val("TRANSFORM_" + strEaiBzwkDstcd + "_" + strEaiSvcName + "_RES");
                $("#cnvsnNameERR").val("TRANSFORM_" + strEaiBzwkDstcd + "_" + strEaiSvcName + "_ERR");

                // 목적지 레이아웃 SET
                $("#layoutMappingNameREQTarget").val(strEaiBzwkDstcd + "_" + strEaiTranName + "_" + strToAdapterSysCd + "S");
                $("#layoutMappingNameRESTarget").val(strEaiBzwkDstcd + "_" + strEaiTranName + "_" + strToAdapterSysCd + "R");
                $("#layoutMappingNameERRTarget").val(strEaiBzwkDstcd + "_" + strEaiTranName + "_" + strToAdapterSysCd + "E");

                // view 구분
                $(".layout_view").show();
                if( value == "SYNC" || value == "ASYN_SYNC" ){
                    $("tr[name=layoutView_sync]").show();
                    $("tr[name=layoutView_async]").show();
                } else if ( value == "ASYN"  && reqRes == "S" ){
                    $("tr[name=layoutView_sync]").show();
                    $("tr[name=layoutView_async]").hide();
                } else if ( value == "SYNC_ASYN"  && reqRes == "S" ){
                    $("tr[name=layoutView_sync]").show();
                    $("tr[name=layoutView_async]").show();
                } else if ( value == "SYNC_ASYN"  && reqRes == "R" ){
                    $("tr[name=layoutView_sync]").hide();
                    $("tr[name=layoutView_async]").hide();
                    $(".layout_view").hide()
                } else {
                    $("tr[name=layoutView_sync]").hide();
                    $("tr[name=layoutView_async]").show();
                }
            }
        }

        function checkDirection(){
            let strIo = $("select[name=io]").val(); // 당타발구분(I/O)
            let strSplizDmndDstcd = $("select[name=splizDmndDstcd]").val(); // 전문요청구분(S/R)
            let strSvcMotivUseDstcd = $("select[name=svcMotivUseDstcd]").val(); // 송수신구분 (SYNC/ASYN/ASYN_SYNC/SYNC_ASYN)

            if( "EAI" == sessionStorage["serviceType"] ){
                if( strSplizDmndDstcd == "R" && ( strSvcMotivUseDstcd == "ASYN" || strSvcMotivUseDstcd == "SYNC_ASYN" ) ){
                    $("#rightArrow").hide();
                    $("#leftArrow").show();
                    arrowDirection("L");
                } else {
                    $("#rightArrow").show();
                    $("#leftArrow").hide();
                    arrowDirection("R");
                }
            } else if( "FEP" == sessionStorage["serviceType"] ){
                // fep 는 추가로 in / out adapter 자리도 변경한다.
                if( (strIo == "I" && strSplizDmndDstcd == "R" && strSvcMotivUseDstcd == "SYNC_ASYN")
                    || (strIo == "I" && strSplizDmndDstcd == "R" && strSvcMotivUseDstcd == "ASYN")
                    || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "SYNC")
                    || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "ASYN")
                    || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "ASYN_SYNC")
                    || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "SYNC_ASYN")) {
                    $("#rightArrow").hide();
                    $("#leftArrow").show();
                    arrowDirection("L");
                } else {
                    $("#rightArrow").show();
                    $("#leftArrow").hide();
                    arrowDirection("R");
                }
            }
        }

        function arrowDirection(direction){
            // 각 테이블에 있는 adapter의 clone 객체를 생성
            // 각 테이블 아래에 있는 adapter를 삭제한 후 clone 을 붙임
            // getAdapter 수행

            let objFromAdapter = $("#fromAdapterTag").detach();
            let objToAdapter = $("#toAdapterTag").detach();
            let objFromLayout = $("#tableInBound").detach();
            let objToLayout = $("#tableOutBound").detach();

            $("#startPosition").find("table").remove();
            $("#endPosition").find("table").remove();

            if( direction == "R" ){
                // in -> out
                $("div[name=from]").text("레이아웃(출발지)");
                $("div[name=to]").text("레이아웃(목적지)");
                $("#startPosition").append(objFromAdapter);
                $("#endPosition").append(objToAdapter);
                $("#leftObj").append(objFromLayout);
                $("#rigthObj").append(objToLayout);
                $("#rightArrow").show();
                $("#leftArrow").hide();
            } else if( direction == "L" ){
                // out <- in
                $("div[name=from]").text("레이아웃(목적지)");
                $("div[name=to]").text("레이아웃(출발지)");
                $("#startPosition").append(objToAdapter);
                $("#endPosition").append(objFromAdapter);
                $("#leftObj").append(objToLayout);
                $("#rigthObj").append(objFromLayout);
                $("#rightArrow").hide();
                $("#leftArrow").show();
            }

            // $("#endPosition").append()
            // if( "EAI" == sessionStorage["serviceType"] ){
            //
            //     $("#startPosition").append(objFromAdapter);
            //     $("#endPosition").append(objToAdapter);
            //
            //     if( direction == "R" ){
            //         $("#rightArrow").show();
            //         $("#leftArrow").hide();
            //     } else if( diretion == "L" ){
            //         $("#rightArrow").hide();
            //         $("#leftArrow").show();
            //     }
            // } else if( "FEP" == sessionStorage["serviceType"] ){
            //
            // }

            <%--$("select[name='fromAdapter']").on("change", function () {--%>

            <%--    let strADPTRMSGPTRNCD = $("select[name=fromAdapter] option:selected").attr("std");--%>

            <%--    if (strADPTRMSGPTRNCD != "K") {--%>
            <%--        if ('EAI' == '<%=curDataSourceName%>' || 'FEP' == '<%=curDataSourceName%>') {--%>
            <%--            $(".bzwkSvcKeyName_row").show();--%>
            <%--            // $("#btn_bzwkSvcKey_auto_generate")[0].style.display = "none";--%>
            <%--        }--%>
            <%--    } else {--%>
            <%--        if ('EAI' == '<%=curDataSourceName%>' || 'FEP' == '<%=curDataSourceName%>') {--%>
            <%--            $(".bzwkSvcKeyName_row").hide();--%>
            <%--        }--%>
            <%--    }--%>

            <%--    createLayoutField();--%>
            <%--});--%>

            <%--$("select[name=toAdapter]").on("change", function(){--%>
            <%--    createLayoutField();--%>
            <%--});--%>
        }

        function init(url, key, callback) {
            if ('FEP' == '<%=curDataSourceName%>') {
                $(".bzwkSvcKeyName_row").show();
                $("#fepSourceTargetTable")[0].style.display = "flex";
                $("input[name=eaiTranName]").prop("style", "");
                $("#btn_eaiTranName_generate").hide();
            } else if ('EAI' == '<%=curDataSourceName%>') {
                $("#sourceTargetTable")[0].style.display = "flex";
                $("input[name=eaiTranName]").prop("style", "");
                $("#btn_eaiTranName_generate").hide();
                /*$("input[name=eaiTranName]").prop("style", "width:calc(100% - 140px);");
                $("#btn_eaiTranName_generate").show();*/
            } else {
                $("#sourceTargetTable")[0].style.display = "flex";
                $("input[name=eaiTranName]").attr('readonly', false);
            }

            if (isDetail) {
                $("input[name=bzwkSvcKeyName]").attr('readonly', true);
                $("input[name=eaiTranName]").attr('readonly', true);
                $("#sourceSystem").attr('readonly', true);
                $("#targetSystem").attr('readonly', true);
            }

            $.ajax({
                type: "POST",
                url: url,
                dataType: "json",
                data: {cmd: 'LIST_DETAIL_COMBO'},
                success: function (json) {
                    new makeOptions("CODE", "NAME").setObj($("select[name=eaiBzwkDstcd]")).setData(json.bizList).setFormat(codeName3OptionFormat).rendering();
                    new makeOptions("CODE", "NAME").setObj($("select[name=extBizList]")).setData(json.extBizList).setFormat(codeName3OptionFormat).rendering();
                    new makeOptions("CODE", "NAME").setObj($("select[name=io]")).setNoValueInclude(true).setData(json.ioList).setFormat(codeName3OptionFormat).rendering();
                    new makeOptions("CODE", "NAME").setObj($("select[name=splizDmndDstcd]")).setNoValueInclude(true).setData(json.reqResList).setFormat(codeName3OptionFormat).rendering();
                    new makeOptions("CODE", "NAME").setObj($("select[name=svcMotivUseDstcd]")).setNoValueInclude(true).setData(json.syncAsyncList).rendering();


                    if (key == "") {
                        setSearchable(selectName);   // 콤보에 searchable 설정
                    }

                    if (typeof callback === 'function') {
                        callback(url, key);
                    }
                },
                error: function (e) {
                    alert(e.responseText);
                }
            });
        }

        function detail(url, key) {
            if (!isDetail){
                $(".loadAdapter").remove();
                // $(".newAdapter").show();
                return;
            }

            // $(".newAdapter").remove();

            $(".loadAdapter").remove();
            $(".layout_view").remove();
            $(".newAdapter").show();

            $.ajax({
                type: "POST",
                url: url,
                dataType: "json",
                data: {cmd: 'DETAIL', eaiSvcName: key},
                success: function (json) {
                    var data = json;

                    let strIo = data.IO; // 당타발구분(I/O)
                    let strSplizDmndDstcd = data.SPLIZDMNDDSTCD ; // 전문요청구분(S/R)
                    let strSvcMotivUseDstcd = data.SVCMOTIVUSEDSTCD; // 송수신구분 (SYNC/ASYN/ASYN_SYNC/SYNC_ASYN)

                    // 받은 데이터를 기준으로 arrow 방향 지정
                    if( "EAI" == sessionStorage["serviceType"] ){
                        if( strSplizDmndDstcd == "R" && ( strSvcMotivUseDstcd == "ASYN" || strSvcMotivUseDstcd == "SYNC_ASYN" ) ){
                            $("#rightArrow").hide();
                            $("#leftArrow").show();
                            arrowDirection("L");
                        } else {
                            $("#rightArrow").show();
                            $("#leftArrow").hide();
                            arrowDirection("R");
                        }
                    } else if( "FEP" == sessionStorage["serviceType"] ){
                        // fep 는 추가로 in / out adapter 자리도 변경한다.
                        if( (strIo == "I" && strSplizDmndDstcd == "R" && strSvcMotivUseDstcd == "SYNC_ASYN")
                            || (strIo == "I" && strSplizDmndDstcd == "R" && strSvcMotivUseDstcd == "ASYN")
                            || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "SYNC")
                            || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "ASYN")
                            || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "ASYN_SYNC")
                            || (strIo == "O" && strSplizDmndDstcd == "S" && strSvcMotivUseDstcd == "SYNC_ASYN")) {
                            $("#rightArrow").hide();
                            $("#leftArrow").show();
                            arrowDirection("L");
                        } else {
                            $("#rightArrow").show();
                            $("#leftArrow").hide();
                            arrowDirection("R");
                        }
                    }

                    $("input[name=eaiSvcName]").attr('readonly', true);
                    $("#ajaxForm input,#ajaxForm textarea").each(function () {
                        var name = $(this).attr("name");
                        var tag = $(this).prop("tagName").toLowerCase();
                        if( name != undefined ){
                            $(tag + "[name=" + name + "]").val(data[name.toUpperCase()]);
                        }
                    });
                    $("select[name=eaiBzwkDstcd]").val(data["EAIBZWKDSTCD"]).attr("disabled", "disabled");//업무구분코드
                    $("select[name=io]").val(data["IO"]).attr("disabled", "disabled");//당타발구분
                    $("select[name=splizDmndDstcd]").val(data["SPLIZDMNDDSTCD"]).attr("disabled", "disabled");//전문요청구분
                    $("select[name=stndTelgmWtinExtnlDstcd]").val(data["STNDTELGMWTINEXTNLDSTCD"]);//내외부구분
                    $("select[name=svcMotivUseDstcd]").val(data["SVCMOTIVUSEDSTCD"]);//송수신방법구분
                    adapterChange();
                    $("select[name=fromAdapter]").val(data["FROMADAPTER"]);//fromAdapter
                    $("select[name=toAdapter]").val(data["TOADAPTER"]);//toAdapter
                    $("select[name=extAdapter]").val(data["EXTADAPTER"]);//extAdapter

                    $("select[name=occurDstcd]").val(data["OCCURDSTCD"]);//extAdapter
                    $("select[name=transKind]").val(data["TRANSKIND"]);//extAdapter

                    $("#btn_fepInterfaceID_auto_generate").hide();

                    let listEaiSvcName = $("input[name=eaiTranName]").val().split("_");

                    $("select[name='extBizList']").val(listEaiSvcName[0]);

                    $("select[name='extBizList']").prop('disabled', true);
                    $("#tranKey1").prop('readonly', 'readonly');
                    $("#tranKey2").prop('readonly', 'readonly');
                    $("#tranKey3").prop('readonly', 'readonly');

                    if ($.trim(listEaiSvcName[1]) != '') {
                        $("#tranKey1").val(listEaiSvcName[1]);
                    }

                    if ($.trim(listEaiSvcName[2]) != '') {
                        $("#tranKey2").val(listEaiSvcName[2]);
                    }

                    if ($.trim(listEaiSvcName[3]) != '') {
                        $("#tranKey3").val(listEaiSvcName[3]);
                    }

                    if( data["ITEMLIST"].length > 0 ){
                        // 업무서비스 키가 1 개 이상인 케이스
                        $("#bzwkSvcKeyName_row").remove();
                        $("#serviceId_row").remove();
                        let insertRowCount = 0;
                        $.each(data["ITEMLIST"], function(i,v){

                            if( v.id.bzwksvckeyname != undefined ){
                                let innerHtml = '<tr name="trBzwkSvcKeyName" class="bzwkSvcKeyName_row">'
                                innerHtml += '<th style="width:20%;"><%=localeMessage.getString("interfaceMan.bzwkSvcKeyName")%>' + (i+1) + '</th>';
                                innerHtml += '<td style="width:80%;">';
                                innerHtml += '    <input type="text" disabled=true name="bzwkSvcKeyName" value="' + v.id.bzwksvckeyname + '"/>';
                                innerHtml += '</td>';
                                innerHtml += '</tr>';

                                if( i == 0 ){
                                    $("#extInfo tr:eq(0)").before(innerHtml);
                                } else {
                                    $("#extInfo tr:eq("+ insertRowCount +")").after(innerHtml);
                                    insertRowCount++;
                                }
                            }

                            if( v.columnvalue != undefined ){
                                let innerHtml = '<tr class="bzwkSvcKeyName_row">'
                                innerHtml += '<th style="width:20%;"><%=localeMessage.getString("interfaceMan.serviceId")%>' + (i+1) + '</th>';
                                innerHtml += '<td style="width:80%;">';
                                innerHtml += '    <input type="text" name="serviceId" value="' + v.columnvalue + '"/>';
                                innerHtml += '</td>';
                                innerHtml += '</tr>';

                                $("#extInfo tr:eq("+ insertRowCount +")").after(innerHtml);
                                insertRowCount++;
                            }

                        });
                    }

                    let strADPTRMSGPTRNCD = $("select[name=fromAdapter] option:selected").attr("std");

                    if (strADPTRMSGPTRNCD != "K") {
                        // $("#extInfo").find("input").prop("disabled", false);
                        // $("#extInfo").find("button").prop("disabled", false);
                        if ('EAI' == '<%=curDataSourceName%>' || 'FEP' == '<%=curDataSourceName%>') {
                            $(".bzwkSvcKeyName_row").show();
                            if($("#btn_bzwkSvcKey_auto_generate").is(":visible")){
                                $("#btn_bzwkSvcKey_auto_generate")[0].style.display = "none";
                            }
                        }
                    } else {
                        // $("#extInfo").find("input").prop("disabled", true);
                        // $("#extInfo").find("button").prop("disabled", true);
                        if ('EAI' == '<%=curDataSourceName%>' || 'FEP' == '<%=curDataSourceName%>') {
                            $(".bzwkSvcKeyName_row").hide();
                        }
                    }
                    setSearchable(selectName);   // 콤보에 searchable 설정
                },
                error: function (e) {
                    alert(e.responseText);
                }
            });
        }

        function makeEaiSvcName() {
            var eaiTranName = $("input[name=eaiTranName]").val();
            if (eaiTranName == "") return;

            var io = $("select[name=io]").val();
            if (io == "") return;

            var reqRes = $("select[name=splizDmndDstcd]").val();
            if (reqRes == "") return;

            var inout = "";
            if ("EAI" == sessionStorage["serviceType"] || "MCI" == sessionStorage["serviceType"]) {
                if (io == "I") { //당발
                    inout = "1";
                } else {
                    inout = "2";
                }
            } else {
                if (reqRes == "S" && io == "O") { //타발요청
                    inout = "1";
                } else if (reqRes == "R" && io == "O") { //당발응답
                    inout = "2";
                } else if (reqRes == "S" && io == "I") { //당발요청
                    inout = "2";
                } else if (reqRes == "R" && io == "I") { //타발응답
                    inout = "1";
                }
            }
            $("input[name=stndTelgmWtinExtnlDstcd]").val(inout);
            $("input[name=eaiSvcName]").val(eaiTranName.trim() + reqRes + inout);

            $("input[name=eaiSvcName]").trigger("change");

        }

        function isValid() {
            if ($('select[name=eaiBzwkDstcd]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.eaiBzwkDstcd")%><%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($('input[name=eaiTranName]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.ifId")%><%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($('input[name=eaiSvcDesc]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.ifDesc")%><%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($('select[name=io]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.io")%><%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($('select[name=splizDmndDstcd]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.splizDmndDstcd")%><%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($('select[name=svcMotivUseDstcd]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.svcMotivUseDstcd")%><%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }

            if (($('select[name=bzwkFldName1]').val() != "" || $('select[name=bzwkFldName12]').val() != "") && $('select[name=layoutMappingName]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.valid_layoutMappingName")%>");
                return false;
            }

            if ($('select[name=fromAdapter]').val() == "") {
                alert("<%=localeMessage.getString("interfaceMan.selectAdapter")%>(INBOUND)<%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($('select[name=toAdapter]').val() == "") {
                if ($('select[name=svcMotivUseDstcd]').val() != "SYNC_ASYN" || $("select[name=splizDmndDstcd] :selected").val() != "R" || sessionStorage["serviceType"] != "EAI") {
                    alert("<%=localeMessage.getString("interfaceMan.selectAdapter")%>(OUTBOUND)<%=localeMessage.getString("interfaceMan.valid")%>");
                    return false;
                }
            }

            if ($('select[name=extAdapter]').val() == "" && $('select[name=svcMotivUseDstcd]').val() == "ASYN_SYNC") {
                alert("<%=localeMessage.getString("interfaceMan.selectAdapter")%>(ASYN-SYNC)<%=localeMessage.getString("interfaceMan.valid")%>");
                return false;
            }
            if ($("select[name=fromAdapter] option:selected").attr("std") == "K") {
                // 표준일경우
                // 화면에 해당 값이 표시되지 않기 때문에 오류 메시지 대신 해당 필드의 값을 삭제 처리

                $("input[name=bzwkSvcKeyName]").val("");
                $("input[name=serviceId]").val("");
                // if ($("input[name=serviceId]").val() != "") {
                //     alert("INBOUND 어댑터가 표준 어댑터이기 때문에, 서비스ID를 입력 할 수 없습니다.");
                //     return false;
                // }
            } else {
                if ($("input[name=bzwkSvcKeyName]").val().trim() == "") {
                    if( !detail ){
                        alert("INBOUND 어댑터가 표준 어댑터가 아니기 때문에, 업무 서비스키를 설정해야 합니다.");
                    } else {
                        alert("INBOUND 어댑터가 표준 어댑터가 아니기 때문에, 업무 서비스키를 설정해야 합니다. \n내부표준메시지 화면에서 업무 서비스키를 설정 후 다시 저장바랍니다.");
                    }

                    return;
                }
                if ($("input[name=serviceId]").val().trim() == "") {
                    if ($("select[name=splizDmndDstcd]").val() == "R") {
                        var ret = confirm("API 경로가 입력되지 않았습니다. \n공백으로 처리하면 요청의 API 경로를 참조합니다. \n계속하시겠습니까?");
                        if (ret) {
                            $("input[name=serviceId]").val(" ");
                        } else {
                            alert("API 경로를 입력 하셔야 됩니다.");
                            return false;
                        }
                    } else {
                        alert("API 경로를 입력 하셔야 됩니다.");
                        return false;
                    }
                }
            }

            let io = $("[name=io]").val();
            let sendRecv = $("[name=splizDmndDstcd]").val();

            if ('FEP' == '<%=curDataSourceName%>') {
                if ((io == 'I' && sendRecv == 'R') || (io == 'O' && sendRecv == 'S')) {
                    if ($("input[name=bzwkSvcKeyName]").val() == '') {
                        // FEP 당발응답 OR 타발요청에는 INBOUND 어뎁터가 비표준 어뎁터로 설정되어야 합니다.
                        alert('FEP 당발응답 OR 타발요청에는 INBOUND 어댑터가 비표준 어댑터로 설정되어야 합니다.');
                        return;
                    }
                }
            }

            let fromAdapterSysCd = $('select[name=fromAdapter]').val();
            let toAdapterSysCd = $('select[name=toAdapter]').val();
            let strSvcMotivUseDstcd = $("[name=svcMotivUseDstcd]").val();

            if( "SYNC_ASYN" != strSvcMotivUseDstcd ){
                if( fromAdapterSysCd.substring(1,4) == toAdapterSysCd.substring(1,4) ){
                    alert("INBOUND / OUTBOUND 어댑터가 다른 시스템 어댑터로 설정되어야 합니다.");
                    return;
                }
            }


            return true;
        }

        function makeInterfaceId() {
            let extBizList = $.trim($("select[name=extBizList]").val());
            let opInput1 = $.trim($("#tranKey1").val());
            let opInput2 = $.trim($("#tranKey2").val());
            let opInput3 = $.trim($("#tranKey3").val());

            let infId = '';

            // 인터페이스 id 조립
            infId = extBizList;
            if (opInput1 != '') {
                infId = infId + '_' + opInput1;
            }

            if (opInput2 != '') {
                infId = infId + '_' + opInput2;
            }

            if (opInput3 != '') {
                infId = infId + '_' + opInput3;
            }

            $("input[name='eaiTranName']").val(infId);
            makeEaiSvcName();
        }

        function eaiSvcNameValid(){
            let sourceSystem = $("#sourceSystem").val();
            let targetSystem = $("#targetSystem").val();
            let strIfId = $("input[name='eaiTranName']").val();

            let io = $("select[name='io']").val();
            let splizDmndDstcd = $("select[name='splizDmndDstcd']").val();

            if (sourceSystem.trim() == '' || targetSystem.trim() == '') {
                alert('출발지 혹은 목적지를 입력하여 주십시오');
                return false;
            }

            if (sourceSystem.length != 3) {
                alert('출발지 코드는 3 자리로 입력해 주십시오');
                return false;
            }

            if (targetSystem.length != 3) {
                alert('목적지 코드는 3 자리로 입력해 주십시오');
                return false;
            }

            if( io.trim() == '' ){
                alert('당타발구분 값을 입력하여 주십시오');
                return false;
            }

            if( splizDmndDstcd == '' ){
                alert('전문요청구분 값을 입력하여 주십시오');
                return false;
            }

            if( strIfId == '' ){
                alert('인터페이스ID를 입력하여 주십시오');
                return false;
            }

            let arrIfId = strIfId.split("_");
            if( arrIfId.length != 3 ){
                alert('인터페이스ID 형식을 맞추어 주십시오(출발지 코드(3)_목적지 코드(3)_시퀀스(5))');
                return false;
            }

            if( arrIfId[0].trim() != sourceSystem ){
                alert('인터페이스ID의 출발지 코드(3)와 입력된 출발지 코드(3)가 일치하지 않습니다.');
                return false;
            }

            if( arrIfId[1].trim() != targetSystem ){
                alert('인터페이스ID의 목적지 코드(3)와 입력된 목적지 코드(3)가 일치하지 않습니다.');
                return false;
            }


            //$("input[name=eaiTranName]").val(data.intfId);

            return true;
        }

        $(document).ready(function () {
            var returnUrl = getReturnUrlForReturn();
            var url = '<c:url value="/onl/transaction/extnl/interfaceMan.json" />';
            var key = "${param.eaiSvcName}";
            if (key != "" && key != "null") {
                isDetail = true;
            }
            init(url, key, detail);

            $("#btn_modify").click(function () {
                if ('EAI' == '<%=curDataSourceName%>'){
                    if( !eaiSvcNameValid() ) return;
                }

                if (!isValid()) return;
                //업무추출키 control
                if ($("select[name=fromAdapter] option:selected").attr("std") == "K") {
                    //표준일경우 업무추출키 삭제되어야 됨
                    // $("input[name=bzwkSvcKeyName]").val("");
                } else {
                    //표준이 아닐경우 업무추출키 셋팅되어야 됨
                    // $("input[name=bzwkSvcKeyName]").val($("input[name=eaiTranName]").val());
                }

                let io = $("[name=io]").val();
                let sendRecv = $("[name=splizDmndDstcd]").val();

                if ('FEP' == '<%=curDataSourceName%>') {
                    if ((io == 'I' && sendRecv == 'R') || (io == 'O' && sendRecv == 'S')) {
                        if ($("input[name=bzwkSvcKeyName]").val() == '') {
                            // alert('FEP 당발응답 OR 타발요청에는 업무서비스키가 필요합니다.');
                            alert('FEP 당발응답 OR 타발요청에는 INBOUND 어뎁터가 비표준 어뎁터로 설정되어야 합니다.');
                            return;
                        }
                    }
                }

                var postData = $('#ajaxForm').serializeArray();
                if (isDetail) {
                    postData.push({name: "cmd", value: "UPDATE"});
                    $("input[name=gstatSysAdptrBzwkGroupName]").val($("select[name=fromAdapter]").val());
                    // update일 경우 standardMessageItems 객체를 만들어서 안에 생성해주어야 함(EAI/FEP)
                    if( $(".bzwkSvcKeyName_row").is(":visible") ){
                        let listData = [];
                        // 데이터가 있는 것으로 판단 standardMessageItems 생성
                        $.each( $(".bzwkSvcKeyName_row"), function(i,v){
                            const inputRow = { bzwkSvcKeyName : ''
                                , columnName : ''
                                , columnValue: ''
                            }

                            if( $(v).find("[name=bzwkSvcKeyName]").val() != undefined && $(v).find("[name=bzwkSvcKeyName]").val().trim() !== '' ){
                                inputRow['bzwkSvcKeyName'] = $(v).find("[name=bzwkSvcKeyName]").val();
                                inputRow['columnName'] = "COMMON.API_PATH_NM";
                                inputRow['columnValue'] = $(v).next().find("[name=serviceId]").val();

                                listData.push(inputRow);
                            }
                        });

                        postData.push({name:"stdMsgItems" , value:JSON.stringify(listData)});
                        // 내부표준메시지 저장시 사용
                        postData.push({name:"splizDmndDstcd" , value:$("[name='splizDmndDstcd']").val()});
                    }
                } else {
                    postData.push({name: "cmd", value: "INSERT"});
                }

                // layout 과 transform 중 체크 박스에 check 된 값만 put 처리
                $.each($("input[id^=chk]"), function(i,v){
                    if($(v).prop("checked") == true && $(v).is(":visible") == true){
                        let strName = $(v).parent().find("input[type=text]").prop("id");
                        let strValue = $(v).parent().find("input[type=text]").val();
                        postData.push( {name : strName, value : strValue} );
                    }
                });

                console.log("test");

                $.ajax({
                    type: "POST",
                    url: url,
                    data: postData,
                    success: function (args) {
                        alert("<%= localeMessage.getString("common.saveMsg") %>");
                        goNav(returnUrl);//LIST로 이동
                    },
                    error: function (xhr, status, errorMsg) {
                        alert(JSON.parse(xhr.responseText).errorMsg);
                    },
                    beforeSend: function () {
                        loadingModal.style.display = "flex";
                    },
                    complete: function () {
                        loadingModal.style.display = "none";
                    }
                });
            });

            $("#btn_delete").click(function () {
                var postData = $('#ajaxForm').serializeArray();
                postData.push({name: "cmd", value: "DELETE"});
                $.ajax({
                    type: "POST",
                    url: url,
                    data: postData,
                    success: function (args) {
                        if( args == "matched" ){
                            alert("해당 인터페이스로 등록된 변환 매핑이 있습니다. 확인 후 삭제가 필요합니다.");
                        }
                        alert("삭제 되었습니다.");
                        goNav(returnUrl);//LIST로 이동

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
            });

/*            $("#btn_deployFileDownload").click(function () {

                let url_deployFileDownload = '<c:url value="/deployresource" />' + "/<%=curDataSourceName%>" + "/INTERFACE/" + $("[name=eaiSvcName]").val() + "/download.do";

                console.log(url_deployFileDownload);

                /!* jQuery 1.12.1 버전에서는 responseType 을 blob으로 사용할 수 없어 fetch로 대체하였습니다. 2023. 08. 23. sunwook *!/
                fetch(url_deployFileDownload)
                    .then(response => {
                        const contentDisposition = response.headers.get('Content-Disposition');
                        let filename = 'noname.txt';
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

            });*/

            $("#btn_bzwkSvcKey_auto_generate").click(function () {

                if ($("input[name=eaiTranName]").val() == '') {
                    alert('인터페이스ID를 입력해주세요');
                    return;
                }

                let intfId = $("input[name=eaiTranName]").val();
                $("input[name=bzwkSvcKeyName]").val(intfId.replace(/_/g, ''));

            });

            $("#btn_fepInterfaceID_auto_generate").click(function () {

                let extBizList = $.trim($("select[name=extBizList]").val());
                let opInput1 = $.trim($("#tranKey1").val());
                let opInput2 = $.trim($("#tranKey2").val());
                let opInput3 = $.trim($("#tranKey3").val());

                let infId = '';

                if (extBizList == '') {
                    alert('대외기관코드를 선택해 주십시오');
                    return;
                }

                if (opInput1 == '') {
                    alert("거래키1은 필수 입력사항 입니다.");
                    $("#tranKey1").focus();
                    return;
                }

                if (opInput1 == '' && (opInput2 != '' || opInput3 != '')) {
                    alert("거래키는 순차적으로 입력해 주십시오");
                    $("#tranKey1").focus();
                    return;
                }

                if (opInput2 == '' && opInput3 != '') {
                    alert("거래키는 순차적으로 입력해 주십시오");
                    $("#tranKey2").focus();
                    return;
                }

                makeInterfaceId();

            });

            $("#btn_eaiTranName_auto_generate").click(function () {

                let sourceSystem = $("#sourceSystem").val();
                let targetSystem = $("#targetSystem").val();

                let io = $("select[name='io']").val();
                let splizDmndDstcd = $("select[name='splizDmndDstcd']").val();

                if (sourceSystem.trim() == '' || targetSystem.trim() == '') {
                    alert('출발지 혹은 목적지를 입력하여 주십시오');
                    return;
                }

                if (sourceSystem.length != 3) {
                    alert('출발지 코드는 3 자리로 입력해 주십시오');
                    return;
                }

                if (targetSystem.length != 3) {
                    alert('목적지 코드는 3 자리로 입력해 주십시오');
                    return;
                }

                if( io.trim() == '' ){
                    alert('당타발구분 값을 입력하여 주십시오');
                    return;
                }

                if( splizDmndDstcd == '' ){
                    alert('전문요청구분 값을 입력하여 주십시오');
                    return;
                }


                if( "EAI" == sessionStorage["serviceType"] && splizDmndDstcd == "R" ){
                    let ifId = sourceSystem + "_" + targetSystem;

                    let args = new Object();
                    args['ifId'] = ifId;
                    let urlLayout = '<c:url value="/onl/transaction/extnl/interfaceMan.view" />';
                    urlLayout = urlLayout + "?cmd=IF_POPUP";

                    let result = showModal(urlLayout,args,900,800, function(arg){
                        let args = null;
                        if(arg == null || arg == undefined ) {//chrome
                            args = this.dialogArguments;
                            args.returnValue = this.returnValue;
                        } else {//ie
                            args = arg;
                        }

                        if( !args || !args.returnValue ) return;

                        let result = args.returnValue;

                        if( result ) {
                            $("input[name='eaiTranName']").val(result.key.substring(0,13));
                            $("input[name=eaiTranName]").change();
                            // $("input[name='eaiSvcName']").val($("input[name='eaiTranName']").val() + "R1");
                        }
                    });
                } else {
                    $.ajax({
                        type: "POST",
                        url: url,
                        data: {
                            cmd: 'INITIALIZE_EAITRANNAME',
                            source: sourceSystem,
                            target: targetSystem
                        },
                        success: function (data) {
                            $("input[name=eaiTranName]").val(data.intfId);
                            makeEaiSvcName();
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
            });

            $("#btn_eaiTranName_generate").click(function () {
                if( !eaiSvcNameValid() ){
                    return;
                }
                makeEaiSvcName();
            });

            $("#btn_previous").click(function () {
                goNav(returnUrl);//LIST로 이동
            });

            $("input[name=eaiTranName]").change(function (key) {
                //$("input[name=bzwkSvcKeyName]").val($("input[name=eaiTranName]").val())
                makeEaiSvcName();
                adapterChange();
                checkDirection();
            });

            $("select[name=io]").change(function () {
                makeEaiSvcName();
                adapterChange();
                checkDirection();
            });
            $("select[name=splizDmndDstcd]").change(function () {
                makeEaiSvcName();
                adapterChange();
                $("select[name='fromAdapter']").change();
                checkDirection();

                let strSplizDmndDstcd = $("select[name=splizDmndDstcd]").val();

                if( 'EAI' == '<%=curDataSourceName%>' ){
                    if( "R" == strSplizDmndDstcd ) {
                        // eai 에 한해서 전문요청구분이 응답일 경우 자동생성 버튼을 show 인터페이스 ID 는 삭제한다.
                        // async 응답 거래에 대해서 기존 인터페이스 ID를 매핑시키기 위해 해당 로직 적용
                        $("#btn_eaiTranName_auto_generate").show();
                        $("input[name=eaiTranName]").val('');
                        $("input[name=eaiTranName]").prop("readonly", true);
                    } else {
                        $("#btn_eaiTranName_auto_generate").hide();
                        $("input[name=eaiTranName]").prop("readonly", false);
                    }
                }

            });
            $("select[name=svcMotivUseDstcd]").change(function () {
                adapterChange();
                $("select[name='fromAdapter']").change();
                checkDirection();
            });
            $("select[name=eaiBzwkDstcd]").change(function () {
                adapterChange();
            });
            $("input[name=interfaceId]").blur(function () {
                adapterChange();
            });
            $("input[name=layoutMappingName]").dblclick(function () {
                var layoutName = $(this).val();
                if ($.trim(layoutName) == "") return;

                var args = new Object();

                var url = '<c:url value="/onl/admin/rule/layoutMan.view" />';
                url += "?cmd=DETAILPOPUP";
                url += '&loutName=' + layoutName;
                url += '&pop=true';

                showModal(url, args, 1200, 800);
            });

            $("select[name='fromAdapter']").change(function () {
                let strADPTRMSGPTRNCD = $("select[name=fromAdapter] option:selected").attr("std");

                if (strADPTRMSGPTRNCD != "K") {
                    // $("#extInfo").find("input").prop("disabled", false);
                    // $("#extInfo").find("button").prop("disabled", false);
                    // $("#extInfo").find("button").show();
                    //$("#extInfo").find("button").show();
                    if ('EAI' == '<%=curDataSourceName%>' || 'FEP' == '<%=curDataSourceName%>') {
                        $(".bzwkSvcKeyName_row").show();
                        // $("#btn_bzwkSvcKey_auto_generate")[0].style.display = "none";
                    }
                } else {
                    // $("#extInfo").find("input").prop("disabled", true);
                    // $("#extInfo").find("input").val("");
                    //$("#extInfo").find("button").prop("disabled", true);
                    if ('EAI' == '<%=curDataSourceName%>' || 'FEP' == '<%=curDataSourceName%>') {
                        $(".bzwkSvcKeyName_row").hide();
                    }
                }

                createLayoutField();
            });

            $("select[name=toAdapter]").change(function(){
                createLayoutField();
            });

            $("#allCheck").change(function(){
                let chkVal = $("#allCheck").prop("checked");
                if( chkVal == true ){
                    $("input[id^=chk]").prop("checked", true);
                } else {
                    $("input[id^=chk]").prop("checked", false);
                }
            });

            $("input[name=eaiSvcName]").change(function(){
                $("select[name=svcMotivUseDstcd]").prop("disabled", false);
                $(".newAdapter").show();
            });

            buttonControl(isDetail);
            titleControl(isDetail);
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
    <div class="content_middle">
        <div class="search_wrap">
            <%--<button type="button" class="cssbtn" id="btn_deployFileDownload" level="W" status="DETAIL"><i
                    class="material-icons">file_download</i> <%= localeMessage.getString("button.deployFileDownload") %>
            </button>--%>
            <button type="button" class="cssbtn" id="btn_delete" level="W" status="DETAIL"><i class="material-icons">delete</i> <%= localeMessage.getString("button.delete") %>
            </button>
            <button type="button" class="cssbtn" id="btn_modify" level="W" status="DETAIL,NEW"><i
                    class="material-icons">save</i> <%= localeMessage.getString("button.modify") %>
            </button>
            <button type="button" class="cssbtn" id="btn_previous" level="R" status="DETAIL,NEW"><i
                    class="material-icons">arrow_back</i> <%= localeMessage.getString("button.previous") %>
            </button>
        </div>
        <div class="title"><%=localeMessage.getString("batInterfaceMan.ifId")%>
        </div>

        <table id="grid"></table>
        <div id="pager"></div>

        <!-- detail -->
        <form id="ajaxForm">
            <table class="table_row" cellspacing="0">
                <tr>
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.ifServiceCode")%>
                    </th>
                    <td style="width:80%;"><input type="text" name="eaiSvcName" readonly="readonly"/></td>
                </tr>
                <tr>
                    <th><%=localeMessage.getString("interfaceMan.ifId")%>
                    </th>
                    <td>
                        <input type="text" name="eaiTranName" style=""/>
                        <button type="button" class="cssbtn" id="btn_eaiTranName_generate" style="display:none;"><i class="material-icons">add_circle</i> IF 서비스코드 생성
                        </button>
                    </td>
                </tr>
                <tr>
                    <th style="width:20%;">최종 수정자
                    </th>
                    <td style="width:80%;"><input type="text" name="author" readonly="readonly"/></td>
                </tr>
            </table>

            <div class="table_row_title">[<%=localeMessage.getString("interfaceMan.basicInfo")%>]</div>

            <div id="sourceTargetTable" style="display: none; justify-content: space-between;">
                <table class="table_row" cellspacing="0" style="width: 47%; height: 100%;">
                    <tr>
                        <th style="width:42.55%;">출발지</th>
                        <td><input type="text" id="sourceSystem" name="sourceSystem" maxlength="3"/></td>
                    </tr>
                </table>
                <div style="margin-bottom: 15px; display: grid; align-items: center;">
                    <i class="material-icons">arrow_forward</i>
                </div>
                <table class="table_row" cellspacing="0" style="width: 47%; height: 100%;">
                    <tr>
                        <th style="width:42.55%;">목적지</th>
                        <td>
                            <input type="text" id="targetSystem" name="targetSystem" style="width:calc(100% - 110px);" maxlength="3"/>
                            <%--<input type="text" id="targetSystem" name="targetSystem" style="width:calc(100% - 110px);"
                                   maxlength="3"/>--%>
                            <button type="button" class="cssbtn" id="btn_eaiTranName_auto_generate" style="display:none;"
                                    status="NEW"><i class="material-icons">add_circle</i> 자동생성
                            </button>
                        </td>
                    </tr>
                </table>
            </div>

            <div id="fepSourceTargetTable" style="display: none; justify-content: space-between;">
                <table class="table_row" cellspacing="0" style="width: 25%; height: 100%;">
                    <tr>
                        <th style="width:42.55%;"><%=localeMessage.getString("interfaceMan.extBizDivCd")%>
                        </th>
                        <td>
                            <div class="select-style">
                                <select type="text" name="extBizList">
                                </select>
                            </div>
                        </td>
                    </tr>
                </table>
                <table class="table_row" cellspacing="0" style="width: 25%; height: 100%;">
                    <tr>
                        <th style="width:42.55%;"><%=localeMessage.getString("interfaceMan.tranKey")%>1</th>
                        <td>
                            <input type="text" id="tranKey1" name="tranKey1"/>
                        </td>
                    </tr>
                </table>
                <table class="table_row" cellspacing="0" style="width: 25%; height: 100%;">
                    <tr>
                        <th style="width:42.55%;"><%=localeMessage.getString("interfaceMan.tranKey")%>2</th>
                        <td>
                            <input type="text" id="tranKey2" name="tranKey2"/>
                        </td>
                    </tr>
                </table>
                <table class="table_row" cellspacing="0" style="width: 25%; height: 100%;">
                    <tr>
                        <th style="width:42.55%;"><%=localeMessage.getString("interfaceMan.tranKey")%>3</th>
                        <td>
                            <input type="text" id="tranKey3" name="tranKey3" style="width:calc(100% - 110px);"/>
                            <button type="button" class="cssbtn" id="btn_fepInterfaceID_auto_generate" level="W"
                                    status="NEW"><i class="material-icons">add_circle</i> 자동생성
                            </button>
                        </td>
                    </tr>
                </table>
            </div>

            <table class="table_row" cellspacing="0">
                <tr>
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.eaiBzwkDstcd")%>
                    </th>
                    <td style="width:80%;">
                        <%--<div style="position: relative; width: 100%;">
                            <div class="select-style">
                                <select type="text" name="eaiBzwkDstcd">
                                </select>
                            </div><!-- end.select-style -->
                        </div>--%>
                        <div class="select-style">
                            <select type="text" name="eaiBzwkDstcd">
                            </select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
                <tr>
                    <th><%=localeMessage.getString("interfaceMan.ifDesc")%>
                    </th>
                    <td><input type="text" name="eaiSvcDesc"/></td>
                </tr>
                <tr>
                    <th><%=localeMessage.getString("interfaceMan.io")%>
                    </th>
                    <td>
                        <div class="select-style">
                            <select type="text" name="io">
                            </select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
                <tr>
                    <th><%=localeMessage.getString("interfaceMan.splizDmndDstcd")%>
                    </th>
                    <td>
                        <div class="select-style">
                            <select type="text" name="splizDmndDstcd" style="width:100%">
                            </select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
                <tr style="display:none">
                    <th><%=localeMessage.getString("interfaceMan.stndTelgmWtinExtnlDstcd")%>
                    </th>
                    <td><input type="text" name="stndTelgmWtinExtnlDstcd"/></td>
                </tr>
            </table>

            <div class="table_row_title">[<%=localeMessage.getString("interfaceMan.additionalInfo")%>]</div>

            <table id="extInfo" class="table_row" cellspacing="0">
                <tr id="bzwkSvcKeyName_row" class="bzwkSvcKeyName_row">
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.bzwkSvcKeyName")%>
                    </th>
                    <td style="width:80%;">
                        <input type="text" name="bzwkSvcKeyName" style="width:calc(100% - 110px);"/>
                        <button type="button" class="cssbtn" id="btn_bzwkSvcKey_auto_generate" level="W" status="NEW"><i
                                class="material-icons">add_circle</i> 자동생성
                        </button>
                    </td>
                </tr>
                <tr id="serviceId_row" class="bzwkSvcKeyName_row">
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.serviceId")%>
                    </th>
                    <td style="width:80%;"><input type="text" name="serviceId"/></td>
                </tr>
                <!--<tr> FIXME - 이 값은 실제로는 참조메시지ID(MS02)로 들어가고 있습니다. 2024. 05. 22. 카카오뱅크(카드) 에서는 사용하지 않는 값이라서 주석처리
                    <th>레이아웃매핑</th>
                    <td><input type="hidden" name="layoutMappingName"/></td>
                </tr>-->
                <!-- TEMP for UI Object -->
                <input type="hidden" name="layoutMappingName"/></td>
                <tr>
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.bzwkFldName")%>1</th>
                    <td style="width:80%;"><input type="text" name="bzwkFldName1"></td>
                </tr>
                <tr>
                    <th><%=localeMessage.getString("interfaceMan.bzwkFldName")%>2</th>
                    <td><input type="text" name="bzwkFldName2"></td>
                </tr>
            </table>

            <table class="table_row" id="tblSvcMotivUseDstcd" cellspacing="0">
                <tr>
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.svcMotivUseDstcd")%>
                    </th>
                    <td style="width:80%;">
                        <div class="select-style">
                            <select name="svcMotivUseDstcd" disabled="true"></select>
                        </div>
                    </td>
                </tr>
                <tr class="loadAdapter">
                    <th style="width:20%;"><%=localeMessage.getString("interfaceMan.selectAdapter")%>(INBOUND)</th>
                    <td style="width:80%;">
                        <div class="select-style">
                            <select type="text" name="fromAdapter"></select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
                <tr class="loadAdapter">
                    <th><%=localeMessage.getString("interfaceMan.selectAdapter")%>(OUTBOUND)</th>
                    <td>
                        <div class="select-style">
                            <select name="toAdapter"/></select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
                <tr name="tr_extAdapter" style="display:none" class="loadAdapter">
                    <th><%=localeMessage.getString("interfaceMan.selectAdapter")%>(ASYNC-SYNC)</th>
                    <td>
                        <div class="select-style">
                            <select name="extAdapter"/></select>
                        </div><!-- end.select-style -->
                    </td>
                </tr>
            </table>
            <div class="diagram_wrap newAdapter" style="display:none;">
                <div class="adapter_wrap" style="display: flex; justify-content: center; align-items: center" >
                    <div style="display:flex; justify-content: center; align-items: center; width:40%;" id="startPosition">
                        <table class="table_row" cellspacing="0" id="fromAdapterTag">
                            <tr>
                                <th style="width:20%">어댑터(INBOUND)</th>
                                <td style="width:80%;">
                                    <div class="select-style" style="display: inline-block;">
                                        <select name="fromAdapter"></select>
                                    </div>
                                </td>
                            </tr>
                            <tr name="tr_extAdapter" style="display:none;">
                                <th style="width:20%">어댑터(ASYNC-SYNC)</th>
                                <td style="width:80%;">
                                    <div class="select-style" style="display: inline-block;">
                                        <select name="extAdapter"></select>
                                    </div>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <div id="rightArrow" style="display:flex; justify-content: center; margin-left: 10px; align-items: center; width:20%;">
                        <img style="width:80%; height:5%; object-fit: fill;"src="<c:url value="/img/right_arrow.png"/>"/>
                    </div>
                    <div id="leftArrow" style="display:none; justify-content: center; margin-left: 10px; align-items: center; width:20%;">
                        <img style="width:80%; height:5%; object-fit: fill;"src="<c:url value="/img/left_arrow.png"/>"/>
                    </div>
                    <div style="display:flex; justify-content: center; align-items: center; width:40%;" id="endPosition">
                        <table class="table_row" cellspacing="0" aria-rowspan="2" id="toAdapterTag">
                            <tr>
                                <th style="width:20%">어댑터(OUTBOUND)</th>
                                <td style="width:80%;">
                                    <div class="select-style" style="display: inline-block;">
                                        <select name="toAdapter"></select>
                                    </div>
                                </td>
                            </tr>
                        </table>
                    </div>
                </div><!-- end.adapter_wrap -->
                <div class="title_wrap layout_view" style="display: flex; justify-content: center; align-items: center; ">
                    <div name ="from" class="title_box" style="width:100px;">레이아웃(출발지)</div>
                    <div style="display:inline-block; width:calc(46% - 105px);"></div>
                    <div name ="system" class="title_box" style="width:130px;">변환매핑</div>
                    <div style="display:inline-block; width:calc(46% - 105px);"></div>
                    <div name="to" class="title_box" style="width:100px;">레이아웃(목적지)</div>
                </div>
                <div class="adapter_wrap layout_view" style="display: flex; justify-content: center; align-items: center">
                    <input type="checkbox" id="allCheck" style="display:flex; justify-content: center; align-items: center; margin-right: 10px;" />
                    <div id="leftObj" style="display:flex; justify-content: center; margin-right: 10px; align-items: center; width:35%;">
                        <table id="tableInBound" class="table_row" cellspacing="0">
                            <tr name="layoutView_sync">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkLayoutMappingNameREQSource" style="margin-right: 10px;" checked/>
                                    <input type="text" id="layoutMappingNameREQSource"/>
                                </td>
                            </tr>
                            <tr name="layoutView_async">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkLayoutMappingNameRESSource" style="margin-right: 10px;" checked/>
                                    <input type="text" id="layoutMappingNameRESSource"/>
                                </td>
                            </tr>
                            <tr name="layoutView_async">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkLayoutMappingNameERRSource" style="margin-right: 10px;" />
                                    <input type="text" id="layoutMappingNameERRSource"/>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <div style="display:flex; justify-content: center; margin-left: 10px; margin-right: 10px; align-items: center; width:30%; ">
                        <table class="table_row" cellspacing="0">
                            <tr name="layoutView_sync">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkCnvsnNameREQ" style="margin-right: 10px;" checked/>
                                    <input type="text" id="cnvsnNameREQ"/>
                                </td>
                            </tr>
                            <tr name="layoutView_async">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkCnvsnNameRES" style="margin-right: 10px;" checked/>
                                    <input type="text" id="cnvsnNameRES"/>
                                </td>
                            </tr>
                            <tr name="layoutView_async">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkCnvsnNameERR" style="margin-right: 10px;" />
                                    <input type="text" id="cnvsnNameERR"/>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <div id="rigthObj" style="display:flex; justify-content: center; margin-left: 10px; align-items: center; width:35%;">
                        <table id="tableOutBound" class="table_row" cellspacing="0">
                            <tr name="layoutView_sync">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkLayoutMappingNameREQTarget" style="margin-right: 10px;" checked/>
                                    <input type="text" id="layoutMappingNameREQTarget"/>
                                </td>
                            </tr>
                            <tr name="layoutView_async">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkLayoutMappingNameRESTarget" style="margin-right: 10px;" checked/>
                                    <input type="text" id="layoutMappingNameRESTarget"/>
                                </td>
                            </tr>
                            <tr name="layoutView_async">
                                <td style="display: flex; align-items: center;">
                                    <input type="checkbox" id="chkLayoutMappingNameERRTarget" style="margin-right: 10px;" />
                                    <input type="text" id="layoutMappingNameERRTarget"/>
                                </td>
                            </tr>
                        </table>
                    </div>
                </div>
            <input type="hidden" name="svcHMSEonot"/>
            <%--<input type="hidden" name="svcMotivUseDstcd"/>--%>
            <input type="hidden" name="svcPrcesDsticName"/>
            <input type="hidden" name="flowCtrlRoutName"/>
            <input type="hidden" name="intgraDsticName"/>
            <input type="hidden" name="svcBfClmnLogYn"/>
            <input type="hidden" name="sevrLogLvelNo"/>
            <input type="hidden" name="svcLogLvelNo"/>
            <input type="hidden" name="errEaiSvcName"/>
            <input type="hidden" name="dmndErrChngIdName"/>
            <input type="hidden" name="dmndErrFldName"/>
            <input type="hidden" name="RspnsErrChngIdName"/>
            <input type="hidden" name="RspnsErrFldName"/>
            <input type="hidden" name="eaiSevrDstcd"/>
            <input type="hidden" name="modfiMgtStusDstcd"/>
            <input type="hidden" name="eaiLastAmndYms"/>
            <input type="hidden" name="eaiGroupCoCd"/>
            <input type="hidden" name="tranType"/>
            <input type="hidden" name="gstatSysAdptrBzwkGroupName"/>
        </form>
    </div><!-- end content_middle -->
</div><!-- end right_box -->
<div id="loadingModal" class="loadingModal">
    <div class="spinner"></div>
</div>
</body>
</html>
