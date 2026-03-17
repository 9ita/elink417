package com.eactive.eai.rms.common.scheduler.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data

public class ScheduleInfo {

   @JsonProperty("ONMEMORY")
   private String onMemory;

   @JsonProperty("STARTTIME")
   private String startTime;

   @JsonProperty("ENDTIME")
   private String endTime;

   @JsonProperty("PREVIOUSFIRETIME")
   private String previousFireTime;

   @JsonProperty("NEXTFIRETIME")
   private String nextFireTime;

   @JsonProperty("ISCONCURRENTEXCEPTIONDISALLOWED")
   private String isConcurrentExectionDisallowed;

   @JsonProperty("ISPERSISTJOBDATAAFTEREXECUTION")
   private String isPersistJobDataAfterExecution;

   @JsonProperty("ISDURABLE")
   private String isDurable;
}
