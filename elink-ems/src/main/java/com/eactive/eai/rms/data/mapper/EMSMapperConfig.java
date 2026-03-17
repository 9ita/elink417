package com.eactive.eai.rms.data.mapper;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.data.mapper.QualifiedMappers;

@MapperConfig(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {
		QualifiedMappers.class }, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface EMSMapperConfig {

}
