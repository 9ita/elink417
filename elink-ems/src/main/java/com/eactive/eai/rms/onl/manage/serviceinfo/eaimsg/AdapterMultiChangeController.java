package com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.data.entity.onl.eaimsg.EAIMessageUISearch;
import com.eactive.eai.rms.onl.common.exception.EMSRuntimeException;
import com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg.ui.EAIMessageUI;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AdapterMultiChangeController extends BaseController {

    private final EaiMsgManService eaiMsgManService;
    private final AdapterMultiChangeService adapterMultiChangeService;
    private final ComboService comboService;

    @GetMapping(value = "/onl/admin/common/adapterMultiChange.view")
    public void viewList() {
        // view
    }

    @PostMapping(value = "/onl/admin/common/adapterMultiChange.json", params = "cmd=LIST_TARGET_ADAPTER_COMBO")
    public ResponseEntity<Map<String, Object>> listInitCombo(@RequestParam(name = "codeGroupArr", required = false) String codeGroupArr) {
        List<ComboVo> comboList = StringUtils.isNotBlank(codeGroupArr) ? comboService.getFromCode(codeGroupArr) : new ArrayList<>();
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", comboList);
        return ResponseEntity.ok(resultMap);
    }

    @PostMapping(value = "/onl/admin/common/adapterMultiChange.json", params = "cmd=LIST")
    public ResponseEntity<GridResponse<EAIMessageUI>> selectList(
            EAIMessageUISearch eaiMessageUISearch,
            @SortDefault(sort = {"eaibzwkdstcd", "eaisvcname"}) Pageable pageable) {
        Page<EAIMessageUI> page = eaiMsgManService.selectList(eaiMessageUISearch, pageable);
        return ResponseEntity.ok(new GridResponse<>(page));
    }

    @PostMapping(value = "/onl/admin/common/adapterMultiChange.json", params = "cmd=CHANGE_TARGET_ADAPTER")
    public ResponseEntity<Map<String, String>> changeTargetAdapter(@RequestParam(name = "targetAdapter", required = false) String targetAdapter, @RequestParam(name = "eaiSvcName", required = false) String eaiSvcName) {
        String[] eaiSvcNameArr = eaiSvcName.split(",");
        adapterMultiChangeService.changeTargetAdapter(eaiSvcNameArr, targetAdapter);
        try {
            CommonCommand command = new CommonCommand("com.eactive.eai.agent.eaimessage.ReloadEAIMessageCommand", eaiSvcName);
            agentUtilService.broadcast(command);
        } catch (Exception e) {
            throw new EMSRuntimeException(e);
        }
        Map<String, String> result = new HashMap<>();
        result.put("message", "성공했습니다.");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }

}
