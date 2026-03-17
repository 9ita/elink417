package com.eactive.eai.rms.onl.transaction.tracking.mapper;

import com.eactive.eai.data.entity.onl.logger.HttpAdapterExtraLog;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;

import com.eactive.eai.rms.common.util.StringUtils;
import com.eactive.eai.rms.onl.transaction.tracking.ui.HttpAdapterExtraHeaderUI;
import com.eactive.eai.rms.onl.transaction.tracking.ui.HttpAdapterExtraLogUI;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Mapper(config = BaseMapperConfig.class)
public abstract class HttpAdapterExtraLogUIMapper implements GenericMapper<HttpAdapterExtraLogUI, HttpAdapterExtraLog> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Mapping(source = "id.guid", target = "guid")
    @Mapping(source = "id.serviceProcessNumber", target = "serviceProcessNumber")
    public abstract HttpAdapterExtraLogUI toVo(HttpAdapterExtraLog entity);

    @Override
    @InheritInverseConfiguration
    public abstract HttpAdapterExtraLog toEntity(HttpAdapterExtraLogUI vo);

    @AfterMapping
    public void entityToVo(@MappingTarget HttpAdapterExtraLogUI vo, HttpAdapterExtraLog entity) {
        if (StringUtils.isNotBlank(entity.getHeaderContent())) {
            try {
                List<HttpAdapterExtraHeaderUI> list = objectMapper.readValue(entity.getHeaderContent(), new TypeReference<List<HttpAdapterExtraHeaderUI>>() {});
                vo.setHeaderList(list);
            } catch (JsonProcessingException e) {
                vo.setHeaderList(new ArrayList<HttpAdapterExtraHeaderUI>() {{
                    add(new HttpAdapterExtraHeaderUI("error", "parse error"));
                }});
                log.warn("json text parse failed.", e);
            }
        }
    }

}
