package com.eactive.eai.rms.onl.loader.vo;

import com.eactive.eai.rms.onl.loader.intf.deploy.EAIMessageDeploy;
import com.eactive.eai.rms.onl.loader.layout.deploy.LayoutDeploy;
import com.eactive.eai.rms.onl.loader.transform.deploy.TransformDeploy;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class InterfaceDeployPack {
    private EAIMessageDeploy eaiMessageDeploy;

    private List<LayoutDeploy> layoutDeployList = new ArrayList<>();

    private List<TransformDeploy> transformDeployList = new ArrayList<>();
}
