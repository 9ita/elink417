package com.eactive.eai.authoutbound.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.authoutbound.OutboundTokenIssuanceHistoryVo;
import com.eactive.eai.data.entity.onl.authoutbound.OutboundTokenIssuanceHistory;
import com.eactive.eai.data.mapper.GenericMapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OutboundTokenIssuanceHistoryMapper
		extends GenericMapper<OutboundTokenIssuanceHistoryVo, OutboundTokenIssuanceHistory> {
	@Override
	OutboundTokenIssuanceHistory toEntity(OutboundTokenIssuanceHistoryVo vo);
}