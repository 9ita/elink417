package com.eactive.eai.rms.onl.audit.adapter.map;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.eactive.eai.data.entity.onl.adapter.AdapterPropGroup;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.rms.onl.audit.adapter.ui.AdapterPropGroupAuditUI;

@Mapper(config = BaseMapperConfig.class)
public interface AdapterPropGroupAuditUIMapperWithoutChild {

	@Mapping(source = "adapterProps", target = "adapterProps", ignore = true)
	public abstract AdapterPropGroupAuditUI toVo(AdapterPropGroup entity);
}
