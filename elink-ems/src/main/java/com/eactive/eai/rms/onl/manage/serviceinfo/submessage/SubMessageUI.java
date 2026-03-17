package com.eactive.eai.rms.onl.manage.serviceinfo.submessage;

import java.util.List;

import com.eactive.eai.rms.onl.manage.serviceinfo.subdefault.SubExtendedColumnDefinitionUI;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public class SubMessageUI {

	/** 비표준메시지 서비스키 */
	@JsonProperty("BZWKSVCKEYNAME")
	private String bzwkSvcKeyName;

	@JsonProperty("CONVERTEDIFID")
	private String interfaceIdForDisplay;

	@JsonProperty("rows")
	private List<SubMessageItemUI> subMessageItems;

	@JsonProperty("keys")
	private List<SubExtendedColumnDefinitionUI> subExtendedColumnDefinitionUIs;

}
