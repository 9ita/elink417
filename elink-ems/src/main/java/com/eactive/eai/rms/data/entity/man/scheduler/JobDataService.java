package com.eactive.eai.rms.data.entity.man.scheduler;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class JobDataService extends AbstractDataService<JobData, JobDataId, JobDataRepository> {

}
