package com.eactive.eai.rms.data.entity.man.mmilog;

import lombok.Data;

@Data
public class MMILogSearch {

	private String searchStartTime;

	private String searchEndTime;

	private String searchInterfaceId;

	private String searchLoutName;

	private String searchEaiSevrDstcd;

	private String searchDeployId;

	private String searchCnvsnName;

	private String searchEaiSvcName;
}
