package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.HttpUtil;
import com.eactive.eai.rms.bat.manage.comm.server.BatServerService;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import groovy.util.logging.Slf4j;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.PersistJobDataAfterExecution;

import java.util.Map;
import java.util.UUID;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
public class BatchStatusSendJob implements Job {

    private final Logger logger = Logger.getLogger(getClass());

    private final ObjectMapper objectMapper = new ObjectMapper() {{
        writerWithDefaultPrettyPrinter();
        registerModule(new JavaTimeModule());
    }};

    private static final String BATCH_PATH = "/runningInterfaces.intf?onlyExceedLimit=Y";
    private static final String EXPIRE_TIME = "EXPIRE_TIME";
    private static final String ALERT_SERVICE_NAME = "ALERT_SERVICE_NAME";
    private static final String BATCH_STATUS_SEND = "BATCH_STATUS_SEND";
    private static final String CHANNEL_KEY = "CHANNEL_KEY";

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        final long expiredTime = NumberUtils.toLong(jobExecutionContext.getMergedJobDataMap().getString(EXPIRE_TIME), 1);
        final String alertServiceName = jobExecutionContext.getMergedJobDataMap().getString(ALERT_SERVICE_NAME).toUpperCase();
        String channelKey = jobExecutionContext.getMergedJobDataMap().getString(CHANNEL_KEY).toLowerCase();

        List<Map<UUID, RunningInterfaceVO>> repositoryMap = (List<Map<UUID, RunningInterfaceVO>>)jobExecutionContext.getJobDetail().getJobDataMap().get(BATCH_STATUS_SEND);
        try {

            if( repositoryMap == null ){
                repositoryMap = new ArrayList<>();
            }

            repositoryMap = checkExpired(repositoryMap, expiredTime);

            List<RunningInterfaceVO> runningInterfaceVOList = fetchRunningInterfaces(BATCH_PATH);
            updateRepositoryMap(runningInterfaceVOList, repositoryMap);

            sendAlertService(repositoryMap, alertServiceName, channelKey);

            jobExecutionContext.getJobDetail().getJobDataMap().put(BATCH_STATUS_SEND, repositoryMap);

        } catch( Exception e ){
            logger.warn("watchTowerService before Send Message Failed!!");
            logger.error(e);
            throw new JobExecutionException(e);
        }
    }

    private List<RunningInterfaceVO> fetchRunningInterfaces(String batchPath) throws Exception {
        DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.BAT));
        BatServerService batServerService = ApplicationContextProvider.getContext().getBean(BatServerService.class);
        List<HashMap<String, Object>> batServerIpPort = batServerService.getEaiServerIpPort();
        for(HashMap<String,Object> serverInfo : batServerIpPort ){
            String batchUrl = "http://" + serverInfo.get("EAISVRIP") + ":" + serverInfo.get("EAISVRLSNPORT") + "/BATWeb" + batchPath;
            logger.info("BatchStatusSendJob] batchUrl:" + batchUrl);
            String responeBody = HttpUtil.httpCall(batchUrl, "GET");
            return objectMapper.readValue(responeBody, objectMapper.getTypeFactory().constructCollectionType(List.class, RunningInterfaceVO.class));
        }

        return new ArrayList<>();
    }

    private void updateRepositoryMap(List<RunningInterfaceVO> runningInterfaceVOList, List<Map<UUID, RunningInterfaceVO>> repositoryMap){
        runningInterfaceVOList.forEach(vo -> {
            Map<UUID, RunningInterfaceVO> entry = new HashMap<>();
            entry.put(vo.getKey(), vo);
            boolean exists = repositoryMap.stream().anyMatch(map -> map.containsKey(vo.getKey()));

            if(!exists){
                vo.setSendCheckFlag(false);
                vo.setJobCheckStartTime(LocalDateTime.now());
                repositoryMap.add(entry);
            }
        });
    }

    private void sendAlertService(List<Map<UUID, RunningInterfaceVO>> repositoryMap, String alertServiceName, String channelKey){

        if( repositoryMap.size() == 0 ){
            return;
        }

//        List<KakaoAlertClient> kakaoAlertClients = new ArrayList<>();
//        KakaoAlertCommonParams params = new KakaoAlertCommonParams();
        String kakaoAlertServiceName = alertServiceName;

        repositoryMap.forEach(map -> {
            RunningInterfaceVO alertTarget = map.values().stream().findFirst().orElse(null);
            if( alertTarget != null && !alertTarget.isSendCheckFlag() ){
                try{
//                    params.setHostname(alertTarget.getHostName());
//                    params.setIp(alertTarget.getIp());
//                    params.setInstanceId(alertTarget.getInstanceName());
//                    params.setDataSourceName(DataSourceTypeManager.BAT);
//                    params.setAlertTitle("지연배치알림");
//                    params.setChannelKey(channelKey);
//
//                    final KakaoCardAlertService kakaoAlertService = new KakaoCardAlertService(kakaoAlertClients);
//                    if( kakaoAlertServiceName.contains("COCO") ){
//                        params.setAlertClientType("COCO");
//                        KakaoCardAlertHedwig kakaoCardAlertHedwig = ApplicationContextProvider.getContext().getBean(KakaoCardAlertHedwig.class);
//                        kakaoCardAlertHedwig.initialize();
//                        kakaoAlertClients.add(kakaoCardAlertHedwig);
//                    } else if( kakaoAlertServiceName.contains("WATCHTOWER") ){
//                        params.setAlertClientType("WATCHTOWER");
//                        KakaoCardAlertWatchTower kakaoCardAlertWatchTower = ApplicationContextProvider.getContext().getBean(KakaoCardAlertWatchTower.class);
//                        kakaoCardAlertWatchTower.initialize();
//                        kakaoAlertClients.add(kakaoCardAlertWatchTower);
//                    }
//
//                    if( !kakaoAlertClients.isEmpty() ){
//                        kakaoAlertService.send(params.getAlertClientType(), params, "배치 인터페이스 중 지연 인터페이스가 감지되었습니다. 인터페이스[%s], 인터페이스설명[%s], ThreadId[%s], 인터페이스 기동시간[%s]", alertTarget.getInterfaceId(), alertTarget.getInterfaceDesc(), alertTarget.getThreadId(), alertTarget.getInterfaceStartTime());
//                    }

                    alertTarget.setSendCheckFlag(true);
                    map.put(alertTarget.getKey(), alertTarget);
                } catch (Exception e){
                    logger.warn("watchTowerService Send Message Failed!! sendTarget[" + alertTarget.toString() + "] error[" + e.getMessage() + "]", e);
                }
            }
        });
    }

    private List<Map<UUID, RunningInterfaceVO>> checkExpired(List<Map<UUID, RunningInterfaceVO>> repositoryMap, long checkExpiredMinute){
        return repositoryMap.stream()
                .filter(map -> {
                    RunningInterfaceVO runningInterfaceVO = map.values().stream().findFirst().orElse(null);
                    return runningInterfaceVO == null || LocalDateTime.now().isBefore(runningInterfaceVO.getJobCheckStartTime().plusMinutes(checkExpiredMinute)) || !runningInterfaceVO.isSendCheckFlag();
                })
                .collect(Collectors.toList());

    }

}
