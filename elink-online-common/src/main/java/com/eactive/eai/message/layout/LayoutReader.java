package com.eactive.eai.message.layout;

import java.util.ArrayList;

import com.eactive.eai.message.StandardItem;

public interface LayoutReader {
	public ArrayList<StandardItem> parse(String fileParh) throws Exception;
}
