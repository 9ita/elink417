package com.eactive.eai.rms.common.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data

public abstract class AbstractTree {

	private Object id;

	private Object parent;

	private int level;

	@JsonProperty("expanded")
	private boolean expanded;

	@JsonProperty("isLeaf")
	private boolean leaf;

}
