package com.eactive.eai.rms.data.entity.man.cm;

import com.eactive.eai.rms.common.cm.ui.CmLogUISearch;
import com.eactive.eai.rms.data.jpa.AbstractEMSDataSerivce;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
public class CmLogDetailEntityService extends AbstractEMSDataSerivce<CmLogDetailEntity, CmLogDetailEntityId, CmLogDetailRepository> {

   public Page<CmLogDetailEntity> selectList(CmLogUISearch cmLogUISearch, Pageable pageable) {

      BooleanBuilder predicate = createSelectListPredicate(cmLogUISearch);
      return repository.findAll(predicate, pageable);
   }

   private JPAQuery<CmLogDetailEntity> createBaseQuery(CmLogUISearch cmLogUISearch) {
      QCmLogDetailEntity qCmLogDetailEntity = QCmLogDetailEntity.cmLogDetailEntity;

      BooleanBuilder predicate = createSelectListPredicate(cmLogUISearch);

      return getJPAQueryFactory()
              .select(qCmLogDetailEntity)
              .from(qCmLogDetailEntity)
              .where(predicate);
   }

   public BooleanBuilder createSelectListPredicate(CmLogUISearch cmLogUISearch) {
      QCmLogEntity qCmLogEntity = QCmLogEntity.cmLogEntity;
      QCmLogDetailEntity qCmLogDetailEntity = QCmLogDetailEntity.cmLogDetailEntity;
      BooleanBuilder predicate = new BooleanBuilder();

      predicate.and( qCmLogDetailEntity.id.guid.eq( cmLogUISearch.getGuid() ) );

      if(StringUtils.isNotBlank(cmLogUISearch.getSearchResourceType())) {
         predicate.and( qCmLogDetailEntity.id.resourcePath.containsIgnoreCase( cmLogUISearch.getSearchResourceType() ) );
      }

      if(StringUtils.isNotBlank(cmLogUISearch.getSearchResourceName())) {
         predicate.and( qCmLogDetailEntity.id.resourceName.containsIgnoreCase( cmLogUISearch.getSearchResourceName() ) );
      }

      return predicate;
   }

}