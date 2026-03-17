package com.eactive.eai.rms.data.entity.man.monitoringProperty.repository;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.MonitoringProperty;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.MonitoringPropertyId;

@EMSDataSource
public interface MonitoringPropertyRepository extends BaseRepository<MonitoringProperty, MonitoringPropertyId> {

}
