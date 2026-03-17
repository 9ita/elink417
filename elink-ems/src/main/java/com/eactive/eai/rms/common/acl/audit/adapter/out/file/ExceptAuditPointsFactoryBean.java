package com.eactive.eai.rms.common.acl.audit.adapter.out.file;

import com.eactive.eai.rms.common.acl.audit.config.AuditProperties;
import com.eactive.eai.rms.common.acl.audit.domain.AuditPoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.FactoryBean;

import jakarta.servlet.ServletContext;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ExceptAuditPointsFactoryBean implements FactoryBean<Map<String, AuditPoint>> {

    private Map<String, AuditPoint> exceptPoints = new HashMap<>();

    public ExceptAuditPointsFactoryBean(ServletContext servletContext, AuditProperties auditProperties) {

        if (auditProperties.isAuditable()) {
            log.info("Create ExceptAuditPoints: AuditProperties[exceptFilepath=" + auditProperties.getExceptFilepath() + ", auditable=" + auditProperties.isAuditable() + "]");
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(servletContext.getResourceAsStream(auditProperties.getExceptFilepath())))) {
                String line;
                while ((line = br.readLine()) != null) {
                    readLine(line);
                }
                StringBuilder sb = new StringBuilder();
                exceptPoints.entrySet().forEach(entry -> sb.append(entry.getKey()).append("=").append(entry.getValue().toString()).append(";"));
                log.info("Create ExceptAuditPoints Success: points=" + sb.toString());
            } catch (IOException e) {
                throw new AuditPointsFileNotExistException("Error reading audit points file", e);
            }
        }
    }

    @Override
    public Map<String, AuditPoint> getObject() throws Exception {
        return exceptPoints;
    }

    private void readLine(String line) {
        String[] parts = line.split(";"); // Command에 '_'가 포함되어 ';'으로 변경
        if (parts.length == 4) {
            String logType = parts[0];
            String logTypeText = parts[1];
            String[] systemCodes = parts[2].split(",");
            String[] commands = parts[3].split(",");
            for (String systemCode : systemCodes) {
                for (String command : commands) {
                    AuditPoint point = new AuditPoint(systemCode, logType, command, logTypeText);
                    String key = AuditPoint.generateKey(logType, systemCode, command);
                    exceptPoints.put(key, point);
                }
            }
        }
    }

    @Override
    public Class<?> getObjectType() {
        return Map.class;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}

