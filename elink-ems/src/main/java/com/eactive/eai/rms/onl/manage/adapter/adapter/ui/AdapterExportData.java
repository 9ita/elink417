package com.eactive.eai.rms.onl.manage.adapter.adapter.ui;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdapterExportData {
    private AdapterGroupUI adapterGroupUI;
    private byte[] exportFileContent;
}
