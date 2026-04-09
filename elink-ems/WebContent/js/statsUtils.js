/**
 * statsUtils.js
 *
 * 모든 통계 화면에서 사용하는 유틸 함수
 */

const StatsUtils = {
    /**
     * 안전한 숫자 변환
     */
    toNumberSafe(v) {
        if (v === null || v === undefined || v === '') return 0;
        const n = Number(v);
        return isNaN(n) ? 0 : n;
    },

    /**
     * 시간 라벨 정규화
     * 0415 → 04:15
     * 4:15 → 04:15
     */
    normalizeLabel(v) {
        if (!v) return "";
        v = String(v).trim();

        // HHMM 형식 (4자리)
        if (v.length === 4 && v.indexOf(":") < 0) {
            return v.substring(0, 2) + ":" + v.substring(2, 4);
        }

        // HH:MM 형식
        if (v.indexOf(":") > -1) {
            const p = v.split(":");
            return p[0].padStart(2, "0") + ":" + p[1].padStart(2, "0");
        }

        return v;
    },

    /**
     * 날짜 포맷
     */
    formatDate(date, format) {
        const pad = (n) => String(n).padStart(2, '0');

        switch (format) {
            case 'YYYYMMDD':
                return `${date.getFullYear()}${pad(date.getMonth() + 1)}${pad(date.getDate())}`;
            case 'YYYY-MM-DD':
                return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
            case 'HHMM':
                return `${pad(date.getHours())}${pad(date.getMinutes())}`;
            case 'HH:MM':
                return `${pad(date.getHours())}:${pad(date.getMinutes())}`;
            default:
                return "";
        }
    }
};