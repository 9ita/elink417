package com.eactive.eai.authoutbound;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.authoutbound.mapper.OutboundTokenIssuanceHistoryMapper;
import com.eactive.eai.common.authoutbound.loader.OutboundTokenIssuanceHistoryRepository;
import com.eactive.eai.common.dao.BaseDAO;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.Logger;

@Service
@Transactional
public class OutboundTokenIssuanceHistoryDao extends BaseDAO {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Autowired
	private OutboundTokenIssuanceHistoryRepository repository;

	@Autowired
	private OutboundTokenIssuanceHistoryMapper mapper;

	public void saveOutboundTokenIssuanceHistory(OutboundTokenIssuanceHistoryVo vo) throws DAOException {
		try {
			repository.save(mapper.toEntity(vo));
		} catch (Exception e) {
			logger.error(e);
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAIIEI001"), e);
		}
	}
}
