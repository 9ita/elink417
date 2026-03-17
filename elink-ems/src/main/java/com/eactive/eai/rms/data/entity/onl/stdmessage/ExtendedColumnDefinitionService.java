package com.eactive.eai.rms.data.entity.onl.stdmessage;

import java.util.ArrayList;
import java.util.List;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.jpa.AbstractDataService;
import com.querydsl.core.types.dsl.BooleanExpression;

@Service
@Transactional
public class ExtendedColumnDefinitionService
		extends AbstractDataService<ExtendedColumnDefinition, String, ExtendedColumnDefinitionRepository> {

	public Iterable<ExtendedColumnDefinition> findKeys() {
		QExtendedColumnDefinition qExtendedColumnDefinition = QExtendedColumnDefinition.extendedColumnDefinition;
		return repository.findAll(qExtendedColumnDefinition.isKey.eq("Y"), qExtendedColumnDefinition.orderSeq.asc());
	}

	@Override
	public List<ExtendedColumnDefinition> findAll() {
		QExtendedColumnDefinition q = QExtendedColumnDefinition.extendedColumnDefinition;
		List<ExtendedColumnDefinition> list = new ArrayList<>();
		repository.findAll(q.orderSeq.asc()).iterator().forEachRemaining(list::add);
		return list;
	}

	public Page<ExtendedColumnDefinition> findAll(Pageable pageable, String searchColumnName, String searchColumnDesc) {
		QExtendedColumnDefinition qExtendedColumnDefinition = QExtendedColumnDefinition.extendedColumnDefinition;

		BooleanExpression predicate = qExtendedColumnDefinition.isNotNull();
		if (StringUtils.isNotBlank(searchColumnName)) {
			predicate = predicate.and(qExtendedColumnDefinition.columnName.containsIgnoreCase(searchColumnName));
		}

		if (StringUtils.isNotBlank(searchColumnDesc)) {
			predicate = predicate.and(qExtendedColumnDefinition.columnDesc.containsIgnoreCase(searchColumnDesc));
		}

		JPAQuery<?> query = getJPAQueryFactory().from(qExtendedColumnDefinition);

		long totalCount = query.select(qExtendedColumnDefinition.count()).fetchOne();

		if (pageable.isPaged()) {
			query.limit(pageable.getPageSize()).offset(pageable.getOffset());
		}

		List<ExtendedColumnDefinition> list = query
				.select(qExtendedColumnDefinition)
				.where(predicate)
				.orderBy(qExtendedColumnDefinition.orderSeq.asc())
				.fetch();

		return new PageImpl<>(list, pageable, totalCount);
	}



	// tseaihs03에서 columndefault 값이 null이 아닌 항목을 조회
	public Iterable<ExtendedColumnDefinition> findAllExceptColumnDefaultNotNull() {
		QExtendedColumnDefinition qExtendedColumnDefinition = QExtendedColumnDefinition.extendedColumnDefinition;

		BooleanExpression predicate = qExtendedColumnDefinition.isNotNull();
		predicate = predicate.and(qExtendedColumnDefinition.columnDefault.isNotNull());

		return repository.findAll(predicate);
	}
}
