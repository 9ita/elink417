package com.eactive.eai.rms.data.entity.man.monitoringProperty.repository;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.MonitoringPropertyGroup;

@EMSDataSource
public interface MonitoringPropertyGroupRepository extends BaseRepository<MonitoringPropertyGroup, String> {

}
