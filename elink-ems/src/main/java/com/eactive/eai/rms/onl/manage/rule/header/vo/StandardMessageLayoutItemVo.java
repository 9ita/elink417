package com.eactive.eai.rms.onl.manage.rule.header.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = { "itemKey" })
public class StandardMessageLayoutItemVo {

	private StandardMessageLayoutItemIdVo itemKey;

	private String itemName;

	private String itemDesc;

	private int itemLevel;

	private int itemType;

	private int arraySize;

	private int fieldType;

	private int dataLength;

	private int dataType;

	private String refFieldPath;

	private String refValue;

	private String defaultValue;

}
