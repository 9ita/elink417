package com.eactive.eai.rms.common.acl.audit.port.in;

public interface IsAuditableUsecase {

	public boolean isAuditable();

	public boolean isAuditableAuditPoint(String userId, String command, String logType, String systemCode);

	public boolean isExceptAuditableAuditPoint(String userId, String command, String logType, String systemCode);

}
