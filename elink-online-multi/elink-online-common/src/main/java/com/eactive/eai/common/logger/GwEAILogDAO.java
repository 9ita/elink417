package com.eactive.eai.common.logger;

import com.eactive.eai.agent.encryption.EncryptionManager;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.dbcryto.DBLogCrypto;
import com.eactive.eai.common.dbcryto.DBLogCryptoFactory;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.message.EAIMessageKeys;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.MessageUtil;
import com.eactive.eai.data.entity.onl.logger.GatewayErrorLog;
import com.eactive.eai.data.entity.onl.logger.GatewayErrorLogId;
import com.eactive.eai.data.entity.onl.logger.GatewayLog;
import com.eactive.eai.data.entity.onl.logger.GatewayLogId;
import com.eactive.eai.inbound.processor.GatewayLogVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.Charset;


@Service
@Transactional
public class GwEAILogDAO {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    @Autowired
    private GatewayLogLogger gatewayLogLogger;
    @Autowired
    private GatewayErrorLogLogger gatewayErrorLogLogger;

    public GwEAILogDAO() {
        // empty
    }

    public void addLog(GatewayLogVO vo, long msgYms, Object data) throws Exception {
        String dataStr = "";
        String dataEnc = "";

        if (data instanceof byte[]) {
            dataStr = new String((byte[]) data,vo.getEncode());  //Charset  필요
        } else if (data instanceof String) {
            dataStr = (String) data;
        }
        // 암호화
        Charset hexaCharset = Charset.forName(vo.getEncode());
        DBLogCrypto crypto = DBLogCryptoFactory.createCrypto();

        if ("Y".equalsIgnoreCase(EncryptionManager.getInstance().getEncryptYN())) {
            try {
                dataEnc = crypto.encrypt(dataStr, hexaCharset);
            } catch (Exception e) {
                logger.error("GwEAILogDAO] dataStr encryption Error - " + e.getMessage());
            }
        } else {
            dataEnc = dataStr;
        }

        int week = DatetimeUtil.getDayOfWeekNum(msgYms); //week
        // 1/1000초로 변경
        String msgYmsStr = DatetimeUtil.getCurrentTime(msgYms); //메시지시간
        String serverName = EAIServerManager.getInstance().getLocalServerName();
        try {
            GatewayLogId gatewayLogId = new GatewayLogId();
            gatewayLogId.setWeekday(week);
            gatewayLogId.setMsgYms(msgYmsStr);
            gatewayLogId.setAppCode(vo.getBizCode());
            gatewayLogId.setUuid(vo.getUuid());
            gatewayLogId.setLogSeq(vo.getLogSeq());


            GatewayLog gatewayLog = new GatewayLog();
            gatewayLog.setId(gatewayLogId);
            gatewayLog.setSendRecv(vo.getIo());
            gatewayLog.setAdapterName(vo.getAdapterGroupName());
            gatewayLog.setInstanceName(serverName);
            gatewayLog.setEncode(vo.getEncode());
            gatewayLog.setMsgKey(vo.getMsgKey());
            gatewayLog.setTraceKey(vo.getTraceKey());
            gatewayLog.setErrMsg(vo.getErrMsg());
            gatewayLog.setDataContext(dataEnc);

            this.gatewayLogLogger.save(gatewayLog);

        } catch (Exception e) {
            logger.error(
                    "GW DB Logging[MASTER] Failed - " + msgYms + "|" + vo.getBizCode() + "|" + vo.getUuid() + "|" + vo.getAdapterGroupName() + "|" + vo.getIo() + "|"
                            + vo.getEncode() ,
                    e);

            throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLG001"));
        }
        //에러 로그 별도 테이블에 저장 하도록 수정.
        if (StringUtils.isNotBlank(vo.getErrMsg())) {
            try {
                GatewayErrorLogId gatewayErrorLogId = new GatewayErrorLogId();
                gatewayErrorLogId.setWeekday(week);
                gatewayErrorLogId.setMsgYms(msgYmsStr);
                gatewayErrorLogId.setAppCode(vo.getBizCode());
                gatewayErrorLogId.setUuid(vo.getUuid());
                gatewayErrorLogId.setLogSeq(vo.getLogSeq());


                GatewayErrorLog gatewayErrorLog = new GatewayErrorLog();
                gatewayErrorLog.setId(gatewayErrorLogId);
                gatewayErrorLog.setSendRecv(vo.getIo());
                gatewayErrorLog.setAdapterName(vo.getAdapterGroupName());
                gatewayErrorLog.setInstanceName(serverName);
                gatewayErrorLog.setEncode(vo.getEncode());
                gatewayErrorLog.setMsgKey(vo.getMsgKey());
                gatewayErrorLog.setTraceKey(vo.getTraceKey());
                gatewayErrorLog.setErrMsg(vo.getErrMsg());

                this.gatewayErrorLogLogger.save(gatewayErrorLog);
            } catch (Exception ex) {
                logger.warn("에러로그테이블 저장 SKIP 에러발생 - " + ex.getMessage());
            }
        }

    }

}
