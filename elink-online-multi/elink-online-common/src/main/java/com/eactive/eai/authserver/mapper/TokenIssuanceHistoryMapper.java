package com.eactive.eai.authserver.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.authserver.vo.TokenIssuanceHistoryVO;
import com.eactive.eai.data.entity.onl.authserver.TokenIssuanceHistoryEntity;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TokenIssuanceHistoryMapper extends GenericMapper<TokenIssuanceHistoryVO, TokenIssuanceHistoryEntity> {
	@Override
	TokenIssuanceHistoryEntity toEntity(TokenIssuanceHistoryVO vo);
}
