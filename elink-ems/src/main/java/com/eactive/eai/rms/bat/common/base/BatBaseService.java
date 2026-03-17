package com.eactive.eai.rms.bat.common.base;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;

/**
 * 아이바티스 + 스프링 연동을 통해 
 * SqlMapClientTemplate객체를 얻기 위한 
 * DAO 최상위 클래스입니다.
 * 아이바티스로 개발하는 모든 Dao클래스는 본 클래스를 
 * 상속받아 구현 바랍니다.
 * 
 */
public class BatBaseService extends BaseService{

    /** The agentUtil service. */
    @Autowired
    @Qualifier("batAgentUtilService")
    public AgentUtilService agentUtilService;
	
}
