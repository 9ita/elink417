package com.eactive.eai.rms.common;

import com.eactive.eai.rms.common.interceptor.InterceptorSkipController;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HealthCheckController implements InterceptorSkipController {

    @RequestMapping("/healthcheck.do")
    public ResponseEntity<String> healthcheck() {
        return ResponseEntity.ok("OK");
    }

}