package com.eactive.eai.rms.ext.kakaocard.watchtower.man;

import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.data.entity.man.adapterstatus.AdapterStatusSendHistory;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperConfig.class)
public interface AdapterStatusSendHistoryMapper extends GenericMapper<AdapterStatusSendHistoryUI, AdapterStatusSendHistory> {

}
