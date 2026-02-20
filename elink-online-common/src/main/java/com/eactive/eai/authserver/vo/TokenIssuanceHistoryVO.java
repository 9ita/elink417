package com.eactive.eai.authserver.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TokenIssuanceHistoryVO {
	private Integer id;

	private String clientid;

	private String clientname;

	private String granttype;

	private String scope;

	private String accesstokenvalidityseconds;

	private String ipaddr;

	private String httpstatus;

	private LocalDateTime issuedat;
}
