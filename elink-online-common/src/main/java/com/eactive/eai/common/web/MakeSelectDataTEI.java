package com.eactive.eai.common.web;

import jakarta.servlet.jsp.tagext.TagData;
import jakarta.servlet.jsp.tagext.TagExtraInfo;
import jakarta.servlet.jsp.tagext.VariableInfo;

public class MakeSelectDataTEI extends TagExtraInfo {
	public VariableInfo[] getVariableInfo(TagData data) {
		return new VariableInfo[] { new VariableInfo(data.getAttributeString("id"), data.getAttributeString("type"),
				true, VariableInfo.NESTED), };
	}
}
