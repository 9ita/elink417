package com.eactive.eai.rms.onl.manage.comm.routing;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RoutingUI {

	@JsonProperty("ROUTNAME")
	private String routName;

	@JsonProperty("MOTIVROUTURINAME")
	private String motivRoutUriName;

	@JsonProperty("NONMOTIVROUTURINAME")
	private String nonMotivRoutUriName;

	@JsonProperty("LAYERDSTCD")
	private String layerDstcd;

}
