package com.eactive.eai.rms.onl.statistics.eaisvcname.integration;

import com.eactive.eai.rms.common.spring.BaseController;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;

import java.util.Map;

/**
 * EAI 서비스별 통계 컨트롤러 (통합 분기 처리)
 * 특징:
 * - 하나의 JSON 엔드포인트에서 type 파라미터로 분기
 * - 각 type별로 해당 service 메서드 호출
 */
@Controller
public class EaiSvcNameStatsController extends BaseController {

    @Autowired
    private EaiSvcNameStatsService service;

    /**
     * 통합 통계 조회 뷰 페이지 반환
     * URL: /onl/statistics/eaisvcname/eaiSvcNameStats.view
     */
    @RequestMapping(value = "/onl/statistics/eaisvcname/eaiSvcNameStats.view")
    public String statsView() {
        return "/onl/statistics/eaisvcname/eaiSvcNameStats";
    }

    /**
     * 통합 통계 조회 (type 파라미터로 분기)
     *
     * @param type        통계 유형: R(실시간), D(일별), M(월별), Y(연별)
     * @param searchStart 시작 기간
     * @param searchEnd   종료 기간
     * @param searchCode  검색 서비스명 (선택)
     */
    @RequestMapping(value = "/onl/statistics/eaisvcname/eaiSvcNameStats.json", params = "cmd=LIST")
    public ModelAndView selectStats(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "searchStart", required = false) String searchStart,
            @RequestParam(value = "searchEnd", required = false) String searchEnd,
            @RequestParam(value = "searchCode", required = false) String searchCode) {

        Map<String, Object> resultMap = new HashMap<>();

        Map<String, Object> pram = new HashMap<>();
        pram.put("searchStartDateTime", searchStart);
        pram.put("searchEndDateTime", searchEnd);
        pram.put("searchEaiSvcName", searchCode);
        pram.put("searchStart", searchStart);
        pram.put("searchEnd", searchEnd);

        // type이 비어있거나 유효하지 않으면 기본값으로 R 설정
        if (type == null || type.isEmpty()) {
            type = "R";
        }

        switch (type.toUpperCase()) {
            case "R":

                Map<String, Object> realTimeResponse = service.findRealtimeStats(
                        requestFormat(pram));

                return new ModelAndView("jsonView", realTimeResponse);

            case "D":

                Map<String, Object> dailyResponse = service.findDailyStats(
                        requestFormat(pram));

                return new ModelAndView("jsonView", dailyResponse);

            case "M":

                Map<String, Object> monthlyResponse = service.findByMonthlyStats(
                        requestFormat(pram));

                return new ModelAndView("jsonView", monthlyResponse);

            case "Y":

                Map<String, Object> yearlyResponse = service.findYearlyStats(
                        requestFormat(pram));

                return new ModelAndView("jsonView", yearlyResponse);

            default:
                resultMap.put("success", false);
                resultMap.put("message", "유효하지 않은 type입니다. (R, D, M, Y만 가능)");
                return new ModelAndView("jsonView", resultMap);
        }

    }

    @RequestMapping(value = "/onl/statistics/eaisvcname/eaiSvcNameStats.excel", params = "cmd=LIST_GRID_TO_EXCEL")
    public ModelAndView listGridToExcel(HttpServletRequest request, HttpServletResponse response, @RequestParam(name = "gridData", required = false) String gridData, @RequestParam(name = "header", required = false) String header, @RequestParam(name = "headerTitle", required = false) String headerTitle, @RequestParam(name = "fileName", required = false) String fileName) throws Exception {
        HashMap<String, Object> resultMap = new HashMap<String, Object>();

        Gson gson = new Gson();
        @SuppressWarnings("unchecked")
        HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);

        String[] headers = gson.fromJson(header, String[].class);
        String[] headerTitles = gson.fromJson(headerTitle, String[].class);

        resultMap.put("headers", headers);
        resultMap.put("headerTitles", headerTitles);
        resultMap.put("datas", list);
        resultMap.put("fileName", fileName);
        ModelAndView modelAndView = new ModelAndView("excelView", resultMap);

        return modelAndView;
    }

    public Map<String, Object> requestFormat(Map<String, Object> pram) {
        Map<String, Object> prams = new HashMap<>();
        prams.put("searchStartDateTime", pram.get("searchStartDateTime"));
        prams.put("searchEndDateTime", pram.get("searchEndDateTime"));
        prams.put("searchEaiSvcName", pram.get("searchEaiSvcName"));
        prams.put("searchStart", pram.get("searchStart"));
        prams.put("searchEnd", pram.get("searchEnd"));
        return prams;
    }
}