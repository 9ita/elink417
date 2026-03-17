package com.eactive.eai.rms.onl.manage.serviceinfo.submessage;

import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItem;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import org.mapstruct.*;

@Mapper(config = BaseMapperConfig.class, uses = SubMessageItemUIMapper.class)
public abstract class SubMessageUIMapper implements GenericMapper<SubMessageUI, SubMessageInfo> {

	@Mapping(source = "bzwksvckeyname", target = "bzwkSvcKeyName")
	@Override
	public abstract SubMessageUI toVo(SubMessageInfo entity);

	@InheritInverseConfiguration
	@Override
	public abstract SubMessageInfo toEntity(SubMessageUI vo);

	@AfterMapping
	public void mapAfterToVo(SubMessageInfo entity, @MappingTarget SubMessageUI ui) {
		if (entity.getSubMessageItems() != null && !entity.getSubMessageItems().isEmpty()) {
			SubMessageItem ifIdForDisplay = entity.getSubMessageItems().stream().filter(item -> item.getId().getColumnname().equals("Common.IF_ID")).findAny().orElse(null);
			if (ifIdForDisplay != null) {
				ui.setInterfaceIdForDisplay(ifIdForDisplay.getColumnvalue());
			}
		}
	}

}
