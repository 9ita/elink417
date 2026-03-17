package com.eactive.eai.rms.onl.statistics.eaisvcname.controller;

import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.onl.statistics.eaisvcname.service.EaiSvcNameLongTranService;
import com.eactive.eai.rms.onl.statistics.eaisvcname.service.EaiSvcNameRealTimeService;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameLongTranSearch;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameLongTranUI;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameRealTimeSearch;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameRealTimeUI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class EaiSvcNameLongTranController {
    @Autowired
    private EaiSvcNameLongTranService eaiSvcNameLongTranService;

    @RequestMapping(value= "/onl/statistics/eaisvcname/eaiSvcNameLongTran.view")
    private void view() throws Exception {
        // view
    }

    @PostMapping(value = "/onl/statistics/eaisvcname/eaiSvcNameLongTran.json", params = "cmd=LIST")
    public ResponseEntity<GridResponse<EaiSvcNameLongTranUI>> selectList(Pageable pageable, EaiSvcNameLongTranSearch eaiSvcNameLongTranSearch) {
        Page<EaiSvcNameLongTranUI> page = eaiSvcNameLongTranService.selectList(pageable, eaiSvcNameLongTranSearch);
        return ResponseEntity.ok(new GridResponse<>(page));
    }
}
