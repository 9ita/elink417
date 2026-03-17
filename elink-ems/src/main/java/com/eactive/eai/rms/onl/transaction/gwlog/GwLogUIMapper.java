package com.eactive.eai.rms.onl.transaction.gwlog;

import com.eactive.eai.rms.onl.transaction.gwlog.GwLogUI;
import com.eactive.eai.data.entity.onl.logger.GatewayLog;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = BaseMapperConfig.class)
public abstract class GwLogUIMapper implements GenericMapper<GwLogUI, GatewayLog> {
    @Mapping(source ="id.weekday" ,target ="weekday" )
    @Mapping(source ="id.msgYms" ,target ="msgYms" )
    @Mapping(source ="id.appCode" ,target ="appCode" )
    @Mapping(source ="id.uuid" ,target ="uuid" )
    @Mapping(source ="id.logSeq" ,target ="logSeq" )
    @Mapping(source ="adapterName" ,target ="adapterName" )
    @Mapping(source ="sendRecv" ,target ="sendRecv" )
    @Mapping(source ="instanceName" ,target ="instanceName" )
    @Mapping(source ="encode" ,target ="encode" )
    @Mapping(source ="dataContext" ,target ="dataContext" )
    @Mapping(source = "errMsg", target = "errMsg")
    @Mapping(source = "msgKey", target = "msgKey")
    @Mapping(source = "traceKey", target = "traceKey")

    @Override
    public abstract GwLogUI toVo(GatewayLog entity);

    @InheritInverseConfiguration
    @Override
    public abstract GatewayLog toEntity(GwLogUI vo);
}
