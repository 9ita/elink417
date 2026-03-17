package com.eactive.eai.rms.onl.manage.comm.lifecycle;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.lifecycle.LifeCycle;
import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class LifecycleService extends AbstractDataService<LifeCycle, String, LifeCycleRepository> {

}
