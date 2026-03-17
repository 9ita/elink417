package com.eactive.eai.rms.onl.loader.vo;

public class RuleFileResource {

   private final String fileName;
   private final String fileContent;

   public RuleFileResource(String fileName, String fileContent) {
      this.fileName = fileName;
      this.fileContent = fileContent;
   }

   public String getFileName() {
      return fileName;
   }

   public String getFileContent() {
      return fileContent;
   }

}