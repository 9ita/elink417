package com.eactive.eai.common.lifecycle.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.common.lifecycle.LifecycleVO;
import com.eactive.eai.data.entity.onl.lifecycle.LifeCycle;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LifeCycleMapper extends GenericMapper<LifecycleVO, LifeCycle> {

	@Mapping(source = "lifecyclclsname", target = "lifecycleClass")
	@Mapping(source = "lifecyclusedstcd", target = "lifeCyclUseDstcd")
	@Mapping(source = "lodinseq", target = "loadSequence")
	@Override
	LifecycleVO toVo(LifeCycle entity);
}
