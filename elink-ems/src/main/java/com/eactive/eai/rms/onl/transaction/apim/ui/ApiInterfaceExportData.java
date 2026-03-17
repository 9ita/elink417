package com.eactive.eai.rms.onl.transaction.apim.ui;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiInterfaceExportData {
    private ApiInterfaceUI apiInterfaceUI;
    private byte[] exportFileContent;
}
