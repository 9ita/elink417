package com.eactive.eai.rms.onl.manage.serviceinfo.addqueue;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data

public class AddQueueUI {

   private String dataDstcd;
   private String serviceType;
   private String codeName;

   @JsonProperty("CHNNL")
   private String chnnl;

   @JsonProperty("GUBUN")
   private String gubun;

   @JsonProperty("NODENAME")
   private String nodeName;

   @JsonProperty("QUEUENAME")
   private String queueName;

}