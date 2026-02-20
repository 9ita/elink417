package com.eactive.eai.common.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.Header;
import org.springframework.http.MediaType;

import com.eactive.eai.common.logger.DefaultTransactionLogger;
import com.eactive.eai.common.logger.EAILogSupport;
import com.eactive.eai.common.logger.Keys;
import com.eactive.eai.common.message.EAIMessage;
import com.eactive.eai.common.message.EAIMessageKeys;
import com.eactive.eai.common.property.PropManager;

// 요청/응답 거래의 로그시퀀스를 추출 
public final class TranLogUtil {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private TranLogUtil() {

	}

	public static int getReqLogSeq(String svcPssTp, int svcPssSeq, boolean isComp) {
		if (EAIMessageKeys.SINGLE_PROCESS.equals(svcPssTp)) {
			return 200;
		} else {
			if (isComp) {
				return (300 + (svcPssSeq * 10) + 1);
			} else {
				return (200 + (svcPssSeq * 10) + 1);
			}
		}
	}

	public static int getResLogSeq(String svcPssTp, int svcPssSeq, boolean isComp) {
		if (EAIMessageKeys.SINGLE_PROCESS.equals(svcPssTp)) {
			return 300;
		} else {
			if (isComp) {
				return (300 + (svcPssSeq * 10) + 2);
			} else {
				return (200 + (svcPssSeq * 10) + 2);
			}
		}
	}

	public static boolean isFileBody(Object reqRes) {
		if (reqRes instanceof HttpServletResponse) {
			HttpServletResponse response = (HttpServletResponse) reqRes;
			return isFileResponse(response.getContentType(), response.getHeader("Content-Disposition"));
		} else if (reqRes instanceof HttpServletRequest) {
			HttpServletRequest request = (HttpServletRequest) reqRes;
			return isFileRequest(request.getContentType());
		}

		return false;
	}

	public static boolean isFileResponse(String contentType, String contentDisposition) {
		if (StringUtils.startsWithAny(contentType, "application/json", "application/xml", "text/")) {
			return false;
		}

		if (StringUtils.containsIgnoreCase(contentDisposition, "attachment")) {
			return true;
		}

		if (StringUtils.startsWith(contentType, "image/")
				|| StringUtils.containsAny(contentType, "octet-stream", "zip", "pdf", "office")) {
			return true;
		}

		return false;
	}

	public static boolean isFileRequest(Header contentTypeHeader) {
		if (contentTypeHeader == null) {
			return false;
		}

		return isFileRequest(contentTypeHeader.getValue());
	}

	public static boolean isFileRequest(String contentType) {
		if (StringUtils.startsWithAny(contentType, "application/json", "application/xml", "text/")) {
			return false;
		}

		if (StringUtils.startsWithIgnoreCase(contentType, MediaType.MULTIPART_FORM_DATA_VALUE)) {
			return true;
		}

		if (StringUtils.startsWith(contentType, "image/")
				|| StringUtils.containsAny(contentType, "octet-stream", "zip", "pdf", "office")) {
			return true;
		}

		return false;
	}

	public static boolean requiredLogging(int svcLogLvl, int logPssSno, String svcTsmtUsgTp) {
		if (!requiredLoggingByProperty()) {
			return false;
		}

		if (svcLogLvl >= 3) {
			return true;
		}

		if (svcLogLvl == 2) {
			if (EAIMessageKeys.SYNC_SVC.equals(svcTsmtUsgTp) && (logPssSno == 100 || logPssSno == 400)) {
				return true;
			}
			if (EAIMessageKeys.ASYNC_SVC.equals(svcTsmtUsgTp) && (logPssSno == 200 || logPssSno == 400)) {
				return true;
			}
		}

		return false;
	}

	public static boolean requiredLogging(EAIMessage reqEaiMsg) {
		if (reqEaiMsg == null) {
			return false;
		}

		return requiredLogging(reqEaiMsg.getSvcLogLvl(), reqEaiMsg.getLogPssSno(), reqEaiMsg.getSvcTsmtUsgTp());
	}

	public static boolean requiredLoggingByProperty() {
		boolean enableKafkaLog = StringUtils.equalsIgnoreCase(
				PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, DefaultTransactionLogger.PROP_ENABLE_KAFKA_LOG),
				"Y");
		if (!enableKafkaLog) {
			boolean enableDbLog = StringUtils.equalsIgnoreCase(PropManager.getInstance().getProperty(Keys.EAI_LOGINFO,
					DefaultTransactionLogger.PROP_ENABLE_DB_LOG), "Y");
			if (!enableDbLog) {
				boolean enableFileLog = StringUtils.equalsIgnoreCase(PropManager.getInstance()
						.getProperty(Keys.EAI_LOGINFO, DefaultTransactionLogger.PROP_ENABLE_FILE_LOG), "Y");
				if (!enableFileLog) {
					return false;
				}
			}
		}

		return true;
	}

	public static boolean requiredBodyLogging() {
		if (!requiredLoggingByProperty()) {
			return false;
		}

		String logType = PropManager.getInstance().getProperty(Keys.EAI_LOGINFO, EAILogSupport.PROP_BIZ_LOG_TYPE);
		if (StringUtils.equalsAny(logType, "HEADER", "NONE")) {
			return false;
		}

		return true;
	}
}