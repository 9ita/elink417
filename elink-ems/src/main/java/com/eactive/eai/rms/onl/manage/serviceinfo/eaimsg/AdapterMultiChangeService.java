package com.eactive.eai.rms.onl.manage.serviceinfo.eaimsg;

import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupService;
import com.eactive.eai.rms.data.entity.onl.eaimsg.EAIMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
public class AdapterMultiChangeService {

    private final EAIMessageService eaiMessageService;
    private final AdapterGroupService adapterGroupService;

    @Transactional
    public void changeTargetAdapter(String[] eaiSvcNames, String targetAdapter) {

        for (String eaiSvcName : eaiSvcNames) {
            /* Validations */
            // 1. 인터페이스 없음
            EAIMessageEntity entity = eaiMessageService.findById(eaiSvcName)
                    .orElseThrow(() -> new EntityNotFoundException(eaiSvcName + " 인터페이스가 조회되지 않습니다."));
            // 2. 인터페이스 서비스 메세지 없음
            if (entity.getServiceMessages() == null || entity.getServiceMessages().isEmpty()) {
                throw new EntityNotFoundException("인터페이스 서비스 메세지 목록(HE02)이 조회되지 않습니다.");
            }
            // 3. 어댑터 그룹 없음
            adapterGroupService.findById(targetAdapter)
                    .orElseThrow(() -> new EntityNotFoundException(targetAdapter + " 어댑터가 조회되지 않습니다."));

            /* Update */
            entity.getServiceMessages().get(0).setPsvsysadptrbzwkgroupname(targetAdapter);
            eaiMessageService.save(entity);
        }

    }

}
