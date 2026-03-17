package com.eactive.eai.rms.onl.manage.adapter.adapter.mapper;

import org.mapstruct.Mapper;

import com.eactive.eai.data.entity.onl.adapter.AdapterPropGroup;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.onl.manage.adapter.adapter.ui.AdapterPropGroupUI;

@Mapper(config = BaseMapperConfig.class, uses = { AdapterPropUIMapper.class })
public interface AdapterPropGroupUIMapper extends GenericMapper<AdapterPropGroupUI, AdapterPropGroup> {

	@Override
	AdapterPropGroupUI toVo(AdapterPropGroup entity);

	@Override
	AdapterPropGroup toEntity(AdapterPropGroupUI vo);

}
