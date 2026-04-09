package com.eactive.eai.rms.onl.manage.authserver.client;

import org.mapstruct.BeanMapping;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.data.entity.onl.authserver.ClientEntity;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClientUIMapper extends GenericMapper<ClientUI, ClientEntity> {

	@Override
	@Mapping(source = "clientid", target = "clientId")
	@Mapping(source = "allowedips", target = "allowedIps")
	@Mapping(source = "clientname", target = "clientName")
	@Mapping(source = "clientsecret", target = "clientSecret")
	@Mapping(source = "authorizationgranttypes", target = "grantTypes")
	@Mapping(source = "modifiedby", target = "modifiedBy")
	@Mapping(source = "modifiedat", target = "modifiedOn")
	@Mapping(source = "redirecturis", target = "redirectUri")
	@Mapping(source = "cryptokey", target = "securityKey")
	@Mapping(target = "accessTokenValiditySeconds", ignore = true)
	@Mapping(target = "refreshTokenValiditySeconds", ignore = true)
	@Mapping(target = "resourceIds", ignore = true)
	@Mapping(target = "autoApprove", ignore = true)
	@Mapping(target = "authorities", ignore = true)
	@Mapping(source = "scopes", target = "scope")
	@Mapping(source = "eaibzwkdstcd", target = "eaibzwkdstcd")
	@Mapping(source = "osidinstino", target = "osidinstino")
	
	ClientUI toVo(ClientEntity entity);

	@Override
	@InheritInverseConfiguration
	ClientEntity toEntity(ClientUI vo);

	@InheritInverseConfiguration
	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	void updateToEntity(ClientUI clientUI, @MappingTarget ClientEntity clientEntity);

}
