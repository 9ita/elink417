package com.eactive.eai.authserver.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.authserver.mapper.TokenIssuanceHistoryMapper;
import com.eactive.eai.authserver.vo.TokenIssuanceHistoryVO;
import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.Logger;

@Service
@Transactional
public class TokenIssuanceHistoryDAO extends BaseDAO {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Autowired
	private TokenIssuanceHistoryRepository repository;

	@Autowired
	private TokenIssuanceHistoryMapper mapper;

	public void saveTokenIssuanceHistory(TokenIssuanceHistoryVO vo) throws DAOException {
		try {
			repository.save(mapper.toEntity(vo));
		} catch (Exception e) {
			logger.error(e);
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAIIEI001"), e);
		}
	}
}
