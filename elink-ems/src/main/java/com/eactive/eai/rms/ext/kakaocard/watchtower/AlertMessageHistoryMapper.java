package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.data.entity.man.adapterstatus.AdapterStatusSendHistory;
import org.mapstruct.Mapper;

@Mapper(config = BaseMapperConfig.class)
public interface AlertMessageHistoryMapper extends GenericMapper<KakaoAlertMessageSendEvent, AdapterStatusSendHistory> {

}
