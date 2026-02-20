package com.eactive.eai.common.logger;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class HttpAdapterExtraHeaderVo implements Serializable {
    private String name;
    private String value;
}
