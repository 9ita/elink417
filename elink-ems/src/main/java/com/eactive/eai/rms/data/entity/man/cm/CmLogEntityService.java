package com.eactive.eai.rms.data.entity.man.cm;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.rms.common.cm.ui.CmLogUISearch;
import com.eactive.eai.rms.data.jpa.AbstractEMSDataSerivce;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
public class CmLogEntityService extends AbstractEMSDataSerivce<CmLogEntity, String, CmLogRepository> {

   public Page<CmLogEntity> selectList(CmLogUISearch cmLogUISearch, Pageable pageable){
      QCmLogEntity qCmLogEntity = QCmLogEntity.cmLogEntity;
      QCmLogDetailEntity qCmLogDetail2Entity = QCmLogDetailEntity.cmLogDetailEntity;

      JPAQuery<CmLogEntity> jpaQuery = createBaseQuery(cmLogUISearch);

      BooleanBuilder predicate = createSelectListPredicate(cmLogUISearch);

      List<CmLogEntity> cmLog = getJPAQueryFactory()
              .select(qCmLogEntity)
              .from(qCmLogEntity)
              .leftJoin(qCmLogDetail2Entity)
              .on(qCmLogDetail2Entity.id.guid.eq(qCmLogEntity.guid))
              .where(predicate)
              .groupBy(qCmLogEntity.guid, qCmLogEntity.serviceType, qCmLogEntity.applCd, qCmLogEntity.deployId, qCmLogEntity.rollbackYn, qCmLogEntity.successYn, qCmLogEntity.errorMsg, qCmLogEntity.deployTime, qCmLogEntity.deployEndTime)
              .limit(pageable.getPageSize())
              .offset(pageable.getOffset())
              .orderBy(qCmLogEntity.deployTime.desc())
              .fetch();

      JPAQuery<Long> countQuery = getJPAQueryFactory()
              .select(qCmLogEntity.countDistinct())
              .from(qCmLogEntity)
              .leftJoin(qCmLogDetail2Entity)
              .on(qCmLogDetail2Entity.id.guid.eq(qCmLogEntity.guid))
              .where(predicate);

      return PageableExecutionUtils.getPage(cmLog, pageable, countQuery::fetchOne);
   }

   private JPAQuery<CmLogEntity> createBaseQuery(CmLogUISearch cmLogUISearch) {
      QCmLogEntity qCmLogEntity = QCmLogEntity.cmLogEntity;
      QCmLogDetailEntity qCmLogDetailEntity = QCmLogDetailEntity.cmLogDetailEntity;

      BooleanBuilder predicate = createSelectListPredicate(cmLogUISearch);

      return getJPAQueryFactory()
              .select(qCmLogEntity)
              .from(qCmLogEntity)
              .leftJoin(qCmLogDetailEntity)
              .on(qCmLogDetailEntity.id.guid.eq(qCmLogEntity.guid))
              .where(predicate)
              .groupBy(qCmLogEntity.guid, qCmLogEntity.serviceType, qCmLogEntity.applCd, qCmLogEntity.deployId, qCmLogEntity.rollbackYn, qCmLogEntity.successYn, qCmLogEntity.errorMsg, qCmLogEntity.deployTime, qCmLogEntity.deployEndTime);
   }

   public BooleanBuilder createSelectListPredicate(CmLogUISearch cmLogUISearch) {
      QCmLogEntity qCmLogEntity = QCmLogEntity.cmLogEntity;
      QCmLogDetailEntity qCmLogDetailEntity = QCmLogDetailEntity.cmLogDetailEntity;
      BooleanBuilder predicate = new BooleanBuilder();

      predicate.and( qCmLogEntity.deployTime.between( cmLogUISearch.getSearchStartTime(), cmLogUISearch.getSearchEndTime() ) );

      if(StringUtils.isNotBlank(cmLogUISearch.getSearchServiceType())) {
         predicate.and( qCmLogEntity.serviceType.eq(cmLogUISearch.getSearchServiceType()) );
      }

      if(StringUtils.isNotBlank(cmLogUISearch.getSearchDeployId())) {
         predicate.and( qCmLogEntity.deployId.containsIgnoreCase(cmLogUISearch.getSearchDeployId()) );
      }

      if(StringUtils.isNotBlank(cmLogUISearch.getSearchSuccessYn())) {
         predicate.and( qCmLogEntity.successYn.containsIgnoreCase(cmLogUISearch.getSearchSuccessYn()) );
      }

      if(StringUtils.isNotBlank(cmLogUISearch.getSearchResourceName())) {
         predicate.and( qCmLogDetailEntity.id.resourceName.containsIgnoreCase( cmLogUISearch.getSearchResourceName() ) );
      }

      return predicate;
   }


   public Page<CmLogEntity> findAll(Pageable pageable, String guid) {
      return repository.findAll( QCmLogEntity.cmLogEntity.guid.containsIgnoreCase(guid) , pageable);
   }

   public Iterable<CmLogEntity> findAll(String guid) {
      return repository.findAll(QCmLogEntity.cmLogEntity.guid.containsIgnoreCase(guid));
   }

   public void delete(String id) {
      repository.deleteById(id);
   }

}