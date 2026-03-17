package com.eactive.eai.rms.data.entity.onl.transform;

import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;

import lombok.Data;

@Data

public class TransformEaiMessage {

	private TransformEntity transformEntity;

	private String eaiSvcName;
	private String eaiBzwkDstcd;
	private String eaiSvcDesc;

	public TransformEaiMessage(TransformEntity transformEntity, String eaiSvcName, String eaiBzwkDstcd,
			String eaiSvcDesc) {
		super();
		this.transformEntity = transformEntity;
		this.eaiSvcName = eaiSvcName;
		this.eaiBzwkDstcd = eaiBzwkDstcd;
		this.eaiSvcDesc = eaiSvcDesc;
	}

}
