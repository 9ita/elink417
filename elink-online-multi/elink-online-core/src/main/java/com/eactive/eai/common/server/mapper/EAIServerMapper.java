package com.eactive.eai.common.server.mapper;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.common.server.EAIServerVO;
import com.eactive.eai.data.entity.onl.server.EAIServer;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EAIServerMapper extends GenericMapper<EAIServerVO, EAIServer> {

	@Mapping(source = "eaisevrinstncname", target = "name")
	@Mapping(source = "eaisevrip", target = "address")
	@Mapping(source = "sevrlsnportname", target = "port")
	@Mapping(source = "flovrsevrname", target = "failoverSvr")
	@Mapping(source = "hostname", target = "hostName")
	@Mapping(source = "cloudrouterurl", target = "routerUrl")
	@Override
	EAIServerVO toVo(EAIServer entity);

	@InheritInverseConfiguration
	@Override
	EAIServer toEntity(EAIServerVO vo);

}
