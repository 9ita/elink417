package com.eactive.eai.rms.data.entity.man.chnlInfoIntegration;

import lombok.Data;

@Data
public class ChnlInfoIntegrationSearch {

   private String serviceType;
   private String searchDataDstcd;
   private String searchChnnl;
   private String searchQueueName;
   private String searchCodeName;

}