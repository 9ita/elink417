package com.eactive.eai.rms.onl.transaction.tracking.ui;

import lombok.Data;

import java.util.List;

@Data
public class HttpAdapterExtraLogUI {
    private String guid;
    private int serviceProcessNumber;
    private String adapterGroupName;
    private String adapterName;
    private String url;
    private String httpMethod;
    private int httpStatus;
    List<HttpAdapterExtraHeaderUI> headerList;
}
