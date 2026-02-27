package com.eactive.eai.common.inflow.loader;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.inflow.InflowControl;
import com.eactive.eai.data.entity.onl.inflow.InflowControlId;
import com.eactive.eai.data.entity.onl.inflow.QInflowControl;
import com.eactive.eai.data.jpa.AbstractDataLoader;
import com.querydsl.core.types.dsl.BooleanExpression;

@Service
@Transactional
public class InflowControlLoader extends AbstractDataLoader<InflowControl, InflowControlId, InflowControlLoaderRepository> {

	public Iterable<InflowControl> findByConditions(String type, String name) {
		QInflowControl q = QInflowControl.inflowControl;
		BooleanExpression expression = q.id.type.eq(type);

		if (StringUtils.isNotBlank(name)) {
			expression = expression.and(q.id.name.eq(name));
		}
		Sort sort = Sort.by("id.name").and(Sort.by("useyn"));
		return repository.findAll(expression, sort);
//		return repository.findAll(expression, Sort.by("id.name", "useyn"));
	}

}
