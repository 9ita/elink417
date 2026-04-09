package com.eactive.eai.common.logger;

import com.eactive.eai.agent.encryption.EncryptionManager;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.dbcryto.DBLogCrypto;
import com.eactive.eai.common.dbcryto.DBLogCryptoFactory;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.NullControl;
import com.eactive.eai.inbound.processor.GatewayLogVO;

import java.nio.charset.Charset;

/**
* 1. 기능 : DAO 객체를 생성하기 위한 Factory 클래스
* 2. 처리 개요 : DAO 객체를 생성하는 Factory 메서드를 정의한다.
* *     -
* 3. 주의사항
*
* @author  :
* @version : v 1.0.0
* @see : 관련 기능을 참조
* @since   :
*  :
*/
public class GwEAIFileLogger
{
    private static GwEAIFileLogger instance ;

    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    static Logger tranLogger = Logger.getLogger(Logger.LOGGER_TRAN);

    private static final String DELIMITER = "#|@";
    private static final String EOL = "EOL$$;";

    private GwEAIFileLogger() {

    }

    /**
    * 1. 기능 :  EAI File Logger 객체를 생성 반환하는 메서드
    * 2. 처리 개요 : EAI File Logger 객체를 생성 반환한다.
    *     -
    * 3. 주의사항
    *
    * @return   DAOFactory
    **/
    public static GwEAIFileLogger getInstance() {
    	if (instance == null){
    		instance = new GwEAIFileLogger();
    	}
        return instance;
    }
    public void setLog(GatewayLogVO vo, long msgYms, Object data) throws Exception{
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
                logger.error("EAIFileLogger] bizMsgStr encryption Error - " + e.getMessage());
            }
        } else {
            dataEnc = dataStr;
        }

        try {
            int week = DatetimeUtil.getDayOfWeekNum(msgYms); //week
            // 1/1000초로 변경
            String msgYmsStr = DatetimeUtil.getCurrentTime(msgYms); //메시지시간
            String serverName = EAIServerManager.getInstance().getLocalServerName();

        	CustomStringBuffer sb = new CustomStringBuffer(DELIMITER);

            sb.appendAndDelimeter( NullControl.addSpace(Integer.toString(week)));   //week
            sb.appendAndDelimeter( NullControl.addSpace(msgYmsStr));   //메시지시각
            sb.appendAndDelimeter( NullControl.addSpace(vo.getBizCode()));  //업무구분코드
            sb.appendAndDelimeter( NullControl.addSpace(vo.getUuid()));  //UUID
            sb.appendAndDelimeter( NullControl.addSpace(vo.getAdapterGroupName())); //어댑터명
            sb.appendAndDelimeter( NullControl.addSpace(vo.getIo())); //송수신구분
            sb.appendAndDelimeter( NullControl.addSpace(serverName)); //인스턴스명
            sb.appendAndDelimeter( NullControl.addSpace(vo.getErrMsg())); //에러메시지
            sb.appendAndDelimeter( dataEnc);    //전문내용
            // DATA에 NewLine이 있을 경우가 있으므로
            // 데이터 라인 마지막에 추가하여 Loading 시에 EOL로 시작하는 라인이 올때까지 읽도록 처리해야 함.
            // 데이터룰 HEXA로 저장하므로 필요없음
            sb.append("\n"+EOL);

            tranLogger.info(sb.toString());
        } catch(Exception e) {
            logger.error(
                    "GW File Logging[MASTER] Failed - " + msgYms + "|" + vo.getBizCode() + "|" + vo.getUuid() + "|" + vo.getAdapterGroupName() + "|" + vo.getIo() + "|"
                            + vo.getEncode() ,
                    e);
        	throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLG001"));
        }
    }
}
