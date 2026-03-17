package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 여러 인스턴스에서의 동작을 위해 JobDataMap을 공용Cache 처럼 사용합니다.
 * JobDataMap은 CurrentAdapterStatus의 저장소이며, 다음 Job 실행 시 이 정보는 PastAdapterStatus로 활용됩니다.
 *
 * PastStatus와 CurrentStatus를 비교하여, 완전 새로운 AdapterGroup정보는 송신 하지 않고, Past에 같은 Group명이 있을 시 비교를 시작합니다.
 * 비교 시, Instance 단순 상태 변경은 WARN 레벨 송신, Group 상태 변경은 CRIT 으로 송신합니다.
 *
 * Instance 단순 상태 변경 (WARN)
 * 1. Past에선 감지되지 않았던 Instance가 Current에서 감지되었을 때 (Added)
 * 2. Past에서 감지되었던 Instance가 Current에서 감지되지 않았을 때 (Deleted)
 * 3. Past에서 감지되었던 Instance의 상태가 Current Instance에서 변경되었을 때 (Changed)
 *
 * Group 상태 변경 (CRIT)
 * 1. Past에서 감지되지 않았던 Group이 Current에서 감지되었을 때 (Added)
 * 2. Past에서 감지되었던 Group이 Current에서 감지되지 않았을 때 (Deleted)
 * 3. Past에서 감지되었던 Group의 상태가 Current Group에서 변경되었을 때 (Changed)
 *
 */
@Slf4j
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
public class AdapterStatusSendJob implements Job {

    private static final String ALERT_SERVICE_NAME = "ALERT_SERVICE_NAME";

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        log.info("AdapterStatusSendJob] START!!!");

