package com.eactive.eai.rms.onl.transaction.apim.ui;

import com.eactive.eai.rms.onl.manage.rule.layout.ui.LayoutUI;
import com.eactive.eai.rms.onl.manage.rule.transform2.ui.TransformUI;
import lombok.Data;

import java.util.List;

@Data
public class ApiInterfaceReloadSyncSet {
    private ApiInterfaceUI apiInterfaceUI;
    private List<LayoutUI> layoutUIList;
    private List<TransformUI> transformUIList;
}
