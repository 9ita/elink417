package com.eactive.eai.common.logger;

import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.logger.mapper.StatAdapterLogMapper;
import com.eactive.eai.common.logger.mapper.StatLogMapper;
import com.eactive.eai.common.logger.mapper.StatTranLogMapper;
import com.eactive.eai.common.monitor.StatMonitorLogVO;
import com.eactive.eai.common.server.loader.EAIServerLoader;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.entity.onl.logger.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class EAICheckerDAO {
	static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Autowired
	private StatLogLogger statLogLogger;

	@Autowired
	private StatTranLogLogger statTranLogLogger;

	@Autowired
	private StatAdapterLogLogger statAdapterLogLogger;

	@Autowired
	private StatLogMapper statLogMapper;

	@Autowired
	private StatTranLogMapper statTranLogMapper;

	@Autowired
	private StatAdapterLogMapper statAdapterLogMapper;

	@Autowired
	private EAIServerLoader eaiServerEntityService;

	public EAICheckerDAO() {
		// empty
	}

	public void addStaticLog(StatMonitorLogVO vo) throws DAOException {
		try {
			StatLog statLog = statLogMapper.toEntity(vo);
			statLogLogger.save(statLog);
		} catch (Exception e) {
			logger.error("DB Logging[STATIC_LOG] Failed - " + vo.toString(), e);
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLG003"));
		}
	}

	public void addStaticTranCdLog(StatMonitorLogVO vo) throws DAOException {
		try {
			StatTranLog statTranLog = statTranLogMapper.toEntity(vo);
			statTranLogLogger.save(statTranLog);
		} catch (Exception e) {
			logger.error("DB Logging[STATIC_TRANCD_LOG] Failed - " + vo.toString(), e);
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLG003"));
		}
	}

	public void addStaticAdapterLog(StatMonitorLogVO vo) throws DAOException {
		try {
			StatAdapterLog statAdapterLog = statAdapterLogMapper.toEntity(vo);
			statAdapterLogLogger.save(statAdapterLog);
		} catch (Exception e) {
			logger.error("DB Logging[STATIC_ADAPTER_LOG] Failed - " + vo.toString(), e);
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICLG003"));
		}
	}
	public boolean getCheck() throws DAOException {
		return eaiServerEntityService.checkConnection();
	}
}
