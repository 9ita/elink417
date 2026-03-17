package com.eactive.eai.rms.data.entity.man.monitoringCode.repository;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;
import com.eactive.eai.rms.data.entity.man.monitoringCode.MonitoringCodeGroup;

@EMSDataSource
public interface MonitoringCodeGroupRepository extends BaseRepository<MonitoringCodeGroup, String> {

}
