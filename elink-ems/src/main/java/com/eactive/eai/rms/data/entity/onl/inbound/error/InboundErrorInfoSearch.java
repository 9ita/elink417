package com.eactive.eai.rms.data.entity.onl.inbound.error;

import lombok.Data;

@Data
public class InboundErrorInfoSearch {

	private String searchEaiSvcSerNo;
	private String searchAdptrBzwkGroupName;
	private String searchEaiErrCd;
	private String searchEaiSevrInstncName;

	private String searchStartDate;
	private String searchEndDate;

	private String searchEaiSvcName;
	private String searchEaiErrDstcd;

}
