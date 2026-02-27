package com.eactive.eai.common.errorcode;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.errorcode.loader.ErrorCodeLoader;
import com.eactive.eai.common.errorcode.mapper.ErrorCodeMapper;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.entity.onl.errorcode.ErrorCode;

@Service
@Transactional
public class ErrorCodeDAO extends BaseDAO {
	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	private ErrorCodeLoader errorCodeLoader;

	private ErrorCodeMapper errorCodeMapper;

	@Autowired
	public ErrorCodeDAO(ErrorCodeLoader errorCodeLoader, ErrorCodeMapper errorCodeMapper) {
		this.errorCodeLoader = errorCodeLoader;
		this.errorCodeMapper = errorCodeMapper;
	}

	public Map<String, ErrorCodeVO> getMessages() throws DAOException {
		try (Stream<ErrorCode> errorCodes = errorCodeLoader.loadAll()) {
			Map<String, ErrorCodeVO> codeMap = new HashMap<>();

			logger.info("[ @@ Load ErrorCode Configuration - starting >>>>>>>>>>>>>>>>> ]");

			errorCodes.forEach(e -> {
				ErrorCodeVO vo = errorCodeMapper.toVo(e);
				codeMap.put(vo.getMsgKey(), vo);
			});

			logger.info("[>>Load ErrorCode Configuration - ended ]");
			return codeMap;
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICCM101"));
		}
	}

	public ErrorCodeVO getMessages(String key) throws DAOException {
		try {
			ErrorCode code = errorCodeLoader.getById(key);
			return errorCodeMapper.toVo(code);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICCM101"));
		}
	}
}
