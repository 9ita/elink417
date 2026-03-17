package com.eactive.eai.rms.onl.transaction.tracking;

import lombok.Data;

@Data
public class BizGridItem {
    private int rownum;
	private String name;
	private String desc;
	private String value;
	private String len;
}
