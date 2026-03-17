package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.data.entity.man.adapterstatus.AdapterStatusSendHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AdapterStatusSendHistoryController {

    private final AdapterStatusSendHistoryService adapterStatusSendHistoryService;

    @GetMapping(value = "/onl/admin/adapter/adapterStatusSendHistory.view")
    public void view() {
        // view
    }

    @PostMapping(value = "/onl/admin/adapter/adapterStatusSendHistory.json", params = "cmd=LIST")
    public ResponseEntity<GridResponse<AdapterStatusSendHistoryUI>> list(
            @SortDefault(value = "sendtime", direction = Sort.Direction.DESC) Pageable pageable,
            AdapterStatusSendHistoryUISearch uiSearch
    ) {
        return ResponseEntity.ok(new GridResponse<>(adapterStatusSendHistoryService.selectList(pageable, uiSearch)));
    }

}
