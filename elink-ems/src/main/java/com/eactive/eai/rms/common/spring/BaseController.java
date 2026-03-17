package com.eactive.eai.rms.common.spring;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.eactive.eai.rms.onl.common.service.AgentUtilService;

public class BaseController {

	protected final Logger logger = Logger.getLogger(getClass());

	/** The agentUtil service. */
	@Autowired
	@Qualifier("onlAgentUtilService")
	public AgentUtilService agentUtilService;

}
