package com.eactive.eai.rms.ext.kakaocard.cm.except;

public class CmInsertException extends RuntimeException {

   public CmInsertException() {
      super();
   }

   public CmInsertException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
      super(message, cause, enableSuppression, writableStackTrace);
   }

   public CmInsertException(String message, Throwable cause) {
      super(message, cause);
   }

   public CmInsertException(String message) {
      super(message);
   }

   public CmInsertException(Throwable cause) {
      super(cause);
   }

}