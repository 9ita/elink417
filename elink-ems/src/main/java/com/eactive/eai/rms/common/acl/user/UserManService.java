package com.eactive.eai.rms.common.acl.user;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.rms.common.acl.user.ui.UserRoleUI;
import com.eactive.eai.rms.common.acl.user.ui.UserUI;
import com.eactive.eai.rms.common.acl.user.ui.UserUISearch;
import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.spring.LocaleMessage;
import com.eactive.eai.rms.common.util.CommonConstants;
import com.eactive.eai.rms.data.entity.man.role.Role;
import com.eactive.eai.rms.data.entity.man.role.RoleService;
import com.eactive.eai.rms.data.entity.man.user.UserInfo;
import com.eactive.eai.rms.data.entity.man.user.UserInfoService;
import com.eactive.eai.rms.data.entity.man.user.UserRole;
import com.eactive.eai.rms.data.entity.man.user.UserRoleId;
import com.eactive.eai.rms.data.entity.man.user.UserRoleService;
import com.eactive.eai.rms.data.entity.man.user.UserServiceTypeService;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.UserBusinessService;
import com.eactive.eai.rms.onl.common.exception.BizException;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
@RequiredArgsConstructor
public class UserManService extends BaseService {

	private final UserInfoService userInfoService;
	private final UserRoleService userRoleService;
	private final UserBusinessService userBusinessService;
	private final LocaleMessage localeMessage;
	private final RoleService roleService;
	private final UserServiceTypeService userServiceTypeService;
	private final UserUIMapper userUIMapper;
	private final MonitoringContext monitoringContext;
	private final PasswordEncoder passwordEncoder;


	public Page<UserUI> selectList(Pageable pageable,
								   UserUISearch userUiSearch) {
		return userInfoService.findAll(pageable, userUiSearch)
				.map(userUIMapper::toVo);
	}

	public List<Map<String, Object>> selectRole(String searchUseYn) {
		return roleService.selectRole(searchUseYn);
	}

	public UserUI selectDetail(String userId) {
		UserInfo userInfo = userInfoService.getById(userId);
		UserUI userUI = userUIMapper.toVo(userInfo);

		String roleidnfiname = selectUserRoleList(userId)
				.stream()
				.filter(role -> "true".equals(role.getChk()))
				.map(UserRoleUI::getRoleId)
				.collect(Collectors.joining(","));

		userUI.setRoleidnfiname(roleidnfiname);
		return userUI;
	}

	public void insert(UserUI userUI) {

		// 중복체크
		if (userInfoService.existsById(userUI.getUserId())) {
			throw new BizException("이미 존재하는 사용자ID 입니다.");
		}

		UserInfo userInfo = userUIMapper.toEntity(userUI);
		userInfo.setRoleidnfiname(CommonConstants.DEPT_DEVELOPER);

		try {
			userInfo.setPassword(passwordEncoder.encode(userUI.getUserId()));
		} catch (Exception e) {
			throw new RuntimeException("Error encrypting password", e);
		}

		userInfoService.save(userInfo);

		String roleId = monitoringContext.getStringProperty(
				MonitoringContext.USER_DEFAULT_RULE, "newbie");

		UserRoleId userRoleId = new UserRoleId(userUI.getUserId(), roleId);

		UserRole newRole = new UserRole();
		newRole.setId(userRoleId);
		UserRole userRole = userRoleService.findById(userRoleId).orElse(newRole);

		userRoleService.save(userRole);

		DataSourceTypeManager.getDynamicDataSourceTypes().stream()
				.map(DataSourceType::getName)
				.forEach(type -> userServiceTypeService
						.insertUserServiceType(userUI
										.getUserId(),
								type));
	}

	public void update(UserUI userUI) {
		UserInfo userInfo = userInfoService.getById(userUI.getUserId());
		userUIMapper.updateToEntity(userUI, userInfo);
		userInfoService.save(userInfo);
	}

	public void delete(String userId) {
		userBusinessService.deleteAllByUserId(userId);
		userServiceTypeService.deleteAllByUserId(userId);
		userRoleService.deleteAllByUserId(userId);
		userInfoService.deleteById(userId);
	}

	public void updatePassword(UserUI userUI) {
		UserInfo userInfo = userInfoService.getById(userUI.getUserId());
		userInfo.setPassword(passwordEncoder.encode(userUI.getUserId()));
		userUIMapper.updateToEntity(userUI, userInfo);
		userInfoService.save(userInfo);
	}

	public List<UserRoleUI> selectUserRoleList(String userId) {
		Iterable<Role> roles = roleService.findAllRolesByUseYn("Y");
		List<UserRoleUI> userRoleUIs = new ArrayList<>();

		roles.forEach(role -> {
			Optional<UserRole> userRole = userRoleService.findById(
					new UserRoleId(userId, role.getRoleId()));

			UserRoleUI userRoleUI = new UserRoleUI();
			userRoleUI.setRoleId(role.getRoleId());
			userRoleUI.setRoleName(role.getRoleName());
			userRoleUI.setRoleDesc(role.getRoleDesc());
			userRoleUI.setChk(userRole.isPresent() ? "true" : "false");

			userRoleUIs.add(userRoleUI);
		});

		return userRoleUIs;
	}

	public void transactionUserRole(String userId, List<UserRoleUI> userList) {
		List<UserRole> userRoles = userList.stream()
				.map(userRoleUI -> {
					UserRole userRole = new UserRole();
					userRole.setId(new UserRoleId(userId,
							userRoleUI.getRoleId()));
					return userRole;
				}).collect(Collectors.toList());

		userRoleService.deleteOrSave(userId, userRoles);
		String joinedUserRoles = userList.stream().map(UserRoleUI::getRoleId)
				.collect(Collectors.joining(","));

		UserInfo userInfo = userInfoService.getById(userId);
		userInfo.setRoleidnfiname(joinedUserRoles);
		userInfoService.save(userInfo);
	}

	public List<Map<String, Object>> selectAdminRoleUser(String roleId) {
		return userInfoService.selectAdminRoleUser(roleId);
	}

}
