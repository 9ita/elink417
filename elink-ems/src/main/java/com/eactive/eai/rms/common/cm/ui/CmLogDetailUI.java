package com.eactive.eai.rms.common.cm.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.hibernate.annotations.Comment;

import java.util.HashMap;

@Data

public class CmLogDetailUI {

   @JsonProperty("GUID")
   @Comment("GUID")
   private String guid;

   @JsonProperty("RESOURCE_PATH")
   @Comment("경로")
   private String resource_path;

   @JsonProperty("RESOURCE_NAME")
   @Comment("파일명")
   private String resource_name;

   @JsonProperty("RESOURCE_CONTENT")
   @Comment("내용")
   private String resource_content;

   @JsonProperty("RESOURCE_DATA")
   @Comment("데이터")
   private HashMap resource_data;
}