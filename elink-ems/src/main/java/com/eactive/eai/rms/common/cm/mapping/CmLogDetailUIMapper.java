package com.eactive.eai.rms.common.cm.mapping;

import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.common.cm.ui.CmLogDetailUI;
import com.eactive.eai.rms.data.entity.man.cm.CmLogDetailEntity;

import org.mapstruct.*;

@Mapper(config = BaseMapperConfig.class)
public abstract class CmLogDetailUIMapper implements GenericMapper<CmLogDetailUI, CmLogDetailEntity> {

   @Override
   @Mapping(source = "id.guid", target = "guid")

   @Mapping(source = "id.resourcePath", target = "resource_path")
   @Mapping(source = "id.resourceName", target = "resource_name")
   @Mapping(source = "resourceContent", target = "resource_content")
   public abstract CmLogDetailUI toVo(CmLogDetailEntity entity);

   @InheritInverseConfiguration(name = "toVo")
   @Override
   @Mapping(source = "guid", target = "id.guid")
   @Mapping(source = "resource_path", target = "id.resourcePath")
   @Mapping(source = "resource_name", target = "id.resourceName")
   @Mapping(source = "resource_content", target = "resourceContent")
   public abstract CmLogDetailEntity toEntity(CmLogDetailUI vo);
}