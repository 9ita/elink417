package com.eactive.eai.rms.bap.common.base;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;

public class BapBaseService extends BaseService{

    /** The agentUtil service. */
    @Autowired
    @Qualifier("bapAgentUtilService")
    public AgentUtilService agentUtilService;
	
}
