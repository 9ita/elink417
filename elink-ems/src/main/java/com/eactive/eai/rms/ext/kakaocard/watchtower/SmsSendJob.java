package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.onl.common.service.EaiServerInfoService;
import com.eactive.eai.rms.onl.dashboard.service.DashboardServiceImpl;
import com.eactive.eai.rms.onl.vo.SmsVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.quartz.*;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
public class SmsSendJob implements Job {

    private static final String ALERT_SERVICE_NAME = "ALERT_SERVICE_NAME";
    private static final String SEND_CHANNEL = "SEND_CHANNEL";
    private static final String MESSAGE_TITLE = "MESSAGE_TITLE";
    private static final String SENT_SET = "SENT_SET";

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        log.info("SmsSendJob Start");

        String kakaoAlertServiceName = jobExecutionContext.getMergedJobDataMap().getString(ALERT_SERVICE_NAME);
        String sendChannel = jobExecutionContext.getMergedJobDataMap().getString(SEND_CHANNEL);
        String messageTitle = jobExecutionContext.getMergedJobDataMap().getString(MESSAGE_TITLE);
        Map<String, String> sendChannelMap = paramToMap(sendChannel);
        Set<String> pastSentSet = (Set<String>) Optional.ofNullable(jobExecutionContext.getMergedJobDataMap().get(SENT_SET)).orElse(new HashSet<>());
        Set<String> currentSentSet = new HashSet<>();

        DashboardServiceImpl dashboardService = (DashboardServiceImpl) ApplicationContextProvider.getContext().getBean("dashboardService");
        EaiServerInfoService eaiServerInfoService = (EaiServerInfoService) ApplicationContextProvider.getContext().getBean("eaiServerInfoService");

        for (DataSourceType dt : DataSourceTypeManager.getOnlineDataSourceTypes()) {

            DataSourceContextHolder.setDataSourceType(dt);
            List<SmsVO> smsList = dashboardService.findSmsList(eaiServerInfoService.getEaiServerIpList(), dt.getName());

            for (SmsVO smsVo : smsList) {

                String smsService = smsVo.getService();
                String smsHostName = smsVo.getHostName();
                String smsInstance = smsVo.getInstanceName();

                for (String smsMsg : smsVo.getMessage()) {
                    String hashed = DigestUtils.sha256Hex(smsInstance + smsMsg);

                    try {

                        if (!pastSentSet.contains(hashed)) {
//                            final KakaoAlertCommonParams params = new KakaoAlertCommonParams();
//                            params.setAlertClientType(kakaoAlertServiceName);
//                            params.setHostname(HostUtils.getHostname());
//                            params.setIp(HostUtils.getIp());
//                            params.setInstanceId(smsVo.getInstanceName());
//                            params.setAlertTitle(messageTitle);
//                            params.setChannelKey(sendChannelMap.get(dt.getName()));
//
//                            List<KakaoAlertClient> kakaoAlertClients = new ArrayList<>();
//                            KakaoCardAlertAbstractClient client = ApplicationContextProvider.getContext().getBean(KakaoCardAlertHedwig.class);
//                            client.initialize();
//                            kakaoAlertClients.add(client);
//
//                            final KakaoCardAlertService kakaoAlertService = new KakaoCardAlertService(kakaoAlertClients);
//                            kakaoAlertService.send(params.getAlertClientType(), params, "거래 오류 알림. Service[%s], Host[%s], Instance[%s], Message[%s]", smsService, smsHostName, smsInstance, smsMsg);
                        }

                        // Sent
                        currentSentSet.add(hashed);

                    } catch (Exception e) {
                        // Not Sent
                        log.warn("SmsSendJob 송신에 실패했습니다. 전송됨 목록에 추가되지 않습니다. inst: " + smsInstance + "msg: " + smsMsg, e);
                    }

                }

            }
            jobExecutionContext.getJobDetail().getJobDataMap().putAll(new HashMap<String, Set<String>>() {{
                put(SENT_SET, currentSentSet);
            }});
        }
    }

    /**
     * src: FEP=card_fep_alert, EAI=card_eai_alert
     * result Map: {FEP=card_fep_alert, EAI=card_eai_alert}
     */
    private Map<String, String> paramToMap(String src) {
        return Arrays.stream(src.split("\\s*,\\s*")) // ① 항목(키=값) 단위 분리
                .map(kv -> kv.split("\\s*=\\s*", 2)) // ② = 기준으로 키·값 분리
                .collect(Collectors.toMap(a -> a[0], a -> a[1])); // ③ Map 수집
    }

}
