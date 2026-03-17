package com.eactive.eai.rms.onl.common.service;

import com.eactive.eai.common.util.ApplicationContextProvider;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

public class BizCodeRoleMappingJob implements Job {

	private static final Logger logger = Logger.getLogger(BizCodeRoleMappingJob.class);

	// TSEAICM01 업무코드 ADMIN USER 권한부여
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		if (logger.isInfoEnabled())
			logger.info("START BizCodeRoleMappingJob");

		BizCodeRoleMappingService service = ApplicationContextProvider.getContext().getBean(BizCodeRoleMappingService.class);

		service.bizCodeRoleMapping();

		logger.info("END BizCodeRoleMappingJob");
	}

}
