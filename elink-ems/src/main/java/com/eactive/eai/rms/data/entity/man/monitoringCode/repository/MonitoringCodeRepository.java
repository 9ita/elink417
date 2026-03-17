package com.eactive.eai.rms.data.entity.man.monitoringCode.repository;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;
import com.eactive.eai.rms.data.entity.man.monitoringCode.MonitoringCode;
import com.eactive.eai.rms.data.entity.man.monitoringCode.MonitoringCodeId;

@EMSDataSource
public interface MonitoringCodeRepository extends BaseRepository<MonitoringCode, MonitoringCodeId> {

}