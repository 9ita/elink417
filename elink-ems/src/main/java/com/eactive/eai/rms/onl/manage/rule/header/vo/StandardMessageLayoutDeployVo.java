package com.eactive.eai.rms.onl.manage.rule.header.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = { "layoutName" })
public class StandardMessageLayoutDeployVo {

	private String layoutName;

	private String layoutDesc;

}
