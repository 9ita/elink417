package com.eactive.eai.rms.common.acl.audit.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class AuditProperties {

	private final String filepath;

	private final String exceptFilepath;

	private final boolean auditable;

}
