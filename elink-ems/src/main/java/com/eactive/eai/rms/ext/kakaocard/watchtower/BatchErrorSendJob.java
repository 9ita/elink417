package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.HttpUtil;
import com.eactive.eai.rms.bat.manage.comm.server.BatServerService;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.log4j.Logger;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.HashMap;
import java.util.List;

@DisallowConcurrentExecution
public class BatchErrorSendJob implements Job {

    private final Logger logger = Logger.getLogger(getClass());

    private final ObjectMapper objectMapper = new ObjectMapper() {{
        writerWithDefaultPrettyPrinter();
        registerModule(new JavaTimeModule());
    }};

    private static final String BATCH_PATH = "BATCH_PATH";

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        String batchPath = jobExecutionContext.getMergedJobDataMap().getString(BATCH_PATH);

//        String kakaoAlertServiceName = monitoringContext.getStringProperty(MonitoringContext.KAKAO_ALERT_SERVICE_NAME);
        DataSourceContextHolder.setDataSourceType(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.BAT));
        BatServerService batServerService = ApplicationContextProvider.getContext().getBean(BatServerService.class);

//        final KakaoAlertCommonParams params = new KakaoAlertCommonParams();
//        List<KakaoAlertClient> kakaoAlertClients = new ArrayList<>();

        try {
            List<HashMap<String, Object>> batServerIpPort = batServerService.getEaiServerIpPort();
            for (HashMap<String, Object> serverInfo : batServerIpPort) {
                String batchUrl = "http://" + serverInfo.get("EAISVRIP") + ":" + serverInfo.get("EAISVRLSNPORT") + "/BATWeb" + batchPath;
                logger.info("BatchStatusSendJob] batchUrl:" + batchUrl);

                String body = HttpUtil.httpCall(batchUrl, "GET");
                // coco / watchtwer 로 메시지 전송하는 부분
                // 추후 해당 부분에 메시지 송신 로직을 작성하면 됨
//                if( body != null ){
//                    List<ErrorAlertInterfaceVO> errorAlertInterfaceVOS = objectMapper.readValue(body, objectMapper.getTypeFactory().constructCollectionType(List.class, ErrorAlertInterfaceVO.class));
//
//                    for (ErrorAlertInterfaceVO kakaoAlertSendTarget : errorAlertInterfaceVOS) {
//                        try {
//                            params.setHostname(kakaoAlertSendTarget.getHostName());
//                            params.setIp(kakaoAlertSendTarget.getIp());
//                            params.setInstanceId(kakaoAlertSendTarget.getInstanceName());
//                            if( "COCO".equals(kakaoAlertServiceName) ){
//                                params.setAlertClientType("COCO");
//                                KakaoCardAlertCoco kakaoCardAlertCoco = new KakaoCardAlertCoco();
//                                kakaoCardAlertCoco.initialize(monitoringContext);
//                                kakaoAlertClients.add(kakaoCardAlertCoco);
//                            } else if( "WATCHTOWER".equals(kakaoAlertServiceName)){
//                                params.setAlertClientType("WATCHTOWER");
//                                KakaoCardAlertWatchTower kakaoCardAlertWatchTower = new KakaoCardAlertWatchTower();
//                                kakaoCardAlertWatchTower.initialize(monitoringContext);
//                                kakaoAlertClients.add(kakaoCardAlertWatchTower);
//                            }
//
//                            final KakaoCardAlertServive kakaoAlertrService = new KakaoCardAlertServive(kakaoAlertClients);
//                            kakaoAlertrService.send(params.getAlertClientType(), "WARN", params, "배치 실행 중 오류가 감지되었습니다. 인터페이스[%s], 인터페이스설명[%s], ThreadId[%s], 인터페이스 기동시간[%s]", kakaoAlertSendTarget.getInterfaceId(), kakaoAlertSendTarget.getInterfaceDesc(), kakaoAlertSendTarget.getThreadId(), kakaoAlertSendTarget.getInterfaceStartTime());
//                        } catch (Exception e) {
//                            logger.warn("watchTowerService Send Message Failed!! sendTarget[" + kakaoAlertSendTarget.toString() + "] error[" + e.getMessage() + "]", e);
//                        }
//                    }
//                }
            }
        } catch (Exception e) {
            logger.error(e);
            throw new JobExecutionException(e);
        }

    }

}
