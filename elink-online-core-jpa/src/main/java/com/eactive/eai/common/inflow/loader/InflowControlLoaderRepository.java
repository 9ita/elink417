package com.eactive.eai.common.inflow.loader;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.inflow.InflowControl;
import com.eactive.eai.data.entity.onl.inflow.InflowControlId;
import com.eactive.eai.data.jpa.BaseRepository;

interface InflowControlLoaderRepository extends DataLoaderRepository<InflowControl>,
		BaseRepository<InflowControl, InflowControlId>, QuerydslPredicateExecutor<InflowControl> {

}
