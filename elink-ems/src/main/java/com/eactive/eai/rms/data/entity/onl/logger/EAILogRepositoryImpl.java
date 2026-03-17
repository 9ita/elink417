package com.eactive.eai.rms.data.entity.onl.logger;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILogId;
import com.eactive.eai.data.entity.onl.logger.QEAILog;
import com.eactive.eai.data.entity.onl.message.QEAIMessageEntity;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.QUserBusiness;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Repository
public class EAILogRepositoryImpl implements EAILogRepository {

	private EntityManager em;
	
	@PersistenceContext
	public void setEm(EntityManager em) {
		this.em = em;
	}

	@Override
	public Page<EAILogDto> findAll(Class<? extends EAILog> clazz, Pageable pageable, EAILogSearch eaiLogSearch) {

		QEAILog qeaiLog = QEAILog.eAILog;
		EntityPathBase<?> entityPathBase = new EntityPathBase<>(clazz, qeaiLog.getMetadata().getName());

		QEAIMessageEntity qeaiMessageEntity = QEAIMessageEntity.eAIMessageEntity;

		JPAQuery<?> query = new JPAQueryFactory(em).from(entityPathBase);
		appendConditions(eaiLogSearch, qeaiLog, query);

		long totalCount = query.select(qeaiLog.id.msgdpstyms.count()).fetchOne();

		if (totalCount == 0) {
			return new PageImpl<>(new ArrayList<>(), pageable, 0);
		}

		List<EAILogDto> list = query
				.select(Projections.constructor(EAILogDto.class, qeaiLog, qeaiMessageEntity.eaisvcdesc))
				.from(entityPathBase)
				.leftJoin(qeaiMessageEntity)
				.on(qeaiLog.eaisvcname.eq(qeaiMessageEntity.eaisvcname))
				.orderBy(qeaiLog.id.msgdpstyms.desc(), qeaiLog.id.eaisvcserno.asc(), qeaiLog.id.logprcssserno.asc())
				.limit(1000)
				.fetch();

		return new PageImpl<>(list, pageable, totalCount);
	}

