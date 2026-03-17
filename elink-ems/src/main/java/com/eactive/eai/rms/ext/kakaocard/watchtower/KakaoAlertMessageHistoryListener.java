package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.rms.data.entity.man.adapterstatus.AdapterStatusSendHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KakaoAlertMessageHistoryListener {

    private final AdapterStatusSendHistoryService adapterStatusSendHistoryService;

    private final AlertMessageHistoryMapper messageHistoryMapper;

    @Async
    @EventListener
    public void insertHistory(KakaoAlertMessageSendEvent event) {
        adapterStatusSendHistoryService.save(messageHistoryMapper.toEntity(event));
    }

}
