package com.eactive.eai.rms.data.entity.man.scheduler;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;

@EMSDataSource
interface JobHistoryRepository extends BaseRepository<JobHistory, String> {

}
