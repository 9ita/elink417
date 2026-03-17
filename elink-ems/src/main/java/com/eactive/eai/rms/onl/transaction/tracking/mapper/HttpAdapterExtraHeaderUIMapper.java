//package com.eactive.eai.rms.onl.transaction.tracking.mapper;
//
//import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraHeader;
//import com.eactive.eai.data.mapper.BaseMapperConfig;
//import com.eactive.eai.data.mapper.GenericMapper;
//
//import com.eactive.eai.rms.onl.transaction.tracking.ui.HttpAdapterExtraHeaderUI;
//import org.mapstruct.InheritInverseConfiguration;
//import org.mapstruct.Mapper;
//import org.mapstruct.Mapping;
//
//@Mapper(config = BaseMapperConfig.class)
//public interface HttpAdapterExtraHeaderUIMapper extends GenericMapper<HttpAdapterExtraHeaderUI, HttpAdapterExtraHeader> {
//
//    @Override
//    @Mapping(source = "id.name", target = "name")
//    HttpAdapterExtraHeaderUI toVo(HttpAdapterExtraHeader entity);
//
//    @Override
//    @InheritInverseConfiguration
//    HttpAdapterExtraHeader toEntity(HttpAdapterExtraHeaderUI vo);
//}