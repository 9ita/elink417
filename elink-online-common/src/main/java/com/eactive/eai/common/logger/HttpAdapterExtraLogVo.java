package com.eactive.eai.common.logger;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class HttpAdapterExtraLogVo implements Serializable {
    private String guid;
    private int serviceProcessNumber;
    private String adapterGroupName;
    private String adapterName;
    private String url;
    private String httpMethod;
    private int httpStatus;
    List<HttpAdapterExtraHeaderVo> headerList;
}