        try {
            String kakaoAlertServiceName = jobExecutionContext.getMergedJobDataMap().getString(ALERT_SERVICE_NAME);
            String watchtowerChannel = "";

            final AdapterStatusServiceKakao adapterStatusService = ApplicationContextProvider.getContext().getBean(AdapterStatusServiceKakao.class);

            List<DataSourceType> dataSourceTypeList = new ArrayList<>();
            dataSourceTypeList.add(DataSourceTypeManager.getDataSourceType("FGW"));
            dataSourceTypeList.add(DataSourceTypeManager.getDataSourceType("CGW"));

            for (DataSourceType dt : dataSourceTypeList) {

                if (dt == null) {
                    continue;
                }

                try {

//                    final KakaoAlertCommonParams params = new KakaoAlertCommonParams();
//                    List<KakaoAlertClient> kakaoAlertClients = new ArrayList<>();
//
//                    DataSourceContextHolder.setDataSourceType(dt);
//                    final String statusMapKey = dt.getName();
//
//                    Map<AdapterGroupKey, Map<String, Boolean>> currentStatus = adapterStatusService.getCurrentStatus();
//                    Object pastStatusObj = jobExecutionContext.getMergedJobDataMap().get(statusMapKey);
//
//                    log.info("PAST[{}]", pastStatusObj);
//                    log.info("CURRENT[{}]", currentStatus);
//
//                    List<AlertMessage> warnings = compare(pastStatusObj, currentStatus, "WARN");
//                    List<AlertMessage> critical = compare(pastStatusObj, currentStatus, "CRIT");
//
//                    params.setHostname(HostUtils.getHostname());
//                    params.setIp(HostUtils.getIp());
//                    params.setInstanceId(System.getProperty("inst.Name"));
//                    params.setDataSourceName(statusMapKey);
//                    params.setAlertTitle("어댑터 연결정보 변경");
//
//                    if( "COCO".equals(kakaoAlertServiceName) ){
//                        watchtowerChannel = "";
//                        params.setChannelKey("card_fep_alert");
//                        params.setAlertClientType("COCO");
//                        KakaoCardAlertHedwig kakaoCardAlertHedwig = ApplicationContextProvider.getContext().getBean(KakaoCardAlertHedwig.class);
//                        kakaoCardAlertHedwig.initialize();
//                        kakaoAlertClients.add(kakaoCardAlertHedwig);
//                    } else if( "WATCHTOWER".equals(kakaoAlertServiceName) ){
//                        String strSystemMode = System.getProperty("eai.systemmode");
//
//                        if( "P".equals(strSystemMode) ){
//                            if( "FGW".equals(statusMapKey) ){
//                                watchtowerChannel = "crd_fgw_all";
//                            } else if( "CGW".equals(statusMapKey) ){
//                                watchtowerChannel = "crd_cgw_all";
//                            }
//                        } else {
//                            watchtowerChannel = "card_if";
//                        }
//
//                        params.setAlertClientType("WATCHTOWER");
//                        KakaoCardAlertWatchTower kakaoCardAlertWatchTower = ApplicationContextProvider.getContext().getBean(KakaoCardAlertWatchTower.class);
//                        kakaoCardAlertWatchTower.initialize();
//                        kakaoAlertClients.add(kakaoCardAlertWatchTower);
//                    }
//
//                    final KakaoCardAlertService kakaoAlertService = new KakaoCardAlertService(kakaoAlertClients);
//
//                    final String watchtowerChannelKey = watchtowerChannel;
//
//                    warnings.forEach(alert -> {
//                        if( "WATCHTOWER".equals(params.getAlertClientType()) ){
//                            params.setChannelKey( watchtowerChannelKey + "_warn" );
//                        }
//                        kakaoAlertService.send(params.getAlertClientType(), params, alert.getFormat(), alert.getStrings());
//                        ApplicationContextProvider.getContext().publishEvent(new KakaoAlertMessageSendEvent(this, statusMapKey, kakaoAlertServiceName, "WARN", alert.getType(), alert.getAdaptergroup(), alert.getInstance(), alert.getStatus(), LocalDateTime.now()));
//                    });
//                    critical.forEach(alert -> {
//                        if( "WATCHTOWER".equals(params.getAlertClientType()) ){
//                            params.setChannelKey( watchtowerChannelKey + "_crit" );
//                        }
//                        kakaoAlertService.send(params.getAlertClientType(), params, alert.getFormat(), alert.getStrings());
//                        ApplicationContextProvider.getContext().publishEvent(new KakaoAlertMessageSendEvent(this, statusMapKey, kakaoAlertServiceName, "CRIT", alert.getType(), alert.getAdaptergroup(), alert.getInstance(), alert.getStatus(), LocalDateTime.now()));
//                    });
//                    jobExecutionContext.getJobDetail().getJobDataMap().putAll(new HashMap<String, Map<AdapterGroupKey, Map<String, Boolean>>>(){{ put(statusMapKey, currentStatus); }});

                } catch (Exception e) {
                    log.error("AdapterStatusSendJob] SKIPPED: Fail to get AdapterStatus", e);
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new JobExecutionException(e);
        }

    }

    private List<AlertMessage> compare(Object pastStatusObj, Map<AdapterGroupKey, Map<String, Boolean>> currentStatus, String level) {
        switch (level) {
            case "WARN":
                return compareInstance(pastStatusObj, currentStatus);
            case "CRIT":
                return compareGroup(pastStatusObj, currentStatus);
            default:
                throw new RuntimeException("Invalid Level: " + level);
        }
    }

    private List<AlertMessage> compareInstance(Object pastStatusObj, Map<AdapterGroupKey, Map<String, Boolean>> currentStatus) {

        final List<AlertMessage> result = new ArrayList<>();

        final String newAddedFormat = "인터페이스 GateWay[%s]에서 어댑터 연결상태 변경이 감지되었습니다.(인스턴스추가) 어댑터 그룹[%s], 어댑터 그룹 설명[%s], GW인스턴스[%s] 현재 STATUS[%s]";
        final String deleted_Format = "인터페이스 GateWay[%s]에서 어댑터 연결상태 변경이 감지되었습니다.(인스턴스삭제) 어댑터 그룹[%s], 어댑터 그룹 설명[%s], GW인스턴스[%s] 과거 STATUS[%s]";
        final String changed_Format = "인터페이스 GateWay[%s]에서 어댑터 연결상태 변경이 감지되었습니다. 어댑터 그룹[%s], 어댑터 그룹 설명[%s], GW인스턴스[%s] 현재 STATUS[%s]";

        DataSourceType currentDt = DataSourceContextHolder.getDataSourceType();

        if (pastStatusObj == null) { // All Current is New Added "Group"
            for (Map.Entry<AdapterGroupKey, Map<String, Boolean>> currentGroupEntry : currentStatus.entrySet()) {
                List<AlertMessage> newAdded = currentGroupEntry.getValue().entrySet().stream()
                        .map(entry -> new AlertMessage(
                                newAddedFormat, "ADDED", currentGroupEntry.getKey().getAdapterGroupName(), entry.getKey(), String.valueOf(entry.getValue()),
                                new String[]{currentDt.getName(), currentGroupEntry.getKey().getAdapterGroupName(), currentGroupEntry.getKey().getAdapterGroupDesc(), entry.getKey(), String.valueOf(entry.getValue())}))
                        .collect(Collectors.toList());
                result.addAll(newAdded);
            }
            return result;
        }

        Map<AdapterGroupKey, Map<String, Boolean>> pastStatus;
        if (pastStatusObj instanceof Map) {
            pastStatus = new HashMap<>();
            pastStatus.putAll((Map<AdapterGroupKey, Map<String, Boolean>>) pastStatusObj);
        } else {
            throw new RuntimeException("pastStatusObj is not Map.");
        }

        for (Map.Entry<AdapterGroupKey, Map<String, Boolean>> currentGroupEntry : currentStatus.entrySet()) {

            Map<String, Boolean> pastValue = pastStatus.put(currentGroupEntry.getKey(), currentGroupEntry.getValue());

            if (pastValue == null) { // New Added "Group"
                List<AlertMessage> newAdded = currentGroupEntry.getValue().entrySet().stream()
                        .map(entry -> new AlertMessage(
                                newAddedFormat, "ADDED", currentGroupEntry.getKey().getAdapterGroupName(), entry.getKey(), String.valueOf(entry.getValue()),
                                new String[]{currentDt.getName(), currentGroupEntry.getKey().getAdapterGroupName(), currentGroupEntry.getKey().getAdapterGroupDesc(), entry.getKey(), String.valueOf(entry.getValue())}))
                        .collect(Collectors.toList());
                result.addAll(newAdded);
                continue;
            }

            List<AlertMessage> newAdded = currentGroupEntry.getValue().entrySet().stream()
                    .filter(curEntry -> !pastValue.containsKey(curEntry.getKey()))
                    .map(entry ->
                            new AlertMessage(newAddedFormat, "ADDED", currentGroupEntry.getKey().getAdapterGroupName(), entry.getKey(), String.valueOf(entry.getValue()),
                                    new String[]{
                                            currentDt.getName(),
                                            currentGroupEntry.getKey().getAdapterGroupName(),
                                            currentGroupEntry.getKey().getAdapterGroupDesc(),
                                            entry.getKey(),
                                            String.valueOf(entry.getValue())}))
                    .collect(Collectors.toList());

            List<AlertMessage> deleted = pastValue.entrySet().stream()
                    .filter(pstEntry -> !currentGroupEntry.getValue().containsKey(pstEntry.getKey()))
                    .map(entry ->
                            new AlertMessage(deleted_Format, "DELETED", currentGroupEntry.getKey().getAdapterGroupName(), entry.getKey(), String.valueOf(entry.getValue()),
                                    new String[]{
                                            currentDt.getName(),
                                            currentGroupEntry.getKey().getAdapterGroupName(),
                                            currentGroupEntry.getKey().getAdapterGroupDesc(),
                                            entry.getKey(),
                                            String.valueOf(entry.getValue())}))
                    .collect(Collectors.toList());

            List<AlertMessage> changed = currentGroupEntry.getValue().entrySet().stream()
                    .filter(curEntry -> pastValue.containsKey(curEntry.getKey()) && !pastValue.get(curEntry.getKey()).equals(curEntry.getValue()))
                    .map(entry ->
                            new AlertMessage(changed_Format, "CHANGED", currentGroupEntry.getKey().getAdapterGroupName(), entry.getKey(), String.valueOf(entry.getValue()),
                                    new String[]{
                                            currentDt.getName(),
                                            currentGroupEntry.getKey().getAdapterGroupName(),
                                            currentGroupEntry.getKey().getAdapterGroupDesc(),
                                            entry.getKey(),
                                            String.valueOf(entry.getValue())}))
                    .collect(Collectors.toList());

            result.addAll(newAdded);
            result.addAll(deleted);
            result.addAll(changed);
        }

        return result;
    }

    private List<AlertMessage> compareGroup(Object pastStatusObj, Map<AdapterGroupKey, Map<String, Boolean>> currentStatus) {

        final List<AlertMessage> result = new ArrayList<>();

        final String newAddedFormat = "인터페이스 GateWay[%s]에서 어댑터그룹 연결상태 변경이 감지되었습니다.(그룹추가) 어댑터 그룹[%s], 어댑터 그룹 설명[%s], 현재 STATUS[%s]";
        final String deleted_Format = "인터페이스 GateWay[%s]에서 어댑터그룹 연결상태 변경이 감지되었습니다.(그룹삭제) 어댑터 그룹[%s], 어댑터 그룹 설명[%s], 과거 STATUS[%s]";
        final String changed_Format = "인터페이스 GateWay[%s]에서 어댑터그룹 연결상태 변경이 감지되었습니다. 어댑터 그룹[%s], 어댑터 그룹 설명[%s], 현재 STATUS[%s]";

        DataSourceType currentDt = DataSourceContextHolder.getDataSourceType();

        if (pastStatusObj == null) {
            for (Map.Entry<AdapterGroupKey, Map<String, Boolean>> currentGroupEntry : currentStatus.entrySet()) {
                boolean currentGroupStatus = currentGroupEntry.getValue().values().stream().anyMatch(Predicate.isEqual(Boolean.TRUE));
                result.add(new AlertMessage(
                        newAddedFormat, "ADDED", currentGroupEntry.getKey().getAdapterGroupName(), "", String.valueOf(currentGroupStatus),
                        new String[]{currentDt.getName(), currentGroupEntry.getKey().getAdapterGroupName(), currentGroupEntry.getKey().getAdapterGroupDesc(), String.valueOf(currentGroupStatus)}));
            }
            return result;
        }

        Map<AdapterGroupKey, Map<String, Boolean>> pastStatus;
        if (pastStatusObj instanceof Map) {
            pastStatus = new HashMap<>();
            pastStatus.putAll((Map<AdapterGroupKey, Map<String, Boolean>>) pastStatusObj);
        } else {
            throw new RuntimeException("pastStatusObj is not Map.");
        }

        List<AlertMessage> newAdded = currentStatus.entrySet().stream()
                .filter(currentGroupEntry -> !pastStatus.containsKey(currentGroupEntry.getKey()))
                .map(currentGroupEntry -> {
                    String status = String.valueOf(getAdapterGroupStatus(currentGroupEntry));
                    return new AlertMessage(newAddedFormat, "ADDED", currentGroupEntry.getKey().getAdapterGroupName(), "", status,
                            new String[]{
                                    currentDt.getName(),
                                    currentGroupEntry.getKey().getAdapterGroupName(),
                                    currentGroupEntry.getKey().getAdapterGroupDesc(),
                                    status
                            });
                })
                .collect(Collectors.toList());

        List<AlertMessage> deleted = pastStatus.entrySet().stream()
                .filter(pastGroupEntry -> !currentStatus.containsKey(pastGroupEntry.getKey()))
                .map(pastGroupEntry -> {
                    String status = String.valueOf(getAdapterGroupStatus(pastGroupEntry));
                    return new AlertMessage(deleted_Format, "DELETED", pastGroupEntry.getKey().getAdapterGroupName(), "", status,
                            new String[]{
                                    currentDt.getName(),
                                    pastGroupEntry.getKey().getAdapterGroupName(),
                                    pastGroupEntry.getKey().getAdapterGroupDesc(),
                                    String.valueOf(getAdapterGroupStatus(pastGroupEntry))});

                }).collect(Collectors.toList());



        List<AlertMessage> changed = currentStatus.entrySet().stream()
                .filter(currentGroupEntry -> pastStatus.containsKey(currentGroupEntry.getKey()) && !pastStatus.get(currentGroupEntry.getKey()).equals(currentGroupEntry.getValue()))
                .map(currentGroupEntry -> {
                    String status = String.valueOf(getAdapterGroupStatus(currentGroupEntry));
                    return new AlertMessage(changed_Format, "CHANGED", currentGroupEntry.getKey().getAdapterGroupName(), "", status,
                            new String[]{
                                    currentDt.getName(),
                                    currentGroupEntry.getKey().getAdapterGroupName(),
                                    currentGroupEntry.getKey().getAdapterGroupDesc(),
                                    String.valueOf(getAdapterGroupStatus(currentGroupEntry))});
                }).collect(Collectors.toList());

        result.addAll(newAdded);
        result.addAll(deleted);
        result.addAll(changed);

        return result;
    }

    private boolean getAdapterGroupStatus(Map.Entry<AdapterGroupKey, Map<String, Boolean>> groupEntry) {
        return groupEntry.getValue().values().stream().anyMatch(Predicate.isEqual(Boolean.TRUE));
    }

    @Getter
    @AllArgsConstructor
    static class AlertMessage {
        private String format;
        private String type;
        private String adaptergroup;
        private String instance;
        private String status;
        private Object[] strings;
    }

}
