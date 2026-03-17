package com.eactive.eai.rms.onl.transaction.gwlog;

import com.eactive.eai.common.dbcryto.DBLogCrypto;
import com.eactive.eai.common.dbcryto.DBLogCryptoFactory;
import com.eactive.eai.data.entity.onl.logger.GatewayLog;
import com.eactive.eai.data.entity.onl.logger.GatewayLogId;
import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class GwLogManService extends BaseService {

    @Autowired
    private GwLogUIMapper gwLogUIMapper;

    @Autowired GwErrLogUIMapper gwErrLogUIMapper;

    @Autowired
    private GwLogService gwLogService;

    @Autowired
    private ComboService comboService;
    public Page<GwLogUI> selectList(Pageable pageable,GwLogSearch gwLogSearch) {
        return gwLogService.selectList(pageable, gwLogSearch).map(gwLogUIMapper::toVo);
    }

    public Page<GwErrLogUI> selectErrList(Pageable pageable, GwLogSearch gwLogSearch){
        return gwLogService.selectErrList(pageable,gwLogSearch).map(gwErrLogUIMapper::toVo);
    }

    public Map<String, List<ComboVo>> selectCombo() {
        List<ComboVo> bizList = comboService.getFromUserBusiness();
        List<ComboVo> sendRecvList = comboService.getFromCode("SEND_RECV");

        Map<String, List<ComboVo>> map = new HashMap<>();
        map.put("eaiBizList", bizList);
        map.put("sendRecv", sendRecvList);
        return map;
    }

    public GwLogUI selectDetail(GwLogDetailSearch gwLogDetailSearch) {
        GatewayLogId gatewayLogId = new GatewayLogId();
        gatewayLogId.setWeekday(Integer.valueOf(gwLogDetailSearch.getWeekday()));
        gatewayLogId.setMsgYms(gwLogDetailSearch.getMsgYms());
        gatewayLogId.setAppCode(gwLogDetailSearch.getAppCode());
        gatewayLogId.setUuid(gwLogDetailSearch.getUuid());
        gatewayLogId.setLogSeq(gwLogDetailSearch.getLogSeq());

        GatewayLog gatewayLog = gwLogService.selectDetail(gatewayLogId);
        GwLogUI gwLogUI = gwLogUIMapper.toVo(gatewayLog);

        DBLogCrypto crypto = DBLogCryptoFactory.createCrypto();
        String data = gwLogUI.getDataContext();

        // 일단 암호화된 것으로 간주하고 처리한다.
        if(!StringUtils.isBlank(data)) {
            try{
                data = crypto.decrypt(data, Charset.forName("EUC-KR"));
            } catch (Exception e) {
                logger.info("ScpDbAgent decrypt error ", e);
            }
            gwLogUI.setDataContext(data);
        } else {
            gwLogUI.setDataContext("");
        }

        return gwLogUI;
    }

    public List<Map<String, Object>> selectListToExcel(GwLogSearch gwLogSearch){
        Page<GwLogUI> page = this.selectList(Pageable.unpaged(), gwLogSearch);

        return page.getContent().stream().map(ui ->{
            Map<String, Object> map = new HashMap<>();
            map.put("UUID_TMP", ui.getUuid());
            map.put("SENDRECV_TMP", ui.getSendRecv());
            map.put("APPCODE_TMP", ui.getAppCode());
            map.put("ADAPTERNAME", ui.getAdapterName());
            map.put("MSGYMS_TMP", ui.getMsgYms());

            return map;
        }).collect(Collectors.toList());
    }
}
