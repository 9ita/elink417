package com.eactive.eai.common.stdmessage;

import com.eactive.eai.agent.encryption.EncryptionManager;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.dbcryto.DBLogCrypto;
import com.eactive.eai.common.dbcryto.DBLogCryptoFactory;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.env.ElinkConfig;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.parser.ReaderType;

import java.nio.charset.Charset;

public class DefaultSTDMessageMapper implements STDMessageMapper {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	public DefaultSTDMessageMapper() {
		super();
	}

	public void storeMessageHeader(String traceKey, StandardMessage standardMessage, String extBizCd, String type, String encode)
			throws Exception {
		try {
			if(ElinkConfig.isUseCacheStore()) {
				String key = extBizCd + traceKey;
				String flatMessage = null;
			    if (ReaderType.ASC.equals(type)) {
			    	flatMessage = standardMessage.toFixedString(false);
			    }else if (ReaderType.JSON.equals(type)) {
					flatMessage = standardMessage.toJson(false,false);
				}else if (ReaderType.XML.equals(type)) {
					flatMessage = standardMessage.toXML();
				}
				SessionManager.getInstance().putCacheStore(key, flatMessage);
				if (logger.isWarn()) {
					logger.warn("DefaultSTDMessageMapper] putCacheStore Key[" + key + "] value[" + flatMessage + "]");
				}
			}
			else {
				STDMessageDAO dao = ApplicationContextProvider.getContext().getBean(STDMessageDAO.class);
				String applCd = extBizCd;
				String flatMessage = null;
			    if (ReaderType.ASC.equals(type)) {
			    	flatMessage = standardMessage.toFixedString(false);
			    }else if (ReaderType.JSON.equals(type)) {
					flatMessage = standardMessage.toJson(false,false);
				}else if (ReaderType.XML.equals(type)) {
					flatMessage = standardMessage.toXML();
				}
				DBLogCrypto crypto = DBLogCryptoFactory.createCrypto();
				if ("Y".equalsIgnoreCase(EncryptionManager.getInstance().getEncryptYN())) {
					try {
						flatMessage = crypto.encrypt(flatMessage, Charset.forName(encode));
					}catch(Exception e ){
						logger.error("DefaultSTDMessageMapper] encryption Error - " + e.getMessage());
					}
				}

				boolean duplicate = false;
				try {
					dao.addRestoreMessage(applCd, traceKey, flatMessage);
				} catch (Exception ex) {
					duplicate = true;
					if (logger.isWarn()) {
						logger.warn("DefaultSTDMessageMapper] Duplicate Key[" + traceKey + "] update STDMessage");
					}
				}
				if (duplicate) {
					dao.updateRestoreMessage(applCd, traceKey, flatMessage);
				}
			}			
		} catch (DAOException e) {
			throw new Exception("DefaultSTDMessageMapper.storeMessageHeader Error - " + e.getMessage());
		}
	}

	public String getStoredMessageFixedHeader(String traceKey, String applCd, String encode) throws Exception {
		try {
			String message = null;
			if(ElinkConfig.isUseCacheStore()) {
				String key = applCd + traceKey;
				message = SessionManager.getInstance().getCacheStore(key);
				// String 객체를 생성해서 전달되므로 삭제해도 가능함.
				SessionManager.getInstance().removeCacheStore(key);
				if (logger.isWarn()) {
					logger.warn("DefaultSTDMessageMapper] get & remove CacheStore Key[" + key + "]");
				}
			}
			else {
				STDMessageDAO dao = ApplicationContextProvider.getContext().getBean(STDMessageDAO.class);
				message = dao.getRestoreMessage(applCd, traceKey);

				DBLogCrypto crypto = DBLogCryptoFactory.createCrypto();
				if ("Y".equalsIgnoreCase(EncryptionManager.getInstance().getEncryptYN())) {
					try {
						message = crypto.decrypt(message, Charset.forName(encode));
					}catch(Exception e ){
						logger.error("DefaultSTDMessageMapper] encryption Error - " + e.getMessage());
					}
				}
			}
			
			if (message == null) {
				throw new Exception("복원헤더 조회 중 에러(NotFound), Keys (applCd=" + applCd + ",traceKey=" + traceKey + ")");
			}
			return message;
		} catch (DAOException e) {
			throw new Exception("DefaultSTDMessageMapper.getStoredMessageFixedHeader Error - " + e.getMessage());
		}
	}
}