	private void appendConditions(EAILogSearch eaiLogSearch, QEAILog qeaiLog, JPAQuery<?> query) {

		if (StringUtils.equalsIgnoreCase(eaiLogSearch.getAuthChk(), "Y")) {
			QUserBusiness qUserBusiness = QUserBusiness.userBusiness;
			JPAQuery<String> subQuery = new JPAQueryFactory(em)
					.select(qUserBusiness.id.eaiBzwkDstcd)
					.from(qUserBusiness)
					.where(qUserBusiness.id.userId.eq(eaiLogSearch.getLoginId()));

			query.where(qeaiLog.id.eaibzwkdstcd.in(subQuery));
		}
      if (StringUtils.isNotBlank(eaiLogSearch.getSearchLogPrcssSerno())) {
			query
					.where(qeaiLog.id.logprcssserno.eq(eaiLogSearch.getSearchLogPrcssSerno()));
      }
      if (StringUtils.isNotBlank(eaiLogSearch.getSearchGuid())) {
         query
               .where(qeaiLog.pguid.eq(eaiLogSearch.getSearchGuid()));
			return;
		}


		if (StringUtils.isNotBlank(eaiLogSearch.getSearchStartTime())) {
			query
					.where(qeaiLog.id.msgdpstyms
							.between(eaiLogSearch.getSearchStartTime(), eaiLogSearch.getSearchEndTime()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchEaiBzwkDstcd())) {
			query.where(qeaiLog.id.eaibzwkdstcd.eq(eaiLogSearch.getSearchEaiBzwkDstcd()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchEaiSvcSerno())) {
			query.where(qeaiLog.id.eaisvcserno.contains(eaiLogSearch.getSearchEaiSvcSerno()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchEaiSvcName())) {
			query.where(qeaiLog.eaisvcname.containsIgnoreCase(eaiLogSearch.getSearchEaiSvcName()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchKeyMgtMsgCtnt())) {
			query.where(qeaiLog.keymgtmsgctnt.contains(eaiLogSearch.getSearchKeyMgtMsgCtnt()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchTrackAsisKey1Ctnt())) {
			BooleanExpression predicate = qeaiLog.trackasiskey1ctnt
					.eq(eaiLogSearch.getSearchTrackAsisKey1Ctnt())
					.or(qeaiLog.trackasiskey2ctnt.eq(eaiLogSearch.getSearchTrackAsisKey1Ctnt()))
					.or(qeaiLog.trackasiskey3ctnt.eq(eaiLogSearch.getSearchTrackAsisKey1Ctnt()))
					.or(qeaiLog.trackasiskey4ctnt.eq(eaiLogSearch.getSearchTrackAsisKey1Ctnt()));
			query.where(predicate);
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchTrackAsisKey2Ctnt())) {
			BooleanExpression predicate = qeaiLog.trackasiskey1ctnt
					.eq(eaiLogSearch.getSearchTrackAsisKey2Ctnt())
					.or(qeaiLog.trackasiskey2ctnt.eq(eaiLogSearch.getSearchTrackAsisKey2Ctnt()))
					.or(qeaiLog.trackasiskey3ctnt.eq(eaiLogSearch.getSearchTrackAsisKey2Ctnt()))
					.or(qeaiLog.trackasiskey4ctnt.eq(eaiLogSearch.getSearchTrackAsisKey2Ctnt()));
			query.where(predicate);
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchTrackAsisKey3Ctnt())) {
			BooleanExpression predicate = qeaiLog.trackasiskey1ctnt
					.eq(eaiLogSearch.getSearchTrackAsisKey3Ctnt())
					.or(qeaiLog.trackasiskey2ctnt.eq(eaiLogSearch.getSearchTrackAsisKey3Ctnt()))
					.or(qeaiLog.trackasiskey3ctnt.eq(eaiLogSearch.getSearchTrackAsisKey3Ctnt()))
					.or(qeaiLog.trackasiskey4ctnt.eq(eaiLogSearch.getSearchTrackAsisKey3Ctnt()));
			query.where(predicate);
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchTrackAsisKey4Ctnt())) {
			BooleanExpression predicate = qeaiLog.trackasiskey1ctnt
					.eq(eaiLogSearch.getSearchTrackAsisKey4Ctnt())
					.or(qeaiLog.trackasiskey2ctnt.eq(eaiLogSearch.getSearchTrackAsisKey4Ctnt()))
					.or(qeaiLog.trackasiskey3ctnt.eq(eaiLogSearch.getSearchTrackAsisKey4Ctnt()))
					.or(qeaiLog.trackasiskey4ctnt.eq(eaiLogSearch.getSearchTrackAsisKey4Ctnt()));
			query.where(predicate);
		}

		if (StringUtils.equalsIgnoreCase(eaiLogSearch.getSearchErrorYn(), "Y")) {
			query.where(qeaiLog.eaierrcd.trim().isNotEmpty());
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchLogPrcssSerno())) {
			query.where(qeaiLog.id.logprcssserno.eq(eaiLogSearch.getSearchLogPrcssSerno()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchExtBizCd())) {
			query.where(qeaiLog.extbizcd.eq(eaiLogSearch.getSearchExtBizCd()));
		}

		if (StringUtils.isNotBlank(eaiLogSearch.getSearchRefKey())) {
			query.where(qeaiLog.refkey.containsIgnoreCase(eaiLogSearch.getSearchRefKey()));
		}

	}

	@Override
	public EAILogDto getById(Class<? extends EAILog> clazz, EAILogId eaiLogId) {
		QEAILog qeaiLog = QEAILog.eAILog;
		EntityPathBase<?> entityPathBase = new EntityPathBase<>(clazz, qeaiLog.getMetadata().getName());

		QEAIMessageEntity qeaiMessageEntity = QEAIMessageEntity.eAIMessageEntity;

		return new JPAQueryFactory(em)
				.select(Projections.constructor(EAILogDto.class, qeaiLog, qeaiMessageEntity.eaisvcdesc))
				.from(entityPathBase)
				.leftJoin(qeaiMessageEntity)
				.on(qeaiLog.eaisvcname.eq(qeaiMessageEntity.eaisvcname))
				.where(qeaiLog.id.eq(eaiLogId))
				.fetchOne();
	}

}
