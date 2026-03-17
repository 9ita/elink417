package com.eactive.eai.rms.ext.kakaocard.cm;

import java.util.List;

import com.eactive.eai.rms.kakao.datasource.UseTruncateDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
   public class KakaoCardCmServiceFactory {
   
   @Autowired
   private List<KakaoCardCmService> cmServiceList;

   // Transaction 외부에서 DataSource Switch 하기 위해 Annotation 처리 하였음.
   @UseTruncateDataSource
   public KakaoCardCmService create(String serviceType) {
      return cmServiceList.stream()
            .filter(service -> service.supportsType(serviceType)).findFirst()
            .orElseThrow(() -> new RuntimeException("No Matched Service With ServiceType: " + serviceType));
   }

}