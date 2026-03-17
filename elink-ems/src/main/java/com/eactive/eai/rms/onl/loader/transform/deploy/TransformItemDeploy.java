package com.eactive.eai.rms.onl.loader.transform.deploy;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TransformItemDeploy {

   @JsonProperty("TransformName")
   private String cnvsnname;

   @JsonProperty("ResultPath")
   private String cnvsnrsultitempathname;

   @JsonProperty("Command")
   private String cnvsncmdname;

   @JsonProperty("Default")
   private String cnvsnitembascval;

   @JsonProperty("TransformSequence")
   private Integer cnvsnitemserno;

}
