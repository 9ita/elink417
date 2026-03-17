package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import com.eactive.eai.rms.common.interceptor.InterceptorSkipController;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.ext.kakaocard.watchtower.AdapterStatusServiceKakao;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
public class AdapterStatusCurrentController implements InterceptorSkipController {

    private final AdapterStatusServiceKakao adapterStatusServiceKakao;

    @GetMapping(value = "/onl/admin/adapter/adapterStatusCurrent.view")
    public void view() {
        // view
    }

    @RequestMapping(value = "/onl/admin/adapter/adapterStatusCurrent.json", params = "cmd=LIST")
    public ResponseEntity<GridResponse<AdapterStatusCurrentUI>> list(
            AdapterStatusCurrentUISearch uiSearch
    ) {
        return ResponseEntity.ok(new GridResponse<>(adapterStatusServiceKakao.getCurrentStatusForView(uiSearch)));
    }

}
