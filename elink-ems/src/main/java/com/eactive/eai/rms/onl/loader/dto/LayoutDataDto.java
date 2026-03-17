package com.eactive.eai.rms.onl.loader.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Layout 데이터를 담는 DTO
 * TSEAITR07 (Layout), TSEAITR08 (LayoutItem) 데이터 포함
 */
public class LayoutDataDto {

	private String layoutName;
	private String layoutType; // BYTES, UJSON 등
	private String interfaceIdSub;
	private String userId;

	// TSEAITR07 데이터
	private List<HashMap<String, String>> layoutList;

	// TSEAITR08 데이터
	private List<HashMap<String, String>> layoutItemList;

	public LayoutDataDto() {
		this.layoutList = new ArrayList<>();
		this.layoutItemList = new ArrayList<>();
	}

	public String getLayoutName() {
		return layoutName;
	}

	public void setLayoutName(String layoutName) {
		this.layoutName = layoutName;
	}

	public String getLayoutType() {
		return layoutType;
	}

	public void setLayoutType(String layoutType) {
		this.layoutType = layoutType;
	}

	public String getInterfaceIdSub() {
		return interfaceIdSub;
	}

	public void setInterfaceIdSub(String interfaceIdSub) {
		this.interfaceIdSub = interfaceIdSub;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public List<HashMap<String, String>> getLayoutList() {
		return layoutList;
	}

	public void setLayoutList(List<HashMap<String, String>> layoutList) {
		this.layoutList = layoutList;
	}

	public List<HashMap<String, String>> getLayoutItemList() {
		return layoutItemList;
	}

	public void setLayoutItemList(List<HashMap<String, String>> layoutItemList) {
		this.layoutItemList = layoutItemList;
	}

	public void addLayoutData(HashMap<String, String> data) {
		this.layoutList.add(data);
	}

	public void addLayoutItemData(HashMap<String, String> data) {
		this.layoutItemList.add(data);
	}
}
