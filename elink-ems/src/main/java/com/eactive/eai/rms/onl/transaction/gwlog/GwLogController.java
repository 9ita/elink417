package com.eactive.eai.rms.onl.transaction.gwlog;

import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.onl.transaction.tracking.BizGridItem;
import com.eactive.eai.rms.onl.transaction.tracking.DbTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class GwLogController {

    private final GwLogManService gwLogManService;
    private final DbTrackingService service;

    @Autowired
    public GwLogController(DbTrackingService service,
                           GwLogManService gwLogManService) {
        this.service = service;
        this.gwLogManService = gwLogManService;
    }

    @GetMapping(value = "/onl/transaction/tracking/gwLogMan.view")
    public String viewList() {
        return "/onl/transaction/tracking/gwLogMan";
    }

    @GetMapping(value = "/onl/transaction/tracking/gwLogMan.view", params = "cmd=DETAIL")
    public String viewDetail() {
        return "/onl/transaction/tracking/gwLogManDetail";
    }

    @GetMapping(value = "/onl/transaction/tracking/gwLogMan.json", params = "cmd=DETAIL_GRID_POPUP")
    public String showDetailGridPopup() {
        return "forward:/jsp/onl/transaction/tracking/trackingManDetailGridPopup.jsp";
    }

    @RequestMapping(value = "/onl/transaction/tracking/gwLogMan.json", params = "cmd=LIST")
    public ResponseEntity<GridResponse<?>> selectList(Pageable pageable,
                                                      GwLogSearch gwLogSearch) {
        if (gwLogSearch.getSearchErrorYn().equals("N")) {
            Page<GwLogUI> page = gwLogManService.selectList(pageable, gwLogSearch);
            return ResponseEntity.ok(new GridResponse<>(page));
        } else {
            Page<GwErrLogUI> page2 = gwLogManService.selectErrList(pageable, gwLogSearch);
            return ResponseEntity.ok(new GridResponse<>(page2));
        }
    }

    @RequestMapping(value = "/onl/transaction/tracking/gwLogMan.json", params = "cmd=LIST_COMBO")
    public ResponseEntity<Map<String, List<ComboVo>>> selectCombo() {
        Map<String, List<ComboVo>> map = gwLogManService.selectCombo();
        return ResponseEntity.ok(map);
    }

    @RequestMapping(value = "/onl/transaction/tracking/gwLogMan.json", params = "cmd=DETAIL")
    public ResponseEntity<GwLogUI> selectDetail(GwLogDetailSearch gwLogDetailSearch)
            throws Exception{
        GwLogUI map = gwLogManService.selectDetail(gwLogDetailSearch);

        processBizData(map);

        return ResponseEntity.ok(map);
    }

    @RequestMapping(value = "/onl/transaction/tracking/gwLogMan.excel", params = "cmd=LIST_GRID_TO_EXCEL")
    public ModelAndView listGridToExcel(Pageable pageable, GwLogSearch gwLogSearch) {
        HashMap<String, Object> resultMap = new HashMap<>();

        List<Map<String, Object>> datas = gwLogManService.selectListToExcel(gwLogSearch);
        resultMap.put("datas", datas);
        return new ModelAndView("excelView", resultMap);
    }

    // 업무 데이터 처리 - 그리드로 보기
    // TODO: 그리드 보기 처리 수정 필요
    private void processBizData(GwLogUI map) {
        map.setBizDataYn("N");
        //레이아웃이 존재하지 않을 시 발생하는 오류문
        String parseErr = "It's not parsed normally.Business data and layout are inconsistent.";

        // table이 선언은 되었으나 service.resultByMessage에도 필요하지 않음.
        // String date = map.getMsgdpstyms();
        // String table = CommonUtil.getLogTable(date, true);
        try {
            String bizData = service.resultByMessageForGw(map,
                    "GRID");

            List<BizGridItem> bizGridList = new ArrayList<>();

            if (bizData != null) {
                String[] strArr = bizData.split("\\^LINE\\^");

                for (int i = 0; i < strArr.length; i++) {
                    BizGridItem tmp = new BizGridItem();
                    String biz = strArr[i];
                    String[] bizArr = biz.split("\\^FLD\\^");

                    for (int k = 0; k < bizArr.length; k++) {
                        tmp.setRownum(i + 1);
                        tmp.setName(bizArr[0]);
                        tmp.setDesc(bizArr[1]);
                        tmp.setValue(bizArr[2]);
                        tmp.setLen(bizArr[3]);
                    }

                    bizGridList.add(tmp);
                }
                //표로보기 유무
                if(map.getDataContext() == null || map.getDataContext().isEmpty() || bizData.contains(parseErr)){
                    map.setBizDataYn("N");
                } else {
                    map.setBizDataYn("Y");
                }

            }

            map.setBizGridRows(bizGridList);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}