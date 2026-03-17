package com.eactive.eai.rms.common.base;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.eactive.eai.rms.onl.common.service.AgentUtilService;

/**
 * 승인 프로세스 관련 Controller 클래스입니다.
 * 
 */

public class BatBaseAnnotationController extends BaseAnnotationController {

    /** The agentUtil service. */
    @Autowired
    @Qualifier("batAgentUtilService")
    public AgentUtilService agentUtilService;

}
