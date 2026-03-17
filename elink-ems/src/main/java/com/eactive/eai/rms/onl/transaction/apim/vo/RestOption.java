package com.eactive.eai.rms.onl.transaction.apim.vo;

import lombok.Data;

@Data
public class RestOption {
    String extraPath;
    String method;
    String contentType;
    String type;
}
