package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.rms.ext.kakaocard.watchtower.man.AdapterStatusCurrentUI;
import com.eactive.eai.rms.ext.kakaocard.watchtower.man.AdapterStatusCurrentUISearch;
import com.eactive.eai.rms.onl.common.service.EaiServerInfoService;
import com.eactive.eai.rms.onl.server.repository.Repository;
import com.eactive.eai.rms.onl.vo.AdaptersStatusVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdapterStatusServiceKakao {

    @Autowired
    private EaiServerInfoService eaiServerInfoService;

    @Autowired
    private AdapterStatusDAO adapterStatusDAO;

    @Autowired
    @Qualifier("repository")
    private Repository monitorRepository;

    @Autowired
    @Qualifier("clusteredScheduler")
    private Scheduler clusteredScheduler;

    /**
     * [Expecting]
     *                                                  fgwSvr11, false
     * (_AA0_IN_NET_AsS{12345_B100}, "AdapterDesc"), 〈	fgwSvr12, true
     *                                                  fgwSvr21, false
     *                                                  fgwSvr22, false
     */
    public Map<AdapterGroupKey, Map<String, Boolean>> getCurrentStatus() {
        Map<AdapterGroupKey, Map<String, Boolean>> result = new HashMap<>();

        List<Map<String, String>> fepIpList = eaiServerInfoService.getEaiServerIpList();
        List<Map<String, String>> adapterNameDesc = adapterStatusDAO.selectAdapterNameDesc();
        Set<AdapterGroupKey> adapterGroupNameDescSet = adapterNameDesc.stream().map(row -> new AdapterGroupKey(row.get("ADPTRBZWKGROUPNAME"), row.get("ADPTRBZWKGROUPDESC"))).collect(Collectors.toSet());

        for (Map<String, String> map : fepIpList) {

            String host = map.get("HOSTNAME");
            String instance = map.get("EAISVRINSTNM");

            /**
             * ONLWeb에서 지속적으로 송신하여 저장된 AdapterStatus의 정보
             */
            AdaptersStatusVO adapterVo = (AdaptersStatusVO) monitorRepository.getMonitorData(host, instance, AdaptersStatusVO.class.getName());

            if (adapterVo == null) {
                log.warn(host + ":" + instance + " / AdaptersStatusVO is null.");
                continue;
            }

            Map<String, Boolean> instanceAdaptersStatus = adapterVo.getAdaptersStatus();

            log.debug("monitorRepository.AdaptersStatusVO=" + instanceAdaptersStatus.toString());

            Map<AdapterGroupKey, Boolean> adapterDescMapping = instanceAdaptersStatus.entrySet().stream().map(entry -> {
                AdapterGroupKey findDesc = adapterGroupNameDescSet.stream().filter(registered -> registered.getAdapterGroupName().equals(entry.getKey())).findAny().orElse(new AdapterGroupKey(entry.getKey(), "매핑정보없음"));
                return new AbstractMap.SimpleEntry<>(findDesc, entry.getValue());
            }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            for (Map.Entry<AdapterGroupKey, Boolean> entry : adapterDescMapping.entrySet()) {
                if (entry.getKey().getAdapterGroupName().contains("NET")) {
                    Map<String, Boolean> extBizStatusItem = new HashMap<>();
                    extBizStatusItem.put(instance, entry.getValue());

                    Map<String, Boolean> pastMap = result.get(entry.getKey());

                    if (pastMap == null) {
                        result.put(entry.getKey(), extBizStatusItem);
                    } else {
                        pastMap.merge(instance, entry.getValue(), (v1, v2) -> v2);
                        result.put(entry.getKey(), pastMap);
                    }
                }
            }
        }

        return result;
    }

    public List<AdapterStatusCurrentUI> getCurrentStatusForView(AdapterStatusCurrentUISearch uiSearch) {

        final String serviceType = uiSearch.getServiceType();
        final String searchAdapterGroupName = uiSearch.getSearchAdapterGroupName();
        final String searchAdapterGroupDesc = uiSearch.getSearchAdapterGroupDesc();
        final Boolean searchStatus = uiSearch.getSearchStatus();

        try {
            // 1. JobDetail 가져오기
            JobKey jobKey = new JobKey("ADAPTERSTATUSSENDJOB");
            JobDetail jobDetail = clusteredScheduler.getJobDetail(jobKey);

            if (jobDetail == null) {
                throw new RuntimeException("Job 이 등록되지 않음");
            }

            // 3. @PersistJobDataAfterExecution 으로 인해 잡 실행 후 변경된 값 조회
            Map<AdapterGroupKey, Map<String, Boolean>> data = (Map<AdapterGroupKey, Map<String, Boolean>>) jobDetail.getJobDataMap().get(serviceType);

            // 4. 화면에 보여줄 수 있게 변환
            List<AdapterStatusCurrentUI> converted = convert(serviceType, data);

            // 5. 검색조건 대입
            return converted.stream().filter(row -> {
                if (StringUtils.isNotBlank(searchAdapterGroupName)) {
                    if (!row.getAdapterGroupName().contains(searchAdapterGroupName)) {
                        return false;
                    }
                }
                if (StringUtils.isNotBlank(searchAdapterGroupDesc)) {
                    if (!row.getAdapterGroupDesc().contains(searchAdapterGroupDesc)) {
                        return false;
                    }
                }
                if (searchStatus != null) {
                    if (!row.getStatus().equals(searchStatus)) {
                        return false;
                    }
                }
                return true;
            }).collect(Collectors.toList());

        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
    }

    public List<AdapterStatusCurrentUI> convert(
            String serviceType,
            Map<AdapterGroupKey, Map<String, Boolean>> adapterStatusMap
    ) {
        if (adapterStatusMap == null) {
            return new ArrayList<>();
        }
        return adapterStatusMap.entrySet().stream()
                // entry: (AdapterGroupKey, Map<String, Boolean>)
                .flatMap(entry -> {
                    AdapterGroupKey key = entry.getKey();
                    // Map<String, Boolean> -> (instanceName, status)
                    Map<String, Boolean> instanceMap = entry.getValue();

                    return instanceMap.entrySet().stream()
                            .map(instanceEntry ->
                                    AdapterStatusCurrentUI.builder()
                                            .datasourceName(serviceType)
                                            .adapterGroupName(key.getAdapterGroupName())
                                            .adapterGroupDesc(key.getAdapterGroupDesc())
                                            .instanceName(instanceEntry.getKey())
                                            .status(instanceEntry.getValue())
                                            .build()
                            );
                })
                .collect(Collectors.toList());
    }

}
