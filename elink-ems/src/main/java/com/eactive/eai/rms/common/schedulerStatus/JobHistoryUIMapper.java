package com.eactive.eai.rms.common.schedulerStatus;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.eactive.eai.data.mapper.GenericMapper;
import com.eactive.eai.rms.data.entity.man.scheduler.JobHistory;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface JobHistoryUIMapper extends GenericMapper<JobHistoryUI, JobHistory> {

}
