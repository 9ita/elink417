package com.eactive.eai.rms.data.entity.onl.submessage;

import com.eactive.eai.data.entity.onl.submessage.QSubMessageInfo;
import com.eactive.eai.data.entity.onl.submessage.QSubMessageItem;
import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.jpa.AbstractDataService;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SubMessageInfoService extends AbstractDataService<SubMessageInfo, String, SubMessageInfoEMSRepository> {

    public Page<SubMessageInfo> findAll(Pageable pageable, String searchBzwkSvcKeyName) {
        QSubMessageInfo qSubMessageInfo = QSubMessageInfo.subMessageInfo;
        BooleanBuilder predicate = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchBzwkSvcKeyName)) {
            predicate.and(qSubMessageInfo.bzwksvckeyname.containsIgnoreCase(searchBzwkSvcKeyName));
        }

        pageable.getSort().and(Sort.by("bzwksvckeyname"));
        return repository.findAll(predicate, pageable);
    }

    public Page<SubMessageInfo> findAll(Pageable pageable, String searchBzwkSvcKeyName, String searchConvertedIfId) {
        QSubMessageInfo qSubMessageInfo = QSubMessageInfo.subMessageInfo;
        QSubMessageItem qSubMessageItem = QSubMessageItem.subMessageItem;
        BooleanBuilder predicate = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchBzwkSvcKeyName)) {
            predicate.and(qSubMessageInfo.bzwksvckeyname.containsIgnoreCase(searchBzwkSvcKeyName));
        }

        if (StringUtils.isNotBlank(searchConvertedIfId)) {
            predicate.and(qSubMessageItem.columnvalue.containsIgnoreCase(searchConvertedIfId));
        }

        JPAQuery<SubMessageInfo> query = getJPAQueryFactory()
                .selectFrom(qSubMessageInfo)
                .leftJoin(qSubMessageItem)
                .on(
                        qSubMessageInfo.bzwksvckeyname
                                .eq(qSubMessageItem.id.bzwksvckeyname)
                                .and(qSubMessageItem.id.columnname.eq("Common.IF_ID"))
                )
                .where(predicate);

        return findAll(query, pageable);
    }

    private Page<SubMessageInfo> findAll(JPAQuery<SubMessageInfo> query, Pageable pageable) {

        if (pageable.isUnpaged()) {
            // For Excel
            return new PageImpl<>(query.fetch());
        } else {
            long total = query.fetchCount();
            List<SubMessageInfo> results = query
                    .offset(pageable.getOffset())
                    .limit(pageable.getPageSize())
                    .fetch();
            return new PageImpl<>(results, pageable, total);
        }

    }

    public Iterable<SubMessageInfo> findAll(String searchBzwkSvcKeyName) {
        return repository.findAll(QSubMessageInfo.subMessageInfo.bzwksvckeyname.containsIgnoreCase(searchBzwkSvcKeyName));
    }

}
