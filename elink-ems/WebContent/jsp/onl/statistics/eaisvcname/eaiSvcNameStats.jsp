<%@ page language="java" contentType="text/html; charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/jsp/common/include/localemessage.jsp" %>
<%
    response.setHeader("Pragma", "No-cache");
    response.setHeader("Cache-Control", "no-cache");
    response.setHeader("Expires", "0");
%>
<html>
<head>
    <title>인터페이스별 통합 거래현황</title>
    <meta http-equiv="Content-Type" content="text/html; charset=utf-8">

    <!-- 공통 CSS & Script -->
    <jsp:include page="/jsp/common/include/css.jsp"/>
    <jsp:include page="/jsp/common/include/script.jsp"/>

    <!-- ECharts -->
    <script src="<c:url value='/js/echarts-5.4.3.min.js'/>"></script>

    <!-- custom CSS -->
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/style-statistics.css'/>"/>

    <!-- 통계 로직 -->
    <script src="<c:url value='/js/statsUtils.js'/>"></script>
    <script src="<c:url value='/js/statistics.js'/>"></script>

    <script>
        $(document).ready(function () {
            // ========================================
            // 통계 모듈 설정
            // ========================================
            const statsConfig = {
                type: 'SERVICE',
                codeField: 'EAISVCNAME',
                nameField: 'EAISVCDESC',
                excelName: '인터페이스',
                api: {
                    search: '<c:url value="/onl/statistics/eaisvcname/eaiSvcNameStats.json"/>',
                    excel: '<c:url value="/onl/statistics/eaisvcname/eaiSvcNameStats.excel"/>'
                },
                filters: {
                    serviceTypeSelector: '#serviceType',
                    interface: {
                        selector: '#businessName',
                        textSelector: '#businessNameText',
                        paramName: 'searchCode'
                    }
                }
            };

            const minDate = '<c:out value="${minStatDate}"/>';
            const maxDate = '<c:out value="${maxStatDate}"/>';

            initStatsEngine(statsConfig, {
                minDate: minDate,
                maxDate: maxDate
            });
        });
    </script>
</head>
<body>
<div class="dashboard-wrap">

    <div class="search-section">
        <div class="search-left">
            <div class="search-group">
                <label>인터페이스명:</label>
                <input type="text" id="businessName" class="text-input" placeholder="인터페이스ID를 입력하세요"
                       style="width:220px;">
            </div>

            <div class="search-group">
                <label>기간:</label>

                <div id="calendarInputContainer" style="display:flex; gap:8px; align-items:center;">
                    <div class="date-input-wrapper">
                        <input type="text" id="startMonth" class="text-input">
                    </div>

                    <span class="date-separator">~</span>

                    <div class="date-input-wrapper">
                        <input type="text" id="endMonth" class="text-input">
                    </div>
                </div>

                <button id="searchBtn" class="search-btn">검색</button>
            </div>
        </div>

        <div class="search-right">
            <button id="excelBtn" class="search-btn" style="background:#4c9d1f;">
                엑셀 다운로드
            </button>
        </div>
    </div>

    <div class="summary-cards">
        <div class="card">
            <h3>전송 총건수</h3>
            <div class="value" id="totalCnt">0</div>
        </div>
        <div class="card">
            <h3>오류 총건수</h3>
            <div class="value" id="errCnt">0</div>
        </div>
        <div class="card">
            <h3>응답시간</h3>
            <div class="value" id="rspnsAvgTime">0</div>
            <span style="font-size:12px;color:#666;">ms</span>
        </div>
    </div>

    <div class="zoom-selector">
        <button type="button" class="zoom-btn" data-range="R">10분</button>
        <button type="button" class="zoom-btn" data-range="D">일별</button>
        <button type="button" class="zoom-btn" data-range="M">월별</button>
        <button type="button" class="zoom-btn" data-range="Y">년별</button>
    </div>

    <div class="chart-container">
        <div id="chart1" style="height:380px;"></div>
    </div>

    <div class="grid-title">상세 데이터</div>
    <div class="grid-wrapper">
        <table id="grid"></table>
        <div id="pager"></div>
        <table id="gridLoader" style="display:none;"></table>
    </div>

</div>
</body>
</html>