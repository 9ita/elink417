package com.eactive.eai.rms.data.entity.onl.logger;

import com.eactive.eai.data.entity.onl.logger.EAILog;

import lombok.Data;

@Data

public class EAILogDto {

	private EAILog eaiLog;

	private String eaiSvcDesc;

	public EAILogDto(EAILog eaiLog, String eaiSvcDesc) {
		this.eaiLog = eaiLog;
		this.eaiSvcDesc = eaiSvcDesc;
	}

}
