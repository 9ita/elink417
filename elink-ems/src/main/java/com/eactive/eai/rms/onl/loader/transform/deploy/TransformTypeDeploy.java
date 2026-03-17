package com.eactive.eai.rms.onl.loader.transform.deploy;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TransformTypeDeploy {

   /** 변환명 */
   @JsonProperty("TransformName")
   private String cnvsnname;

   /** 레이아웃명 */
   @JsonProperty("LayoutName")
   private String loutname;

   /** 소스결과구분코드 */
   @JsonProperty("SourceTargetType")
   private String sourcrsultdstcd;

}
