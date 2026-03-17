package com.eactive.eai.rms.data.entity.man.user;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hibernate.annotations.QueryHints;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.rms.common.acl.user.ui.UserUISearch;
import com.eactive.eai.rms.data.entity.man.role.QRole;
import com.eactive.eai.rms.data.jpa.AbstractEMSDataSerivce;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
public class UserInfoService extends
		AbstractEMSDataSerivce<UserInfo, String, UserInfoRepository> {

	public List<UserInfo> selectUserById(String userId) {
		QUserInfo qUserInfo = QUserInfo.userInfo;

		return getJPAQueryFactory()
				.selectFrom(qUserInfo)
				.where(qUserInfo.userid.eq(userId))
				.fetch();
	}

	public Optional<UserInfo> findByOfctelno(String ofctelno) {
		BooleanExpression predicate = QUserInfo.userInfo.ofctelno.eq(ofctelno);
		return repository.findOne(predicate);
	}

	public boolean isEAITeam(String empno, List<String> roleId) {
		QUserInfo qUserInfo = QUserInfo.userInfo;
		QRole qRole = QRole.role;

		List<UserInfo> result = getJPAQueryFactory()
				.selectFrom(qUserInfo)
				.join(qRole)
				.on(qUserInfo.roleidnfiname.eq(qRole.roleId))
				.where(qUserInfo.userid.eq(empno)
						.and(qRole.roleId.in(roleId)))
				.limit(1)
				.fetch();

		return !result.isEmpty();
	}

	public Page<UserInfo> findAll(Pageable pageable,
								  UserUISearch userUiSearch) {
		QUserInfo qUserInfo = QUserInfo.userInfo;
		QUserRole qUserRole = QUserRole.userRole;

		BooleanExpression predicate = qUserInfo.userid
				.containsIgnoreCase(userUiSearch
						.getSearchUserId())
				.and(qUserInfo.username.containsIgnoreCase(
						userUiSearch.getSearchUserName()));

		if (!userUiSearch.getSearchRoleName().isEmpty()) {
			List<String> userId = getJPAQueryFactory()
					.selectDistinct(qUserRole.id.userId)
					.from(qUserRole)
					.where(qUserRole.id.roleId.contains(
							userUiSearch.getSearchRoleName()))
					.setHint(QueryHints.CACHEABLE, true)
					.fetch();

			predicate = predicate.and(qUserInfo.userid.in(userId));
		}

		if (!userUiSearch.getSearchDepart().isEmpty()) {
			predicate = predicate.and(qUserInfo.dvsnname.containsIgnoreCase(
					userUiSearch.getSearchDepart()));
		}

		if (!userUiSearch.getSearchDepart().isEmpty()) {
			predicate = predicate.and(qUserInfo.teamname.containsIgnoreCase(
					userUiSearch.getSearchTeamName()));
		}

		if (!userUiSearch.getSearchDepart().isEmpty()) {
			predicate = predicate.and(qUserInfo.jobtlname.containsIgnoreCase(
					userUiSearch.getSearchPosition()));
		}

		return repository.findAll(predicate, pageable);
	}

	public List<Map<String, Object>> selectAdminRoleUser(String roleId) {
		QUserInfo qUserInfo = QUserInfo.userInfo;
		QUserRole qUserRole = QUserRole.userRole;

		List<Tuple> results = getJPAQueryFactory()
				.select(qUserInfo.userid, qUserRole.id.roleId)
				.from(qUserInfo)
				.join(qUserRole)
				.on(qUserInfo.userid.eq(qUserRole.id.userId))
				.where(qUserRole.id.roleId.eq(roleId))
				.setHint(QueryHints.CACHEABLE, true)
				.fetch();

		return results.stream().map(tuple -> {
			Map<String, Object> userRoleMap = new HashMap<>();
			userRoleMap.put("USERID", tuple.get(qUserInfo.userid));
			userRoleMap.put("ROLEID", tuple.get(qUserRole.id.roleId));
			return userRoleMap;

		}).collect(Collectors.toList());
	}

}