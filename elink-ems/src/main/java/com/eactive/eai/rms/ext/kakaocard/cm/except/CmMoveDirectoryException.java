package com.eactive.eai.rms.ext.kakaocard.cm.except;

public class CmMoveDirectoryException extends RuntimeException {

   public CmMoveDirectoryException() {
      super();
   }

   public CmMoveDirectoryException(String message, Throwable cause, boolean enableSuppression,
         boolean writableStackTrace) {
      super(message, cause, enableSuppression, writableStackTrace);
   }

   public CmMoveDirectoryException(String message, Throwable cause) {
      super(message, cause);
   }

   public CmMoveDirectoryException(String message) {
      super(message);
   }

   public CmMoveDirectoryException(Throwable cause) {
      super(cause);
   }

}