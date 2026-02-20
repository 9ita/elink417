package com.eactive.eai.authoutbound.mapper;

import com.eactive.eai.authoutbound.OutboundOAuthCredentialVo;
import com.eactive.eai.common.pushinfo.PushInfoVO;
import com.eactive.eai.data.entity.onl.authoutbound.OutboundOAuthCredential;
import com.eactive.eai.data.entity.onl.pushinfo.PushInfo;
import com.eactive.eai.data.mapper.GenericMapper;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OutboundOAuthCredentialMapper extends GenericMapper<OutboundOAuthCredentialVo, OutboundOAuthCredential> {

    @Override
    OutboundOAuthCredentialVo toVo(OutboundOAuthCredential outboundOAuthCredential);
}
