package com.eactive.eai.rms.data.entity.onl.logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.EAILogId;
import com.eactive.eai.rms.common.util.CommonUtil;

@Service
@Transactional
public class EAILogServiceImpl implements EAILogService {

	private EAILogRepository eaiLogRepository;

	private ApplicationContext applicationContext;

	@Autowired
	public EAILogServiceImpl(EAILogRepository eaiLogRepository, ApplicationContext applicationContext) {
		this.eaiLogRepository = eaiLogRepository;
		this.applicationContext = applicationContext;
	}

	@Override
	public Page<EAILogDto> findAll(Pageable pageable, EAILogSearch eaiLogSearch) {
		long time = CommonUtil.getCalendar(eaiLogSearch.getSearchStartTime()).getTimeInMillis();
		EAILog eaiLog = (EAILog) applicationContext.getBean(RollingTable.class, EAILog.class, time);
		return eaiLogRepository.findAll(eaiLog.getClass(), pageable, eaiLogSearch);
	}

	@Override
	public EAILogDto getById(EAILogId eaiLogId) {
		long time = CommonUtil.getCalendar(eaiLogId.getMsgdpstyms()).getTimeInMillis();
		EAILog eaiLog = (EAILog) applicationContext.getBean(RollingTable.class, EAILog.class, time);
		return eaiLogRepository.getById(eaiLog.getClass(), eaiLogId);
	}

}
