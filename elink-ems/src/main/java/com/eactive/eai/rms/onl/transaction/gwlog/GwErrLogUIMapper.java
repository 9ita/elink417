package com.eactive.eai.rms.onl.transaction.gwlog;

import com.eactive.eai.data.entity.onl.logger.GatewayErrorLog;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = BaseMapperConfig.class)
public abstract class GwErrLogUIMapper implements GenericMapper<GwErrLogUI, GatewayErrorLog> {
    @Mapping(source ="id.weekday" ,target ="weekday" )
    @Mapping(source ="id.msgYms" ,target ="msgYms" )
    @Mapping(source ="id.appCode" ,target ="appCode" )
    @Mapping(source ="id.uuid" ,target ="uuid" )
    @Mapping(source ="id.logSeq" ,target ="logSeq" )
    @Mapping(source ="adapterName" ,target ="adapterName" )
    @Mapping(source ="sendRecv" ,target ="sendRecv" )
    @Mapping(source ="instanceName" ,target ="instanceName" )
    @Mapping(source ="encode" ,target ="encode" )
    @Mapping(source = "errMsg", target = "errMsg")
    @Mapping(source = "msgKey", target = "msgKey")
    @Mapping(source = "traceKey", target = "traceKey")

    @Override
    public abstract GwErrLogUI toVo(GatewayErrorLog entity);

    @InheritInverseConfiguration
    @Override
    public abstract GatewayErrorLog toEntity(GwErrLogUI vo);
}
