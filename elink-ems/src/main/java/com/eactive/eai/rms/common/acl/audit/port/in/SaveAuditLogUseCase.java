package com.eactive.eai.rms.common.acl.audit.port.in;

public interface SaveAuditLogUseCase {

	public void log(String systemCode, String logType, String command, String remoteAddress, String userId,
			String parameters);

}
