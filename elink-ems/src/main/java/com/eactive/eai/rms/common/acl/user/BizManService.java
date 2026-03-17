package com.eactive.eai.rms.common.acl.user;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.rms.common.acl.user.ui.UserBizUI;
import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.UserBusiness;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.UserBusinessId;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.UserBusinessService;
import com.eactive.eai.rms.data.entity.onl.unifbwk.UnifBwkTpService;

@Service
@Transactional
public class BizManService extends BaseService {

	@Autowired
	private BizDao dao;
	
	@Autowired
	private UnifBwkTpService unifBwkTpService;

	@Autowired
	private UserBusinessService userBusinessService;

	@Autowired
	private UserBizUIMapper userBizUIMapper;

	public List<UserBizUI> selectUserBizList(UserBizUI requestUserBizUI) {

		// targetGridYn이 "Y"인 경우 searchBzwkName을 빈 문자열로 설정
		if ("Y".equals(requestUserBizUI.getTargetGridYn())) {
			requestUserBizUI.setSearchBzwkName("");
		}

		// UnifBwkTp 조회
		Iterable<UnifBwkTp> unifBwkTps = unifBwkTpService.findAllwithSearch(requestUserBizUI.getSearchBzwkName());
		List<UnifBwkTp> unifBwkTpList = new ArrayList<>();
		unifBwkTps.forEach(unifBwkTpList::add);

		// UnifBwkTp를 UserBizUI로 매핑하고, targetGridYn에 따라 필터링하여 리스트로 수집
		return unifBwkTpList.stream()
				.map(mapToUserBizUi(requestUserBizUI))
				.filter(predicate(requestUserBizUI.getTargetGridYn()))
				.collect(Collectors.toList());
	}

	private Predicate<UserBizUI> predicate(String targetGridYn) {
		return userBizUI -> {
			if ("Y".equalsIgnoreCase(targetGridYn)) {
				return "true".equals(userBizUI.getChk());
			} else {
				return "false".equalsIgnoreCase(userBizUI.getChk());
			}
		};
	}

	private Function<UnifBwkTp, UserBizUI> mapToUserBizUi(UserBizUI ui) {
		return unifBwkTp -> {
			Optional<UserBusiness> userBusinessOptional = userBusinessService
					.findById(new UserBusinessId(ui.getUserId(), unifBwkTp.getEaibzwkdstcd()));

			UserBizUI userBizUI = userBizUIMapper.toVo(unifBwkTp);
			userBizUI.setUserId(ui.getUserId());
			userBizUI.setTargetGridYn(ui.getTargetGridYn());

			if (userBusinessOptional.isPresent()) {
				userBizUI.setChk("true");
				userBizUI.setSaveType(userBusinessOptional.get().getSaveType());
			} else {
				userBizUI.setChk("false");
			}

			return userBizUI;
		};
	}

	public void transactionUserBiz(String userId, List<UserBizUI> userBizUIs) {
		List<UserBusiness> userBusinesses = userBizUIs.stream()
				.filter(ui -> "true".equals(ui.getChk()))
				.map(ui -> {
					ui.setUserId(userId);
					UserBusiness userBusiness = userBizUIMapper.toEntity(ui);
					UserBusinessId id = new UserBusinessId(userId, ui.getBizCode());
					userBusiness.setId(id);
					return userBusiness;
				}).collect(Collectors.toList());
		
		userBusinessService.deleteOrSave(userId, userBusinesses);
	}

	public List<Map<String, Object>> selectBizList() {
		return unifBwkTpService.findAll().stream()
				.map(e -> {
					Map<String, Object> map = new HashMap<>();
					map.put("BIZCODE", e.getEaibzwkdstcd());
					map.put("BIZNAME", e.getBzwkdsticname());
					map.put("BIZDESC", e.getBzwkdsticdesc());
					return map;
				}).collect(Collectors.toList());
	}

	public void insertUserBiz(UserBizUI userBizUI, String saveType) {
		UserBusiness userBusiness = userBizUIMapper.toEntity(userBizUI);
		userBusiness.setSaveType(saveType);
		userBusinessService.save(userBusiness);
	}

	public List<UserBusiness> appendUserBizList(List<UserBizUI> userBizUIList, String saveType) {
		List<UserBusiness> entities = userBizUIList.stream()
				.map(ui -> {
					UserBusiness entity = userBizUIMapper.toEntity(ui);
					entity.setSaveType(saveType);
					return entity;
				})
				.filter(entity -> !userBusinessService.findById(entity.getId()).isPresent())
				.filter(entity -> unifBwkTpService.findById(entity.getId().getEaiBzwkDstcd()).isPresent())
				.collect(Collectors.toList());
		return userBusinessService.saveAll(entities);
	}

	public String selectGroupCoCdByEAIBzwkDstCd(String eaiBzwkDstCd) {
		return unifBwkTpService.getById(eaiBzwkDstCd).getGroupcocd();
	}

	/*
	 * 사용자 의 계정 및 서비스에 해당하는 업무코드 리스트를 리턴한다.
	 */
	public List<HashMap<String, Object>> selectUserBizCodes(String userId) {
		HashMap<String, Object> map = new HashMap<>();
		map.put("userId", userId);
		return dao.selectUserBizCodes(map);
	}
}
