package com.eactive.eai.rms.onl.transaction.apim.ui;

import com.eactive.eai.rms.onl.manage.rule.layout.ui.LayoutUI;
import com.eactive.eai.rms.onl.manage.rule.transform2.ui.TransformUI;
import lombok.Data;

@Data
public class ApiInterfaceExportSetUI {
    private ApiInterfaceUI apiInterfaceUI;
    private LayoutUI inboundRequestLayout;
    private LayoutUI outboundRequestLayout;
    private LayoutUI outboundResponseLayout;
    private LayoutUI inboundResponseLayout;
    private TransformUI requestTransform;
    private TransformUI responseTransform;
}
