package com.eactive.eai.rms.common.acl.user.util;

import com.eactive.eai.rms.common.acl.user.UserManService;
import com.eactive.eai.rms.common.acl.user.ui.UserBizUI;
import com.eactive.eai.rms.common.acl.user.ui.UserUI;
import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.common.combo.IbatisComboService;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.data.entity.man.user.UserInfo;
import com.eactive.eai.rms.data.entity.man.user.UserInfoService;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.UserBusiness;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.eactive.eai.rms.common.acl.user.BizManService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
@RequiredArgsConstructor
public class UserRegistUtilService extends BaseService {

   private final UserInfoService userInfoService;
   private final UserManService userManService;
   private final BizManService bizManService;
   private final IbatisComboService ibatisComboService;

    public List<UserRegistResponseVo> registUser(HashMap<String, String>[] userList)
            throws Exception {

        List<UserRegistResponseVo> responseList = new ArrayList<>();
        List<DataSourceType> datasourceList = DataSourceTypeManager.getDynamicDataSourceTypes();

        for (HashMap<String, String> userFromView : userList) {
            final UserUI userUIFromView = mapToUserUI(userFromView);
            final String userId = userUIFromView.getUserId();
            UserRegistResponseVo userRegistResponseVo = new UserRegistResponseVo();

            if (StringUtils.isBlank(userId)) {
                continue;
            }

            try {

                Optional<UserInfo> userFromDB = userInfoService.findById(userId);

                boolean isNewUser;
                // INSERT USER (RM02)
                if (!userFromDB.isPresent()) { // 신규 등록 User
                    isNewUser = true;
                    userManService.insert(userUIFromView);
                } else {
                    if (!userFromDB.get().getUsername().equals(userFromView.get("userName"))) {
                        throw new Exception("타 사용자 기등록 오류");
                    } else {
                        isNewUser = false;
                    }
                }

                List<UserBusiness> saved = new ArrayList<>();

                // INSERT BIZCODE TO USER (RM06)
                for (DataSourceType datasource : datasourceList) {
                    if (datasource.getName().contains("GW")) { // FIXME: how to handle GW?
                        continue;
                    }
                    DataSourceContextHolder.setDataSourceType(datasource);

                    if ("ALL".equals(userFromView.get("bzwkCdList"))) {
                        // FIXME: ibatis -> jpaComboService
                        List<Map<String, Object>> allBizList = ibatisComboService.selectListComboForTable("TSEAICM01", "EAIBZWKDSTCD", "BZWKDSTICNAME", "", "EAIBZWKDSTCD");
                        List<UserBizUI> allBizUI = mapAllBizListToUserBizUI(userId, allBizList);

                        saved.addAll(bizManService.appendUserBizList(allBizUI, "R"));
                    } else {

                        String[] split = userFromView.get("bzwkCdList").split(",");
                        List<UserBizUI> listUserRoleUI =
                                Arrays.stream(split)
                                        .filter(StringUtils::isNotBlank)
                                        .map(String::trim)
                                        .map(String::toUpperCase)
                                        .map(bizCode -> mapToUserBizUI(userId, bizCode)).collect(Collectors.toList());

                        if (listUserRoleUI.isEmpty()) {
                            continue;
                        }

                        saved.addAll(bizManService.appendUserBizList(listUserRoleUI, "R"));
                    }
                }

                userRegistResponseVo.setMessage(successMessage(userFromView, isNewUser, saved));
                responseList.add(userRegistResponseVo);

            } catch (Exception e) {
                userRegistResponseVo.setMessage(failMessage(userFromView, e));
                responseList.add(userRegistResponseVo);
                logger.debug("Not Registered User : " + userRegistResponseVo);
            }
        }

        return responseList;
    }

   private UserUI mapToUserUI(Map<String, String> userFromView) {
      UserUI userUI = new UserUI();
      userUI.setUserId(userFromView.get("userId"));
      userUI.setTeamName(userFromView.get("teamName"));
      userUI.setUserName(userFromView.get("userName"));
      userUI.setDvsnname(userFromView.get("teamName"));
      userUI.setJobtlname(" ");
      return userUI;
   }

   private UserBizUI mapToUserBizUI(String userId, String bizCode) {
      UserBizUI userBizUI = new UserBizUI();
      userBizUI.setUserId(userId);
      userBizUI.setBizCode(bizCode);
      userBizUI.setChk("true");
      return userBizUI;
   }

   private List<UserBizUI> mapAllBizListToUserBizUI(String userId, List<Map<String, Object>> allBizList) {
      List<UserBizUI> listUserRoleUI = new ArrayList<>();
      for (Map<String, Object> biz : allBizList) {
         UserBizUI userBizUI = new UserBizUI();
         userBizUI.setUserId(userId);
         userBizUI.setBizCode(biz.get("CODE").toString());
         userBizUI.setBizName(biz.get("NAME").toString());
         userBizUI.setSaveType("R");
         userBizUI.setChk("true");
         listUserRoleUI.add(userBizUI);
      }
      return listUserRoleUI;
   }

   private String failMessage(HashMap<String, String> user, Exception exception) {

      String userId = user.get("userId");
      String userName = user.get("userName");
      String teamName = user.get("teamName");
      String bzwkCdList = user.get("bzwkCdList");
      String message = exception.getMessage();

		return new StringBuilder().append(userId).append(" ").append(teamName).append(" ").append(userName)
				.append(" - 사용자 등록 실패 : ").append(message).toString();
	}

    private String successMessage(HashMap<String, String> user, boolean isNewUser, List<UserBusiness> saved) {

        String userId = user.get("userId");
        String userName = user.get("userName");
        String teamName = user.get("teamName");
//        String bzwkCdList = user.get("bzwkCdList");
//        String bzwkCdList = saved.stream().map(userBusiness -> userBusiness.getId().getEaiBzwkDstcd()).collect(Collectors.joining(","));
        String bzwkCdList = "";

        StringBuilder result = new StringBuilder().append(userId).append(" ").append(teamName).append(" ").append(userName);
        if (isNewUser) {
//            result.append(" - 신규 사용자 등록 및 어플리케이션 코드 ");
            result.append(" - 신규 사용자 등록 완료");
        } else {
//            result.append(" - 기존 사용자 업데이트. 어플리케이션 코드 ");
            result.append(" - 기존 사용자 업데이트 완료");
        }
//        result.append(bzwkCdList).append(" 적용");
        return result.toString();
    }
}
