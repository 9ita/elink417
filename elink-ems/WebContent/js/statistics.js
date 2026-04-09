class StatsEngine {
    /**
     * @param {Object} config - 통계 타입별 설정
     * @example
     * new StatsEngine({
     *   type: 'SERVICE',
     *   codeField: 'EAISVCNAME',
     *   nameField: 'EAISVCDESC',
     *   api: { realtime: '/api/...', daily: '/api/...', ... }
     * })
     */
    constructor(config) {
        this.config = config;

        // 차트/그리드 상태
        this.chartData = [];
        this.gridData = [];
        this.labels = [];
        this.chartLabels = [];
        this.trans = [];
        this.err = [];
        this.rspns = [];

        // 요약
        this.summary = {
            totalCnt: 0,
            errCnt: 0,
            rspnsAvgVal: 0,
            diffRate: 0
        };

        this.currentZoom = "R";
        this.echartsInstance = null;

        // jqGrid 상태
        this._gridReady = false;
        this._lastGridSignature = "";

        // 전역 날짜 범위
        this.globalMinDate = "";
        this.globalMaxDate = "";
        this.dbMinYear = null;
        this.dbMaxYear = null;
    }

    /**
     * 초기화 - JSP에서 호출
     * @param {Object} options
     *   - minDate: DB 최소 날짜 (YYYYMMDD or YYYY)
     *   - maxDate: DB 최대 날짜 (YYYYMMDD or YYYY)
     */
    init(options = {}) {
        this.globalMinDate = options.minDate || "";
        this.globalMaxDate = options.maxDate || "";
        if (!$("#serviceType").val()) {
            $("#serviceType").val("EAI");
        }

        this._initYearCombo();
        this._bindEvents();

        // jqGrid 준비 (데이터 로드는 reloadGrid로만 수행)
        this._initGridLoader();

        // 초기 로드: 10분 모드
        this.currentZoom = "R";
        this._applyDatePickerByZoom("R");
        const now = new Date();
        const start = new Date(now.getTime() - 2 * 60 * 60 * 1000 - 20 * 60 * 1000);
        this.loadRealTimeZoom(start);

        $(".zoom-btn[data-range='R']").addClass("active");
    }

    // PRIVATE: 초기화 관련
    _getServiceType() {
        // config.filters.serviceTypeSelector가 있으면 그 값을 우선 사용
        const sel = this.config?.filters?.serviceTypeSelector || "#serviceType";
        try {
            const v = $(sel).val();
            if (v != null && String(v).trim() !== "") return String(v).trim();
        } catch (e) {}
        return (this.config && this.config.serviceType) ? this.config.serviceType : "EAI";
    }

    _hasNameField() {
        return !!(this.config && this.config.nameField);
    }

    _getExcelName() {
        return (this.config && this.config.excelName) ? String(this.config.excelName) : "인터페이스";
    }

    _getInterfaceParamName() {
        return this.config?.filters?.interface?.paramName || "eaisvcdesc";
    }

    _notify(message, level = "info") {
        const msg = (message == null) ? "" : String(message);

        const handler = this.config?.onMessage;
        if (typeof handler === "function") {
            try {
                handler(msg, level);
                return;
            } catch (e) {
            }
        }

        // optional inline message box
        const $box = $("#statsMessage, .stats-message").first();
        if ($box && $box.length) {
            $box.text(msg).show();
            return;
        }

        // hard errors only
        if (level === "error") {
            try {
                alert(msg);
            } catch (e) {
            }
        }
    }


    _initYearCombo() {
        const startYear = this._extractYear(this.globalMinDate, true);
        const endYear = this._extractYear(this.globalMaxDate, false);

        this.dbMinYear = startYear;
        this.dbMaxYear = endYear;

        const $start = $("#startYearCombo");
        const $end = $("#endYearCombo");

        $start.empty();
        $end.empty();

        $start.append('<option value="">선택</option>');
        $end.append('<option value="">선택</option>');

        for (let y = startYear; y <= endYear; y++) {
            $start.append(`<option value="${y}">${y}</option>`);
            $end.append(`<option value="${y}">${y}</option>`);
        }
    }

    _bindEvents() {
        // Zoom 버튼
        $(".zoom-btn").off('click').on("click", (e) => {
            this._onZoomBtnClick($(e.target));
        });

        // 검색 버튼
        $("#searchBtn").off('click').on("click", () => {
            this._onSearchClick();
        });

        // 엑셀 버튼
        $("#excelBtn").off('click').on("click", () => {
            this._onExcelClick();
        });

        // 캘린더 아이콘 (native input: date/month/datetime-local)
        $(document).off('click.calendar').on('click.calendar', '.calendar-icon-start', () => {
            this._openNativePicker('#startMonth');
        });

        $(document).off('click.calendar').on('click.calendar', '.calendar-icon-end', () => {
            this._openNativePicker('#endMonth');
        });

        // 윈도우 리사이즈
        $(window).off('resize').on("resize", () => {
            if (this.echartsInstance) this.echartsInstance.resize();
        });
    }

    // Zoom 및 검색
    loadRealTimeZoom(start) {
        this.currentZoom = "R";

        const s = (start instanceof Date)
            ? new Date(start.getTime())
            : this._parseDateTimeLocal(start);

        const e = new Date(s.getTime() + 2 * 60 * 60 * 1000);

        s.setSeconds(0, 0);
        e.setSeconds(0, 0);

        s.setMinutes(Math.floor(s.getMinutes() / 10) * 10);
        e.setMinutes(Math.floor(e.getMinutes() / 10) * 10);

        // UI 세팅
        this._setRealtimeInputs(s, e);

        const ifParam = this._getInterfaceParamName();

        const searchStart = this._formatDateTimeLocal(s).replace(/\D/g, "");
        const searchEnd = this._formatDateTimeLocal(e).replace(/\D/g, "");

        const postData = {
            cmd: "LIST",
            searchStart,
            searchEnd,
            serviceType: this._getServiceType(),
            type: "R"
        };

        this._reloadByGrid(postData);
    }


    /**
     * 일별 검색
     */
    runDailySearch(startDateStr, endDateStr) {
        if (!startDateStr || !endDateStr) {
            this._notify("시작일과 종료일을 선택하세요.", "warn");
            return;
        }
        if (startDateStr > endDateStr) {
            this._notify("시작일은 종료일보다 클 수 없습니다.", "warn");
            return;
        }

        this.currentZoom = "D";


        const ifParam = this._getInterfaceParamName();
        const startYmd = startDateStr.replace(/-/g, "");
        const endYmd = endDateStr.replace(/-/g, "");
        const isOverYear = this._isOverOneYear(startDateStr, endDateStr, 'daily');
        const serviceType = this._getServiceType();

        const postData = {
            cmd: 'LIST',
            searchStart: startYmd,
            searchEnd: endYmd,
            serviceType: serviceType,
            type: this.currentZoom,
            _uiStartDate: startDateStr,
            _uiEndDate: endDateStr,
            _uiIsOverYear: isOverYear
        };

        this._reloadByGrid(postData);
    }

    /**
     * 월별 검색
     */
    runMonthlySearch(startYm, endYm) {
        if (!startYm || !endYm) {
            this._notify("시작월과 종료월을 선택하세요.", "warn");
            return;
        }
        if (startYm > endYm) {
            this._notify("시작월은 종료월보다 클 수 없습니다.", "warn");
            return;
        }

        this.currentZoom = "M";


        const ifParam = this._getInterfaceParamName();
        const startYmm = startYm.replace(/-/g, "");
        const endYmm = endYm.replace(/-/g, "");

        const sY = parseInt(startYm.substring(0, 4), 10);
        const eY = parseInt(endYm.substring(0, 4), 10);
        const startM = parseInt(startYm.substring(5, 7), 10);
        const endM = parseInt(endYm.substring(5, 7), 10);
        const isOverYear = this._isOverOneYear(startYm, endYm, 'monthly');
        const serviceType = this._getServiceType();

        const postData = {
            cmd: 'LIST',            searchStart: startYmm,
            searchEnd: endYmm,
            serviceType: serviceType,
            type: this.currentZoom,
            _uiStartM: startM,
            _uiEndM: endM,
            _uiIsOverYear: isOverYear,
            _uiStartY: sY,
            _uiEndY: eY
        };

        this._reloadByGrid(postData);
    }

    /**
     * 년별 검색
     */
    runYearlySearch(startYear, endYear) {
        if (!startYear || !endYear) {
            this._notify("시작년도와 종료년도를 선택하세요.", "warn");
            return;
        }

        const sY = parseInt(startYear, 10);
        const eY = parseInt(endYear, 10);

        if (isNaN(sY) || isNaN(eY)) {
            this._notify("올바른 년도를 선택하세요.", "warn");
            return;
        }

        if (sY > eY) {
            this._notify("시작년도는 종료년도보다 클 수 없습니다.", "warn");
            return;
        }

        this.currentZoom = "Y";

        const ifParam = this._getInterfaceParamName();
        const isOverYear = this._isOverOneYear(String(sY), String(eY), 'yearly');
        const serviceType = this._getServiceType();

        const postData = {
            cmd: 'LIST',            searchStart: String(sY),
            searchEnd: String(eY),
            serviceType: serviceType,
            type: this.currentZoom,
            _uiStartY: sY,
            _uiEndY: eY,
            _uiIsOverYear: isOverYear
        };

        this._reloadByGrid(postData);
    }

    _appendInterfaceFilter(postData) {
        const iface = this.config?.filters?.interface;
        if (!iface) return;

        const selector = iface.selector;
        const paramName = iface.paramName;

        if (!selector || !paramName) return;

        const val = $(selector).val();
        if (val != null && String(val).trim() !== "") {
            postData[paramName] = String(val).trim();
        }
    }

    /**
     * 데이터 변환
     * @returns {{idx:number, kind:"trsmtnoitm"|"errnoitm"|"rspnsavgval"}|null}
     */
    _extractMetricInfo(rawKey) {
        if (!rawKey) return null;
        const key = String(rawKey).toLowerCase().replace(/_/g, "");

        let kind = null;
        if (key.includes("trsmtnoitm")) kind = "trsmtnoitm";
        else if (key.includes("errnoitm")) kind = "errnoitm";
        else if (key.includes("rspnsavgval")) kind = "rspnsavgval";
        else return null;

        const nm = key.match(/(\d+)/);
        if (!nm) return null;

        const idx = parseInt(nm[1], 10);
        if (Number.isNaN(idx)) return null;

        return {idx, kind};
    }

    /**
     * totalSum을 파싱
     *
     * - zoom=D : 숫자=0~23 (시간)
     * - zoom=M : 숫자=1~31 (일)
     * - zoom=Y : 숫자=1~12 (월)
     */
    _parseTotalSumBucketMap(totalSum) {
        const bucketMap = {};
        if (!totalSum) return bucketMap;

        for (const rawKey of Object.keys(totalSum)) {
            const v = totalSum[rawKey];
            if (v == null) continue;

            const info = this._extractMetricInfo(rawKey);
            if (!info) continue;

            const idx = info.idx;
            const kind = info.kind;

            if (!bucketMap[idx]) bucketMap[idx] = {trsmtnoitm: 0, errnoitm: 0, rspnsavgval: 0};
            bucketMap[idx][kind] = StatsUtils.toNumberSafe(v);
        }

        return bucketMap;
    }

    _getFixedBucketListForChart(zoom) {
        if (zoom === "D") return Array.from({length: 24}, (_, i) => i);      // 0~23
        if (zoom === "M") return Array.from({length: 31}, (_, i) => i + 1);  // 1~31
        if (zoom === "Y") return Array.from({length: 12}, (_, i) => i + 1);  // 1~12
        return [];
    }

    /**
     * totalSum -> 차트/요약 생성
     */
    _buildChartFromTotalSum(zoom, totalSum) {
        const buckets = this._getFixedBucketListForChart(zoom);
        const map = this._parseTotalSumBucketMap(totalSum);

        this.chartLabels = buckets.map((n) => String(n));
        this.chartData = buckets.map((n) => {
            const b = map[n] || {trsmtnoitm: 0, errnoitm: 0, rspnsavgval: 0};
            return {x: n, transCnt: b.trsmtnoitm || 0, errCnt: b.errnoitm || 0, rspnsAvgVal: b.rspnsavgval || 0};
        });

        this.summary.totalCnt = this.chartData.reduce((a, b) => a + (b.transCnt || 0), 0);
        this.summary.errCnt = this.chartData.reduce((a, b) => a + (b.errCnt || 0), 0);

        const rspItems = this.chartData.filter(x => (x.rspnsAvgVal || 0) > 0);
        this.summary.rspnsAvgVal = rspItems.length
            ? rspItems.reduce((a, b) => a + b.rspnsAvgVal, 0) / rspItems.length
            : 0;

        this.trans = this.chartData.map(r => r.transCnt || 0);
        this.err = this.chartData.map(r => r.errCnt || 0);
        this.rspns = this.chartData.map(r => r.rspnsAvgVal || 0);
    }

    /**
     * 10분 단위 데이터 처리
     */
    _processRealTimeData(rows) {
        const codeField = this.config.codeField;
        const nameField = this.config.nameField;

        // 10분 단위 버킷 생성 (요청 범위 기반)
        const w = this._getRealtimeWindowFromLastPostData();
        const start = w.start;
        const end = w.end;

        this.labels = [];
        this.chartLabels = [];
        this.chartData = [];
        this.gridData = [];

        const bucketAll = {};
        const svcMap = {};

        let cur = new Date(start);
        while (cur <= end) {
            const label = StatsUtils.normalizeLabel(
                `${String(cur.getHours()).padStart(2, '0')}${String(cur.getMinutes()).padStart(2, '0')}`
            );
            this.labels.push(label);
            bucketAll[label] = {trans: 0, err: 0, rspnSum: 0, rspnW: 0};
            cur.setMinutes(cur.getMinutes() + 10);
        }

        const arr = Array.isArray(rows) ? rows : [];
        const first = arr.length ? (arr[0] || {}) : {};
        const isPivot = Object.keys(first).some(k => /^(TRSMTNOITM|ERRNOITM|SPNSAVGVAL)_\d{4}$/i.test(k));

        // 데이터 집계
        arr.forEach((r) => {
            const code = r[codeField] || "";
            if (!code) return;

            const name = (nameField && r[nameField]) ? r[nameField] : code;
            if (!svcMap[code]) svcMap[code] = {name: name, byLabel: {}};

            if (isPivot) {
                this.labels.forEach((label) => {
                    const hhmm = String(label).replace(/\D/g, "").padStart(4, "0");

                    const tVal = StatsUtils.toNumberSafe(r[`TRSMTNOITM_${hhmm}`]);
                    const eVal = StatsUtils.toNumberSafe(r[`ERRNOITM_${hhmm}`]);
                    const rVal = StatsUtils.toNumberSafe(r[`SPNSAVGVAL_${hhmm}`]);

                    bucketAll[label].trans += tVal;
                    bucketAll[label].err += eVal;
                    if (rVal > 0 && tVal > 0) {
                        bucketAll[label].rspnSum += (rVal * tVal);
                        bucketAll[label].rspnW += tVal;
                    }

                    svcMap[code].byLabel[label] = {trans: tVal, err: eVal};
                });
                return;
            }

            const rawLabel = r.TIME_LABEL || r.time_label || r.TENSEC || r.tensec || "";
            const label = StatsUtils.normalizeLabel(rawLabel);
            if (!label || !bucketAll[label]) return;

            const tVal = StatsUtils.toNumberSafe(r.smtrsmtnoitm || r.COUNTALL || r.TRANS_CNT);
            const eVal = StatsUtils.toNumberSafe(r.smerrnoitm || r.COUNTERR || r.ERR_CNT);
            const rVal = StatsUtils.toNumberSafe(r.smspnsavgval || r.RSPNS_AVG);

            bucketAll[label].trans += tVal;
            bucketAll[label].err += eVal;
            if (rVal > 0) {
                bucketAll[label].rspnSum += rVal;
                bucketAll[label].rspnW += 1;
            }

            if (!svcMap[code].byLabel[label]) {
                svcMap[code].byLabel[label] = {trans: 0, err: 0};
            }
            svcMap[code].byLabel[label].trans += tVal;
            svcMap[code].byLabel[label].err += eVal;
        });

        // 차트 데이터 생성
        this.labels.forEach((label) => {
            const b = bucketAll[label];
            const avgRsp = b.rspnW > 0 ? (b.rspnSum / b.rspnW) : 0;
            this.chartData.push({
                label: label,
                transCnt: b.trans,
                errCnt: b.err,
                rspnsAvgVal: avgRsp
            });
        });

        // 요약 업데이트
        this.summary.totalCnt = this.chartData.reduce((a, b) => a + b.transCnt, 0);
        this.summary.errCnt = this.chartData.reduce((a, b) => a + b.errCnt, 0);
        const rspItems = this.chartData.filter(x => x.rspnsAvgVal > 0);
        this.summary.rspnsAvgVal = rspItems.length
            ? rspItems.reduce((a, b) => a + b.rspnsAvgVal, 0) / rspItems.length
            : 0;

        // 그리드 데이터
        this.gridData = [];
        let recid = 1;
        Object.keys(svcMap).forEach((code) => {
            const svc = svcMap[code];
            const rowData = { recid: recid++, code: code };
            if (this._hasNameField()) rowData.name = svc.name;
            this.labels.forEach((label, idx) => {
                const cell = svc.byLabel[label] || {trans: 0, err: 0};
                rowData[`6s${idx}t`] = cell.trans;
                rowData[`6s${idx}e`] = cell.err;
            });
            this.gridData.push(rowData);
        });

        this.chartLabels = this.labels.slice();
        this.trans = this.chartData.map(r => r.transCnt || 0);
        this.err = this.chartData.map(r => r.errCnt || 0);
        this.rspns = this.chartData.map(r => r.rspnsAvgVal || 0);
    }

    /**
     * rows -> 그리드
     */
    _getRowMetric(row, idx, unit, metric) {
        if (!row) return 0;

        // row별 metricMap 생성
        if (!row.___metricMap) {
            const metricMap = {trsmtnoitm: {}, errnoitm: {}, rspnsavgval: {}};

            Object.keys(row).forEach((rawKey) => {
                const v = row[rawKey];
                if (v == null) return;

                const info = this._extractMetricInfo(rawKey);
                if (!info) return;

                metricMap[info.kind][info.idx] = StatsUtils.toNumberSafe(v);
            });

            try {
                Object.defineProperty(row, "___metricMap", {value: metricMap, enumerable: false});
            } catch (e) {
                row.___metricMap = metricMap;
            }
        }

        const map = row.___metricMap && row.___metricMap[metric];
        return map && map[idx] != null ? StatsUtils.toNumberSafe(map[idx]) : 0;
    }

    /**
     * 기간(일/월/년) 데이터 처리
     * - 차트/요약: totalSum 기준
     * - 그리드: rows 기준
     */
    _processPeriodData(zoom, rows, totalSum) {
        // 1) 차트는 totalSum만 사용
        this._buildChartFromTotalSum(zoom, totalSum);

        // 2) 그리드는 zoom에 따라 고정 X축(컬럼) 구성
        const specByZoom = {
            D: {count: 24, start: 0, prefix: "d", unit: "hh"},  // 0~23
            M: {count: 31, start: 1, prefix: "m", unit: "dd"},  // 1~31
            Y: {count: 12, start: 1, prefix: "y", unit: "mm"}   // 1~12
        };
        const spec = specByZoom[zoom];
        if (!spec) {
            this.labels = [];
            this.gridData = [];
            return;
        }

        this.labels = Array.from({length: spec.count}, (_, i) => String(spec.start + i));

        const codeField = this.config.codeField;
        const nameField = this.config.nameField;

        const svcMap = {};
        rows.forEach((r) => {
            const code = r[codeField] || "";
            if (!code) return;
            const name = r[nameField] || code;

            if (!svcMap[code]) svcMap[code] = {name: name, values: {}};

            for (let i = 0; i < spec.count; i++) {
                const idx = spec.start + i;
                const tVal = this._getRowMetric(r, idx, spec.unit, "trsmtnoitm");
                const eVal = this._getRowMetric(r, idx, spec.unit, "errnoitm");
                svcMap[code].values[idx] = {trans: tVal, err: eVal};
            }
        });

        this.gridData = [];
        let recid = 1;
        Object.keys(svcMap).forEach((code) => {
            const svc = svcMap[code];
            const rowData = { recid: recid++, code };
            if (this._hasNameField()) rowData.name = svc.name;

            for (let i = 0; i < spec.count; i++) {
                const idx = spec.start + i;
                const cell = svc.values[idx] || {trans: 0, err: 0};
                rowData[`${spec.prefix}${idx}t`] = cell.trans;
                rowData[`${spec.prefix}${idx}e`] = cell.err;
            }

            this.gridData.push(rowData);
        });
    }

    // UI 렌더링
    _updateUI() {
        $("#totalCnt").text(this.summary.totalCnt.toLocaleString());
        $("#errCnt").text(this.summary.errCnt.toLocaleString());
        $("#rspnsAvgTime").text(this.summary.rspnsAvgVal.toFixed(3));

        this.trans = this.chartData.map(r => r.transCnt || 0);
        this.err = this.chartData.map(r => r.errCnt || 0);
        this.rspns = this.chartData.map(r => r.rspnsAvgVal || 0);
    }

    // 차트
    _drawChart() {
        if (!this.echartsInstance) {
            this.echartsInstance = echarts.init(document.getElementById("chart1"));
        }

        if (!this.labels || !this.labels.length) {
            this.labels = ["데이터없음"];
            this.trans = [0];
            this.err = [0];
            this.rspns = [0];
        }

        const safeArr = (arr) =>
            Array.isArray(arr) ? arr.map(v => Number(v) || 0) : [];

        const t = safeArr(this.trans);
        const e = safeArr(this.err);
        const r = safeArr(this.rspns);

        const maxCnt = Math.max(
            t.length ? Math.max(...t) : 0,
            e.length ? Math.max(...e) : 0
        );

        const maxRspns = r.length ? Math.max(...r) : 0;

        const splitCnt = 5;

        const fixedMaxCnt = this._niceMax(maxCnt || 1);
        const fixedMaxRspns = this._niceMax(maxRspns || 1);

        const intervalCnt = Math.ceil(fixedMaxCnt / splitCnt);
        const intervalRspns = Math.ceil(fixedMaxRspns / splitCnt);

        this.echartsInstance.clear();
        this.echartsInstance.setOption({
            tooltip: {
                trigger: 'axis',
                axisPointer: {type: 'shadow'},
                formatter: (params) => {
                    let label = params[0].name;

                    if (this.currentZoom === "R") label += "분";
                    else if (this.currentZoom === "D") label += "시";
                    else if (this.currentZoom === "M") label += "일";
                    else if (this.currentZoom === "Y") label += "월";

                    let html = label + '<br>';
                    if (params[0]) html += params[0].seriesName + ': ' + params[0].value + '<br>';
                    if (params[1]) html += params[1].seriesName + ': ' + params[1].value + '<br>';
                    if (params[2] && params[2].value > 0) {
                        html += params[2].seriesName + ': ' +
                            Number(params[2].value).toFixed(3) + '<br>';
                    }
                    return html;
                }
            },

            legend: {
                data: ['전송', '오류', '응답시간(ms)'],
                top: 20,
                right: 100
            },

            grid: {left: 80, right: 60, top: 60, bottom: 50},

            xAxis: {
                type: 'category',
                data: (this.chartLabels && this.chartLabels.length ? this.chartLabels : this.labels),
                axisLabel: {fontSize: 12, rotate: 45}
            },

            yAxis: [
                {
                    type: 'value',
                    name: '건수',
                    min: 0,
                    max: intervalCnt * splitCnt,
                    interval: intervalCnt,
                    splitNumber: splitCnt,
                    alignTicks: true,
                    position: 'left'
                },
                {
                    type: 'value',
                    name: '응답시간(ms)',
                    min: 0,
                    max: intervalRspns * splitCnt,
                    interval: intervalRspns,
                    splitNumber: splitCnt,
                    alignTicks: true,
                    position: 'right'
                }
            ],

            series: [
                {name: '전송', type: 'bar', data: t, itemStyle: {color: '#3b8ef3'}},
                {name: '오류', type: 'bar', data: e, itemStyle: {color: '#e74c3c'}},
                {
                    name: '응답시간(ms)',
                    type: 'line',
                    yAxisIndex: 1,
                    data: r,
                    itemStyle: {color: '#27ae60'}
                }
            ]
        }, {notMerge: false, lazyUpdate: true}, {notMerge: true, lazyUpdate: false});
        this.echartsInstance.resize();

        const originalTrans = this.trans.slice();
        const originalErrs = this.err.slice();
        const originalRspns = this.rspns.slice();

        const applyOpacity = (index) => {
            if (!originalTrans.length) return;

            const t = [];
            const e = [];
            const r = [];

            for (let i = 0; i < originalTrans.length; i++) {
                const opacity = (index == null || i === index) ? 1 : 0.15;

                t.push({value: originalTrans[i], itemStyle: {opacity}});
                e.push({value: originalErrs[i], itemStyle: {opacity}});
                r.push({value: originalRspns[i], itemStyle: {opacity}});
            }

            const lineOpacity = (index == null) ? 1 : 0.15;

            this.echartsInstance.setOption({
                series: [
                    {data: t},
                    {data: e},
                    {data: r, lineStyle: {opacity: lineOpacity}}
                ]
            });
        };
    }

    // 그리드
    _redrawGrid() {
        const dataForGrid = (Array.isArray(this.gridData) ? this.gridData : []);

        $(".grid-wrapper").show();
        $("#grid").show();
        $("#pager").show();

        // 이미 그리드가 있으면 재생성 (동적 컬럼 때문에 unload가 안전)
        if ($.fn.jqGrid && $("#grid")[0] && $("#grid")[0].grid) {
            try {
                $("#grid").jqGrid("destroyFrozenColumns");
            } catch (e) {
            }
            $.jgrid.gridUnload("#grid");
        }

        const excelName = this._getExcelName();
        const hasName = this._hasNameField();

        const colNames = hasName ? [`${excelName}ID`, `${excelName}명`] : [`${excelName}ID`];
        const colModel = [
            {name: 'code', index: 'code', align: 'center', width: 130, sortable: false, frozen: true}
        ];
        if (hasName) {
            colModel.push({name: 'name', index: 'name', align: 'left', width: 220, sortable: false, frozen: true});
        }

        const groupHeaders = [];
        this.labels.forEach((l, i) => {
            const cleanLabel = String(l).replace(/^0+/, '') || '0';
            const p = (this.currentZoom === "R") ? `6s${i}` :
                (this.currentZoom === "D") ? `d${l}` :
                    (this.currentZoom === "M") ? `m${l}` :
                        (this.currentZoom === "all") ? `a${i}` : `y${l}`;

            colNames.push('전송');
            colNames.push('오류');
            colModel.push({
                name: p + 't',
                index: p + 't',
                align: 'right',
                width: 60,
                sortable: false,
                formatter: 'integer',
                formatoptions: {thousandsSeparator: ','}
            });
            colModel.push({
                name: p + 'e',
                index: p + 'e',
                align: 'right',
                width: 60,
                sortable: false,
                formatter: 'integer',
                formatoptions: {thousandsSeparator: ','}
            });

            groupHeaders.push({startColumnName: p + 't', numberOfColumns: 2, titleText: cleanLabel});
        });

        $("#grid").jqGrid({
            datatype: 'local',
            data: dataForGrid,
            colNames: colNames,
            colModel: colModel,
            height: 'auto',
            autowidth: true,
            shrinkToFit: false,
            rowNum: 20,
            viewrecords: true,
            gridview: true,
            rownumbers: true,
            pager: '#pager',
            footerrow: true,
            userDataOnFooter: false,
            emptyrecords: '',
            loadComplete: () => {
            }
        });

        if (groupHeaders.length > 0) {
            $("#grid").jqGrid('setGroupHeaders', {
                useColSpanStyle: true,
                groupHeaders: groupHeaders
            });
        }

        // Frozen 컬럼 적용
        try {
            $("#grid").jqGrid('setFrozenColumns');
        } catch (e) {
        }

        // 합계행, Frozen 동기화
        const footer = (this._lastTotalSum)
            ? this._buildFooterDataFromTotalSum(this._lastTotalSum)
            : this._buildZeroFooterData();
        this._applyFooterAndSyncFrozen(footer);
    }


    /**
     * totalSum -> footer
     */
    _buildFooterDataFromTotalSum(totalSum) {
        const footer = this._buildZeroFooterData(); // 기본 0 세팅
        if (!totalSum) return footer;

        const zoom = this.currentZoom;
        const prefix = (zoom === "D") ? "d" : (zoom === "M") ? "m" : (zoom === "Y") ? "y" : null;

        footer.code = this._hasNameField() ? "" : "합계";
        if (this._hasNameField()) footer.name = "합계";

        if (zoom === "R") {
            (this.labels || []).forEach((l, i) => {
                const hhmm = String(l).replace(/[^0-9]/g, "").padStart(4, "0");
                const tKey = `TRSMTNOITM_${hhmm}_SUM`;
                const eKey = `ERRNOITM_${hhmm}_SUM`;
                const tKey2 = `TRSMTNOITM_${hhmm}`;
                const eKey2 = `ERRNOITM_${hhmm}`;

                footer[`6s${i}t`] = StatsUtils.toNumberSafe(totalSum[tKey] != null ? totalSum[tKey] : totalSum[tKey2]);
                footer[`6s${i}e`] = StatsUtils.toNumberSafe(totalSum[eKey] != null ? totalSum[eKey] : totalSum[eKey2]);
            });

            return footer;
        }

        if (!prefix) return footer;

        const bucketMap = this._parseTotalSumBucketMap(totalSum);

        // labels - D:0~23, M:1~31, Y:1~12 형태
        (this.labels || []).forEach((l) => {
            const n = parseInt(l, 10);
            if (Number.isNaN(n)) return;

            const b = bucketMap[n] || {trsmtnoitm: 0, errnoitm: 0};
            footer[`${prefix}${n}t`] = StatsUtils.toNumberSafe(b.trsmtnoitm || 0);
            footer[`${prefix}${n}e`] = StatsUtils.toNumberSafe(b.errnoitm || 0);
        });

        return footer;
    }


    /**
     * 그리드 공통 로직
     * footerData 적용 + frozen footer 동기화
     */
    _applyFooterAndSyncFrozen(footer) {
        $("#grid").jqGrid('footerData', 'set', footer);
        $("#grid").jqGrid('destroyFrozenColumns');
        $("#grid").jqGrid('setFrozenColumns');

        this._fixFooterRownumbersCell();
    }

    // rownumbers footer 셀에 0이 찍히는 현상 제거
    _fixFooterRownumbersCell() {
        const $gview = $("#gview_grid");
        if ($gview.length === 0) return;

        // 일반 footer
        $gview
            .find(".ui-jqgrid-sdiv .ui-jqgrid-ftable tr.footrow td:first")
            .html("&nbsp;");

        // frozen footer
        $gview
            .find(".frozen-div .ui-jqgrid-sdiv .ui-jqgrid-ftable tr.footrow td:first")
            .html("&nbsp;");
    }

    /**
     * 기본 footer object 생성
     */
    _buildZeroFooterData() {
        const footer = { code: this._hasNameField() ? '' : '합계' };
        if (this._hasNameField()) footer.name = '합계';

        this.labels.forEach((l, i) => {
            const p = (this.currentZoom === "R") ? `6s${i}` :
                (this.currentZoom === "D") ? `d${l}` :
                    (this.currentZoom === "M") ? `m${l}` :
                        (this.currentZoom === "all") ? `a${i}` : `y${l}`;

            footer[p + 't'] = 0;
            footer[p + 'e'] = 0;
        });

        return footer;
    }


    // 이벤트 핸들러
    _onZoomBtnClick(btn) {
        $(".zoom-btn").removeClass("active");
        btn.addClass("active");
        const zoom = btn.data("range");
        this.currentZoom = zoom;
        this._applyDatePickerByZoom(zoom);

        const now = new Date();
        const y = now.getFullYear();
        const m = String(now.getMonth() + 1).padStart(2, '0');

        if (zoom === "R") {
            const start = new Date(now.getTime() - 2 * 60 * 60 * 1000 - 20 * 60 * 1000);
            this.loadRealTimeZoom(start);
        } else if (zoom === "D") {
            const first = `${y}-${m}-01`;
            const lastDay = new Date(y, now.getMonth() + 1, 0).getDate();
            const last = `${y}-${m}-${String(lastDay).padStart(2, '0')}`;
            $("#startMonth").val(first);
            $("#endMonth").val(last);
            this.runDailySearch(first, last);
        } else if (zoom === "M") {
            const startYm = `${y}-01`;
            const endYm = `${y}-12`;
            $("#startMonth").val(startYm);
            $("#endMonth").val(endYm);
            this.runMonthlySearch(startYm, endYm);
        } else if (zoom === "Y") {
            const now = new Date();
            let maxYear = now.getFullYear();
            let minYear = maxYear - 4;

            if (this.dbMinYear && minYear < this.dbMinYear) minYear = this.dbMinYear;
            if (this.dbMaxYear && maxYear > this.dbMaxYear) maxYear = this.dbMaxYear;

            $("#startMonth").val(String(minYear));
            $("#endMonth").val(String(maxYear));

            this.runYearlySearch(String(minYear), String(maxYear));
        }
    }

    _onSearchClick() {
        const zoom = this.currentZoom;
        const d1 = $("#startMonth").val();
        const d2 = $("#endMonth").val();

        if (!d1 || !d2) {
            this._notify("정확한 기간을 선택하세요.", "warn");
            return;
        }

        if (zoom === "D") {
            this.runDailySearch(d1, d2);
        } else if (zoom === "M") {
            this.runMonthlySearch(d1, d2);
        } else if (zoom === "Y") {
            this.runYearlySearch(d1, d2);
        } else if (zoom === "R") {
            this.loadRealTimeZoom(d1);
        } else {
            this._notify("지원하지 않는 조회 유형입니다.", "warn");
        }
    }

    _openNativePicker(selector) {
        const el = document.querySelector(selector);
        if (!el) return;
        // Chrome 등 지원: showPicker()
        try {
            if (typeof el.showPicker === "function") {
                el.showPicker();
                return;
            }
        } catch (e) {
        }
        // fallback
        try {
            el.focus();
        } catch (e) {
        }
        try {
            el.click();
        } catch (e) {
        }
    }

    _parseDateTimeLocal(v) {
        if (!v) return null;
        const s = String(v).trim();
        // "YYYY-MM-DDTHH:MM" or "YYYY-MM-DDTHH"
        const m = s.match(/^(\d{4})-(\d{2})-(\d{2})T(\d{2})(?::(\d{2}))?$/);
        if (!m) return null;
        const y = parseInt(m[1], 10);
        const mo = parseInt(m[2], 10) - 1;
        const d = parseInt(m[3], 10);
        const h = parseInt(m[4], 10);
        const mi = m[5] ? parseInt(m[5], 10) : 0;
        const dt = new Date(y, mo, d, h, mi, 0, 0);
        return Number.isNaN(dt.getTime()) ? null : dt;
    }

    _formatDateTimeLocal(date) {
        const pad2 = (n) => String(n).padStart(2, "0");
        return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}T${pad2(date.getHours())}:${pad2(date.getMinutes())}`;
    }

    _setRealtimeInputs(start, end) {
        const $start = $("#startMonth");
        const $end = $("#endMonth");

        if (this.currentZoom !== "R") return;

        $start.val(this._formatDateTimeLocal(start));
        $end.val(this._formatDateTimeLocal(end));
    }

    _syncRealtimeEnd() {
        if (this.currentZoom !== "R") return;

        const start = this._parseDateTimeLocal($("#startMonth").val());
        if (!start) return;

        const end = new Date(start.getTime() + 2 * 60 * 60 * 1000);

        // 시 단위 정규화 (분/초 제거)
        start.setMinutes(0, 0, 0);
        end.setMinutes(0, 0, 0);
        $("#endMonth").val(this._formatDateTimeLocal(end));
    }

    _getRealtimeWindowFromLastPostData() {
        const now = new Date();
        const endDefault = new Date(now.getTime() - 20 * 60 * 1000);
        endDefault.setMinutes(0, 0, 0);
        const startDefault = new Date(endDefault.getTime() - 2 * 60 * 60 * 1000);

        const p = this._lastPostData || {};
        if (!p.searchStart || !p.searchEnd) {
            return {start: startDefault, end: endDefault};
        }

        const parseYmdHm = (v) => {
            const s = String(v).replace(/[^0-9]/g, "");
            if (s.length !== 12) return null; // YYYYMMDDHHmm
            const y = parseInt(s.substring(0, 4), 10);
            const mo = parseInt(s.substring(4, 6), 10) - 1;
            const d = parseInt(s.substring(6, 8), 10);
            const h = parseInt(s.substring(8, 10), 10);
            const mi = parseInt(s.substring(10, 12), 10);
            const dt = new Date(y, mo, d, h, mi, 0, 0);
            return Number.isNaN(dt.getTime()) ? null : dt;
        };

        const start = parseYmdHm(p.searchStart);
        const end = parseYmdHm(p.searchEnd);

        if (!start || !end) {
            return {start: startDefault, end: endDefault};
        }
        return {start, end};
    }

    _forceHourOnlyValue($input) {
        const dt = this._parseDateTimeLocal($input.val());
        if (!dt) return;

        const m = dt.getMinutes();

        // 10분 단위로 반올림
        const rounded = Math.round(m / 10) * 10;

        if (rounded === 60) {
            dt.setHours(dt.getHours() + 1);
            dt.setMinutes(0, 0, 0);
        } else {
            dt.setMinutes(rounded, 0, 0);
        }

        $input.val(this._formatDateTimeLocal(dt));
    }

    _applyDatePickerByZoom(zoom) {
        $(".zoom-selector").show();

        const $start = $("#startMonth");
        const $end = $("#endMonth");

        const setType = ($el, type) => {
            $el.attr("type", type);
        };

        // 이벤트 중복 방지
        $start.off(".realtime");
        $end.off(".realtime");

        if (zoom === "R") {
            $("#calendarInputContainer").show();
            $("#yearComboContainer").hide();

            setType($start, "datetime-local");
            setType($end, "datetime-local");

            $start.addClass('datetime');
            $end.addClass('datetime');
            $start.attr("step", "3600").prop("readonly", false);
            $end.attr("step", "3600").prop("readonly", true);

            // start 변경 시 end 자동 계산
            $start.off("change.realtime input.realtime")
                .on("change.realtime input.realtime", () => {
                    this._forceHourOnlyValue($start);
                    this._syncRealtimeEnd();
                });
            return;
        }

        if (zoom === "D") {
            $("#calendarInputContainer").show();
            $("#yearComboContainer").hide();

            setType($start, "date");
            setType($end, "date");

            $start.attr("step", "1").prop("readonly", false);
            $end.attr("step", "1").prop("readonly", true);
            $start.prop("readonly", false);
            $end.prop("readonly", false);
            return;
        }

        if (zoom === "M") {
            $("#calendarInputContainer").show();
            $("#yearComboContainer").hide();

            setType($start, "month");
            setType($end, "month");

            $start.attr("step", '1').prop("readonly", false);
            $end.attr("step", "1").prop("readonly", true);
            $start.prop("readonly", false);
            $end.prop("readonly", false);
            return;
        }

        if (zoom === "Y") {
            $("#calendarInputContainer").show();
            $("#yearComboContainer").hide();

            setType($start, "number");
            setType($end, "number");

            const minY = this.dbMinYear || (new Date().getFullYear() - 5);
            const maxY = this.dbMaxYear || (new Date().getFullYear());

            $start.attr({min: String(minY), max: String(maxY), step: "1", placeholder: "YYYY"}).prop("readonly", false);
            $end.attr({min: String(minY), max: String(maxY), step: "1", placeholder: "YYYY"}).prop("readonly", false);
            return;
        }

        // fallback: 날짜 range
        $("#calendarInputContainer").show();
        $("#yearComboContainer").hide();

        setType($start, "date");
        setType($end, "date");

        $start.prop("readonly", false);
        $end.prop("readonly", false);
    }

    _isOverOneYear(startDate, endDate, type) {
        if (type === 'daily') {
            const startYear = parseInt(startDate.substring(0, 4));
            const startMonth = parseInt(startDate.substring(5, 7));
            const endYear = parseInt(endDate.substring(0, 4));
            const endMonth = parseInt(endDate.substring(5, 7));
            return startYear !== endYear || startMonth !== endMonth;
        } else if (type === 'monthly') {
            const startYear = parseInt(startDate.substring(0, 4));
            const endYear = parseInt(endDate.substring(0, 4));

            return startYear !== endYear;
        } else if (type === 'yearly') {
            const startYear = parseInt(startDate);
            const endYear = parseInt(endDate);

            return (endYear - startYear) >= 1;
        }

        return false;
    }

    _extractYear(dateStr, isStart) {
        if (!dateStr || dateStr.length < 4) {
            const now = new Date();
            return isStart ? now.getFullYear() - 5 : now.getFullYear();
        }
        if (dateStr.length === 4) {
            const y = parseInt(dateStr, 10);
            return isStart ? y : y;
        }

        const y = parseInt(dateStr.substring(0, 4), 10);
        return y;
    }

    _niceMax(v) {
        if (!v || v <= 0) return 10;
        const exp = Math.pow(10, Math.floor(Math.log10(v)));
        return Math.ceil(v / exp) * exp;
    }

    /**
     * gridLoader
     */
    _initGridLoader() {
        if (!$.fn.jqGrid) {
            return;
        }

        if ($('#gridLoader').length === 0) {
            $('body').append('<table id="gridLoader" style="display:none;"></table>');
        }

        // 이미 초기화돼 있으면 스킵
        if ($('#gridLoader')[0] && $('#gridLoader')[0].grid) {
            this._gridReady = true;
            return;
        }

        $('#gridLoader').jqGrid({
            datatype: 'local',
            colNames: ['_'],
            colModel: [{name: '_', index: '_', hidden: true}],
            rowNum: 1,
            height: 1,
            jsonReader: {
                repeatitems: false,
                root: 'rows'
            },
            mtype: 'POST',
            ajaxGridOptions: {
                xhrFields: {withCredentials: true}
            },
            loadComplete: (res) => {
                this._onLoaderData(res);
            },
            loadError: (jqXHR, textStatus, errorThrown) => {
                if (jqXHR.status === 401) {
                    this._notify("인증이 만료되었습니다. 다시 로그인 후 시도해 주세요.", "error");
                } else {
                    this._notify("조회 중 오류가 발생했습니다: " + jqXHR.status, "error");
                }
            }
        });

        this._gridReady = true;
    }

    /**
     * reloadGrid
     */
    _reloadByGrid(postData) {
        if (!this._gridReady) this._initGridLoader();
        if (!this._gridReady) return;

        this._lastPostData = postData || {};

        this._appendInterfaceFilter(this._lastPostData);

        const sendData = {};
        Object.keys(this._lastPostData).forEach((k) => {
            if (k.startsWith('_ui')) return;
            sendData[k] = this._lastPostData[k];
        });

        $('#gridLoader')
            .jqGrid('setGridParam', {
                datatype: 'json',
                url: this.config.api.search,
                postData: sendData,
                page: 1
            })
            .trigger('reloadGrid');
    }

    _onLoaderData(res) {
        const rows = (res && res.rows) ? res.rows : [];
        const totalSum = (res && res.totalSum) ? res.totalSum : null;
        this._lastTotalSum = totalSum;

        if (this.currentZoom === 'R') {
            this._processRealTimeData(rows);
        } else if (this.currentZoom === 'D') {
            this._processPeriodData('D', rows, totalSum);
        } else if (this.currentZoom === 'M') {
            this._processPeriodData('M', rows, totalSum);
        } else if (this.currentZoom === 'Y') {
            this._processPeriodData('Y', rows, totalSum);
        } else {
            // fallback
            this._processRealTimeData(rows);
        }

        this._updateUI();
        this._redrawGrid();
        this._drawChart();
    }

    /**
     * excel submit
     */
    _onExcelClick() {
        const url_excel = this.config?.api?.excel;

        const gridData = Array.isArray(this.gridData)
            ? this.gridData.map(r => {
                const copy = Object.assign({}, r);
                delete copy.recid;
                return copy;
            })
            : [];

        const columns = this._buildExcelColumnsByZoom();
        let fileName = ""

        if (this.currentZoom === "R") fileName = "10분";
        else if (this.currentZoom === "D") fileName = "일별";
        else if (this.currentZoom === "M") fileName = "월별";
        else if (this.currentZoom === "Y") fileName = "연별";
        fileName = this._getExcelName() + '_' + fileName + '_거래_통계';

        this._submitExcel(url_excel, gridData, columns, fileName);
    }

    /**
     * 엑셀 submit
     */
    _submitExcel(url_excel, gridData, columns, fileName) {
        const postData = [];
        postData.push({ name: "cmd", value: "LIST_GRID_TO_EXCEL" });
        if (fileName) postData.push({ name: "fileName", value: fileName });

        postData.push({ name: "gridData", value: JSON.stringify(gridData || []) });

        const headers = [];
        const headerTitles = [];
        (columns || []).forEach((col) => {
            headers.push(col.field);
            headerTitles.push(col.caption || col.field);
        });

        postData.push({ name: "header", value: JSON.stringify(headers) });
        postData.push({ name: "headerTitle", value: JSON.stringify(headerTitles) });

        // 2단 헤더 병합
        const merge = this._buildDailyMerge(headers, headerTitles);
        postData.push({ name: "merge", value: JSON.stringify(merge) });

        // target iframe 확보
        if ($("#excelDown").length === 0) {
            $("body").append("<iframe id='excelDown' name='excelDown' style='display:none;'></iframe>");
        }

        let form = "<form action='" + url_excel + "' method='post' target='excelDown'>";
        postData.forEach(function (obj) {
            form += "<input type='hidden' name='" + obj.name + "' value='" +
                String(obj.value).replace(/"/g, '&quot;') + "'/>";
        });
        form += "</form>";

        $(form).appendTo("body").submit().remove();
    }

    /**
     * zoom별 excel 컬럼 생성
     */
    _buildExcelColumnsByZoom() {
        const excelName = this._getExcelName();
        const hasName = this._hasNameField();

        const columns = [
            { field: "code", caption: `${excelName}ID` }
        ];
        if (hasName) {
            columns.push({ field: "name", caption: `${excelName}명` });
        }

        const zoom = this.currentZoom;

        // labels는 R: "HHmm"(normalize된 label), D: "0~23", M: "1~31", Y: "1~12"
        const labels = Array.isArray(this.labels) ? this.labels : [];

        if (zoom === "R") {
            // R은 그리드 field가 6s{index}t/e 로 구성됨
            labels.forEach((label, idx) => {
                columns.push({ field: `6s${idx}t`, caption: "전송" });
                columns.push({ field: `6s${idx}e`, caption: "오류" });
            });
            return columns;
        }

        // D/M/Y는 label이 곧 idx(숫자)이고 prefix는 d/m/y
        const prefix = (zoom === "D") ? "d" : (zoom === "M") ? "m" : (zoom === "Y") ? "y" : null;
        if (!prefix) return columns;

        labels.forEach((l) => {
            const key = String(l);
            columns.push({ field: `${prefix}${key}t`, caption: "전송" });
            columns.push({ field: `${prefix}${key}e`, caption: "오류" });
        });

        return columns;
    }

    _buildDailyMerge(headers, headerTitles) {
        const merge = [];
        const hasName = this._hasNameField();
        const leftCols = hasName ? 2 : 1;

        // 좌측 컬럼 rowspan
        for (let c = 0; c < leftCols; c++) {
            merge.push({
                firstRow: "0", endRow: "1",
                firstCol: String(c), endCol: String(c),
                text: headerTitles[c]
            });
        }

        let suffix = "";
        if (this.currentZoom === "R") suffix = "";
        else if (this.currentZoom === "D") suffix = "시";
        else if (this.currentZoom === "M") suffix = "일";
        else if (this.currentZoom === "Y") suffix = "월";

        const labels = Array.isArray(this.labels) ? this.labels : [];

        let labelIdx = 0;
        for (let col = leftCols; col < headers.length; col += 2) {
            const base = labels[labelIdx] != null ? String(labels[labelIdx]) : String(labelIdx + 1);
            merge.push({
                firstRow: "0",
                endRow: "0",
                firstCol: String(col),
                endCol: String(col + 1),
                text: base + suffix
            });
            labelIdx++;
        }

        return merge;
    }
}

// 전역 인스턴스
let statsEngine = null;

function initStatsEngine(config, options = {}) {
    statsEngine = new StatsEngine(config);
    statsEngine.init(options);
}

// JSP/일반 script 환경에서 전역 접근 보장
if (typeof window !== 'undefined') {
    window.initStatsEngine = initStatsEngine;
    window.getStatsEngine = () => statsEngine;
}