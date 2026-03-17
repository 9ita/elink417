package com.eactive.eai.rms.onl.common.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.common.acl.user.BizManService;
import com.eactive.eai.rms.common.acl.user.UserManService;
import com.eactive.eai.rms.common.acl.user.ui.UserBizUI;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;

@Slf4j
@Service
//@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class BizCodeRoleMappingService {

    private final BizManService bizManService;
    private final UserManService userManService;

    public void bizCodeRoleMapping(){
        List<Map<String, Object>> adminUserList = new ArrayList<>();

        try {
            // 모니터링 TSEAIRM02,04 admin 계정 USERID 배열 만들기
            adminUserList = userManService.selectAdminRoleUser("admin");
        } catch (Exception e) {
            log.error("Error retrieving admin user list: ", e);
            return;
        }

        // INST별 for 문 실행
        for (DataSourceType d : DataSourceTypeManager.getDynamicDataSourceTypes()) {
            if ("MONITORING".equals(d.getName()) || "META".equals(d.getName())) {
                continue;
            }
            log.info("DataSourceTypeManager d : " + d);

            for (Map<String, Object> userMap : adminUserList) {
                processUser(d, userMap);
            }
        }
    }

    private void processUser(DataSourceType dataSourceType, Map<String, Object> userMap) {
        UserBizUI userBizUI = new UserBizUI();
        userBizUI.setUserId(String.valueOf(userMap.get("USERID")));
        userBizUI.setSearchBzwkName("");
        userBizUI.setTargetGridYn("N");

//		DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.MONITORING));
        DataSourceContextHolder.setDataSourceType(dataSourceType);
        List<UserBizUI> bizList = bizManService.selectUserBizList(userBizUI);


        for (UserBizUI bizTmp : bizList) {
            if (log.isInfoEnabled()) {
                log.info("serverType : " + dataSourceType.getName() + " ,admin bizCode ==>" + bizTmp);
            }

            UserBizUI ui = new UserBizUI();
            ui.setUserId(bizTmp.getUserId());
            ui.setBizCode(bizTmp.getBizCode());

            try {
                bizManService.insertUserBiz(ui, "R");
            } catch (Exception e) {
                log.warn("admin role TSEAIRM06 bizCode insert failed", e);
            }
        }
    }
}
