package com.eactive.eai.common.errorcode.mapper;

import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.common.errorcode.ErrorCodeVO;
import com.eactive.eai.data.entity.onl.errorcode.ErrorCode;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ErrorCodeMapper extends GenericMapper<ErrorCodeVO, ErrorCode> {

	@Mapping(source = "msg", target = "msgKey")
	@Mapping(source = "msgctnt", target = "msgTxt")
	@Mapping(source = "treatmatrctnt", target = "msgEtc")
	@Override
	ErrorCodeVO toVo(ErrorCode entity);

	@InheritInverseConfiguration
	ErrorCode toEntity(ErrorCodeVO vo);
}
