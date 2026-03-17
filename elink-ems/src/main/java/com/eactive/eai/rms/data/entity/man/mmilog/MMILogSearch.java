package com.eactive.eai.rms.data.entity.man.mmilog;

import lombok.Data;

@Data
public class MMILogSearch {

	private String searchStartTime;

	private String searchEndTime;

	private String searchEaiSvcName;

	private String searchDeployId;

	private String searchActionType;

	private String searchResultCd;
}
