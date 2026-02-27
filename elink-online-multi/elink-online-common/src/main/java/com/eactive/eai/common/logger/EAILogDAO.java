package com.eactive.eai.common.logger;

import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.server.loader.EAIServerLoader;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.onl.logger.EAIErrorLog;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.SubMessageLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class EAILogDAO extends EAILogSupport{
	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private EAILogLogger eaiLogEntityService;

	@Autowired
	private EAIErrorLogLogger eaiErrorLogEntityService;

	@Autowired
	private SubMessageLogLogger subMessageLogLogger;

	public EAILogDAO() {
		// empty
	}

	@Override
	public void subMessageLogging(SubMessageLog subMessageLog, int tableNumber) {
		subMessageLogLogger.save(subMessageLog);
	}

	@Override
	public void eaiMessageLogging(EAILog eaiLog, int tableNumber) {
		eaiLogEntityService.save(eaiLog);
	}

	@Override
	public void eaiMessageErrorLogging(EAIErrorLog eaiErrorLog, int tableNumber) {
		eaiErrorLogEntityService.save(eaiErrorLog);
	}

	@Override
	public RollingTable getObject(long time, Class<?> parent) {
		return applicationContext.getBean(RollingTable.class, parent, time);
	}

}
