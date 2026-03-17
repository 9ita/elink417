package com.eactive.eai.rms.onl.loader.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Transform 데이터를 담는 DTO
 * TSEAITR01 (Transform), TSEAITR02 (TransformType), TSEAITR03 (TransformItem) 데이터 포함
 */
public class TransformDataDto {

	private String transformName;
	private String userId;

	// TSEAITR01 데이터
	private List<HashMap<String, String>> transformList;

	// TSEAITR02 데이터
	private List<HashMap<String, String>> transformTypeList;

	// TSEAITR03 데이터
	private List<HashMap<String, String>> transformItemList;

	public TransformDataDto() {
		this.transformList = new ArrayList<>();
		this.transformTypeList = new ArrayList<>();
		this.transformItemList = new ArrayList<>();
	}

	public String getTransformName() {
		return transformName;
	}

	public void setTransformName(String transformName) {
		this.transformName = transformName;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public List<HashMap<String, String>> getTransformList() {
		return transformList;
	}

	public void setTransformList(List<HashMap<String, String>> transformList) {
		this.transformList = transformList;
	}

	public List<HashMap<String, String>> getTransformTypeList() {
		return transformTypeList;
	}

	public void setTransformTypeList(List<HashMap<String, String>> transformTypeList) {
		this.transformTypeList = transformTypeList;
	}

	public List<HashMap<String, String>> getTransformItemList() {
		return transformItemList;
	}

	public void setTransformItemList(List<HashMap<String, String>> transformItemList) {
		this.transformItemList = transformItemList;
	}

	public void addTransformData(HashMap<String, String> data) {
		this.transformList.add(data);
	}

	public void addTransformTypeData(HashMap<String, String> data) {
		this.transformTypeList.add(data);
	}

	public void addTransformItemData(HashMap<String, String> data) {
		this.transformItemList.add(data);
	}
}
