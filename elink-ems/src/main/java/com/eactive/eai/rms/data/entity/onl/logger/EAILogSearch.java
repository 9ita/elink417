package com.eactive.eai.rms.data.entity.onl.logger;

import lombok.Data;

@Data

public class EAILogSearch {

	// list
	private String authChk;
	private String loginId;
	private String searchGuid;
	private String searchStartTime;
	private String searchEndTime;
	private String searchEaiBzwkDstcd;
	private String searchEaiSvcSerno;
	private String searchEaiSvcName;
	private String searchKeyMgtMsgCtnt;
	private String searchTrackAsisKey1Ctnt;
	private String searchTrackAsisKey2Ctnt;
	private String searchTrackAsisKey3Ctnt;
	private String searchTrackAsisKey4Ctnt;
	private String searchErrorYn;
	private String searchLogPrcssSerno;
	private String searchExtBizCd;
	private String searchRefKey;

}
