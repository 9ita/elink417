package com.eactive.eai.rms.data.entity.onl.eaimsg;

import lombok.Data;

@Data
public class EAIMessageUISearch {

	private String searchEaiSvcName;
	private String searchEaiBzwkDstcd;
	private String searchEaiSvcDesc;
	private String searchSvcMotivUsedStcd;
	private String searchFlowControl;
	private String searchTranType;
	private String searchQueueName;

	private String rmsMenuAuth;
	private String searchPsvintfacdsticName;
	private String searchExtBizCd;

	private String tranChangeSim;
	private String searchRefKey;

	private String searchTargetAdapter;

}
