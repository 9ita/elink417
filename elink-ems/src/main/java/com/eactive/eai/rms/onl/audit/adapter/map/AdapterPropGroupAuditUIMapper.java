package com.eactive.eai.rms.onl.audit.adapter.map;

import org.mapstruct.Mapper;

import com.eactive.eai.data.entity.onl.adapter.AdapterPropGroup;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.onl.audit.adapter.ui.AdapterPropGroupAuditUI;

@Mapper(config = BaseMapperConfig.class, uses = {AdapterPropAuditUIMapper.class})
public interface AdapterPropGroupAuditUIMapper extends GenericMapper<AdapterPropGroupAuditUI, AdapterPropGroup> {

	@Override
	AdapterPropGroupAuditUI toVo(AdapterPropGroup entity);

	@Override
	AdapterPropGroup toEntity(AdapterPropGroupAuditUI vo);
}
