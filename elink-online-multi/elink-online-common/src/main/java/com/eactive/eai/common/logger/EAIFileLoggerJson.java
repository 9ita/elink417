package com.eactive.eai.common.logger;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.RollingTableFactory;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLog;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.SubMessageLog;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;

public class EAIFileLoggerJson extends EAILogSupport {

    enum LogType {
        EAILOG, SUBLOG, ERRLOG, HTTHEADLOG;
    }

    private static final String EAILOG_PREFIX = "TSEAILG1";

    private static final String SUBLOG_PREFIX = "TSEAILG4";

    private static final String ERRLOG_PREFIX = "TSEAILG3";

    static Logger tranLogger = Logger.getLogger(Logger.LOGGER_TRAN);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static EAIFileLoggerJson instance = null;

    public static EAIFileLoggerJson getInstance() {
        if (instance == null) {
            instance = new EAIFileLoggerJson();
        }
        return instance;
    }

    @Override
    public void subMessageLogging(SubMessageLog subMessageLog, int tableNumber) throws JsonProcessingException {
        String tableName = SUBLOG_PREFIX + tableNumber;
        // save
        String subMessageLogJson = objectMapper.writeValueAsString(subMessageLog);
        String logTypeHeader = String.format("%-10s", LogType.SUBLOG.name());
        String tableNameHeader = String.format("%-50s", tableName);
        tranLogger.info(logTypeHeader + tableNameHeader + subMessageLogJson);
    }

    @Override
    public void eaiMessageLogging(EAILog eaiLog, int tableNumber) throws JsonProcessingException {
        String tableName = EAILOG_PREFIX + tableNumber;

        // save
        String eaiLogJson = objectMapper.writeValueAsString(eaiLog);
        String logTypeHeader = String.format("%-10s", LogType.EAILOG.name());
        String tableNameHeader = String.format("%-50s", tableName);
        tranLogger.info(logTypeHeader + tableNameHeader + eaiLogJson);

    }

    @Override
    public void eaiMessageErrorLogging(EAIErrorLog eaiErrorLog, int tableNumber) throws JsonProcessingException {
        String tableName = ERRLOG_PREFIX + tableNumber;
        // save
        String eaiErrorLogJson = objectMapper.writeValueAsString(eaiErrorLog);
        String logTypeHeader = String.format("%-10s", LogType.ERRLOG.name());
        String tableNameHeader = String.format("%-50s", tableName);
        tranLogger.info(logTypeHeader + tableNameHeader + eaiErrorLogJson);
    }

    @Override
    public RollingTable getObject(long time, Class<?> parent) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
        return new RollingTableFactory().getObject(time, parent);
    }

    public Class<?> getObjectType(int tableNumber, Class<?> parent) throws ClassNotFoundException {
        String className = parent.getName() + StringUtils.leftPad(String.valueOf(tableNumber), 2, '0');
        return Class.forName(className);
    }

}
