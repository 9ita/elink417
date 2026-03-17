package com.eactive.eai.rms.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;

public class SchemaIdVO implements Serializable {

   @JsonIgnore
	private String schemaId;
   @JsonIgnore
	private String loginId;

	public String getSchemaId() {
		return schemaId;
	}

	public void setSchemaId(String schemaId) {
		this.schemaId = schemaId;
	}

	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

}
