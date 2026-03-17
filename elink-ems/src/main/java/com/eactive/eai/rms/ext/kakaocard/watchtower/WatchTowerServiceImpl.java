package com.eactive.eai.rms.ext.kakaocard.watchtower;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.helpers.MessageFormatter;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class WatchTowerServiceImpl implements WatchTowerService {

    private static final String SPACE = " ";
    private static final String PARENTHESES_LEFT = "(";
    private static final String PARENTHESES_RIGHT = ")";

    private static final String WTF_MSG1 = "1. 발생시간: ";
    private static final String WTF_MSG2 = "2. 발생서버: ";
    private static final String WTF_MSG3 = "3. 인스턴스: ";
    private static final String WTF_MSG4 = "4. 메시지: ";
    private static final String WTF_MSG_NEWLINE = "\n";
    private static final String WTF_CHN = "chn";
    private static final String WTF_MSG = "msg";
    private static final String WTF_HOST = "host";

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final CloseableHttpClient watchTowerClient;

    public WatchTowerServiceImpl() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(3_000)
                .setSocketTimeout(3_000)
                .build();

        this.watchTowerClient = HttpClients.custom().setDefaultRequestConfig(requestConfig).setConnectionManager(connectionManager).build();
    }

    @PreDestroy
    void preDestroy() {
        try {
            watchTowerClient.close();
        } catch (Exception e) {
            log.warn("Cannot close watchTowerClient", e);
        }
    }

    @Override
    public void warn(WatchTowerCommonParams commonParams, String format, Object... args) {
        send(Level.WARN, commonParams, format, args);
    }

    @Override
    public void crit(WatchTowerCommonParams commonParams, String format, Object... args) {
        send(Level.CRITICAL, commonParams, format, args);
    }

    private void send(Level level, WatchTowerCommonParams commonParams, String format, Object... args) {
        String formattedMessage = getFormattedMessage(commonParams, String.format(format, args));

        List<NameValuePair> form = new ArrayList<>();
        form.add(new BasicNameValuePair(WTF_CHN, getChannelName(level, commonParams)));
        form.add(new BasicNameValuePair(WTF_HOST, commonParams.getHostname()));
        form.add(new BasicNameValuePair(WTF_MSG, formattedMessage));

        HttpPost httpPost = new HttpPost(commonParams.getUrl());
        try {
            httpPost.setEntity(new UrlEncodedFormEntity(form));
        } catch (Exception e) {
            log.error("Failed to set Entity. form[{}]", form, e);
            throw new IllegalArgumentException(e);
        }

        log.info("WatchTower SendLog: {}", httpPost);
        try (CloseableHttpResponse response = watchTowerClient.execute(httpPost)) {

            HttpEntity responseEntity = response.getEntity();
            EntityUtils.consume(responseEntity); // Ensure the response body is fully consumed
        } catch (Exception e) {
            log.error("Failed to send watch tower message [{}]", formattedMessage, e);
        }
    }

    private static String format(final String messagePattern, final Object... args) {
        if (args == null || args.length == 0) {
            return messagePattern;
        }
        return MessageFormatter.arrayFormat(messagePattern, args).getMessage();
    }

    private String getFormattedMessage(WatchTowerCommonParams commonParams, String message) {
        StringBuilder sb = new StringBuilder(WTF_MSG1).append(DATE_TIME_FORMATTER.format(ZonedDateTime.now())).append(WTF_MSG_NEWLINE)
                .append(WTF_MSG2).append(commonParams.getHostname()).append(SPACE).append(PARENTHESES_LEFT).append(commonParams.getIp()).append(PARENTHESES_RIGHT).append(WTF_MSG_NEWLINE)
                .append(WTF_MSG3).append(commonParams.getInstanceId()).append(WTF_MSG_NEWLINE)
                .append(WTF_MSG4).append(message);
        return sb.toString();
    }

    private String getChannelName(Level level, WatchTowerCommonParams commonParams) {
    	switch (level) {
        case CRITICAL : return commonParams.getCritChannelName();
        case WARN : return commonParams.getWarnChannelName();
    		
    	} 
    	return "";
//        return switch (level) {
//            case CRITICAL -> commonParams.getCritChannelName();
//            case WARN -> commonParams.getWarnChannelName();
//        };
    }

    enum Level {
        WARN,
        CRITICAL
    }
}
