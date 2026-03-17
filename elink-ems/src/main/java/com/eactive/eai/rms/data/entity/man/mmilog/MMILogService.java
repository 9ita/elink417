package com.eactive.eai.rms.data.entity.man.mmilog;


import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.jpa.AbstractDataService;
import com.querydsl.core.types.dsl.BooleanExpression;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
public class MMILogService extends AbstractDataService<MMILog, MMILogId, MMILogRepository> {

	public Page<MMILog> findAll(Pageable pageable, MMILogSearch mmiLogSearch) {
		QMMILog qMmiLog = QMMILog.mMILog;
		BooleanExpression predicate = booleanPredicate(mmiLogSearch, qMmiLog);
		return repository.findAll(predicate, pageable);
	}

	public Iterable<MMILog> findAll(MMILogSearch mmiLogSearch) {
		QMMILog qMmiLog = QMMILog.mMILog;
		BooleanExpression predicate = booleanPredicate(mmiLogSearch, qMmiLog);
		return repository.findAll(predicate, Sort.by("id.msgDpstHms").descending());
	}

	private BooleanExpression booleanPredicate(MMILogSearch mmiLogSearch, QMMILog qMmiLog) {
		BooleanExpression predicate = qMmiLog.id.msgDpstHms.between(mmiLogSearch.getSearchStartTime(), mmiLogSearch.getSearchEndTime());

		if(StringUtils.isNotBlank(mmiLogSearch.getSearchEaiSvcName())) {
			predicate = predicate.and(qMmiLog.id.eaiSvcName.containsIgnoreCase(mmiLogSearch.getSearchEaiSvcName()));
		}

		if(StringUtils.isNotBlank(mmiLogSearch.getSearchDeployId())) {
			predicate = predicate.and(qMmiLog.deployId.containsIgnoreCase(mmiLogSearch.getSearchDeployId()));
		}

		if(StringUtils.isNotBlank(mmiLogSearch.getSearchActionType())) {
			predicate = predicate.and(qMmiLog.actionType.equalsIgnoreCase(mmiLogSearch.getSearchActionType()));
		}

		if(StringUtils.isNotBlank(mmiLogSearch.getSearchResultCd())) {
			predicate = predicate.and(qMmiLog.resultCd.equalsIgnoreCase(mmiLogSearch.getSearchResultCd()));
		}

		return predicate;
	}

	/**
	 * [추가 2026-01-16] 동일 서비스의 이전 버전 조회
	 * [수정 2026-01-17] interfaceId → eaiSvcName 변경
	 * [수정 2026-01-23] findFirst 메서드로 변경 (NonUniqueResultException 방지)
	 */
	public Optional<MMILog> findPrevVersion(String eaiSvcName, String msgDpstHms) {
		return repository.findFirstByIdEaiSvcNameAndIdMsgDpstHmsLessThanOrderByIdMsgDpstHmsDesc(eaiSvcName, msgDpstHms);
	}

	/**
	 * [추가 2026-01-16] 동일 서비스의 다음 버전 조회
	 * [수정 2026-01-17] interfaceId → eaiSvcName 변경
	 * [수정 2026-01-23] findFirst 메서드로 변경 (NonUniqueResultException 방지)
	 */
	public Optional<MMILog> findNextVersion(String eaiSvcName, String msgDpstHms) {
		return repository.findFirstByIdEaiSvcNameAndIdMsgDpstHmsGreaterThanOrderByIdMsgDpstHmsAsc(eaiSvcName, msgDpstHms);
	}

}
