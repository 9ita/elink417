package com.eactive.eai.rms.onl.loader.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * parseEaiXml에서 파싱된 전체 데이터를 담는 컨테이너 DTO
 * 기존 parseEaiXmlToTxt가 반환하던 HashMap을 대체
 */
public class ParsedDataDto {

	// 4개의 Layout (KS, KR, AS, AR)
	private List<LayoutDataDto> layoutDataList;

	// 2개의 Transform (TS, TR)
	private List<TransformDataDto> transformDataList;

	// 1개의 Interface
	private InterfaceDataDto interfaceData;

	// 표준 메시지 키 (전체 공유용)
	private String stdMsgKey;

	public ParsedDataDto() {
		this.layoutDataList = new ArrayList<>();
		this.transformDataList = new ArrayList<>();
	}

	public List<LayoutDataDto> getLayoutDataList() {
		return layoutDataList;
	}

	public void setLayoutDataList(List<LayoutDataDto> layoutDataList) {
		this.layoutDataList = layoutDataList;
	}

	public List<TransformDataDto> getTransformDataList() {
		return transformDataList;
	}

	public void setTransformDataList(List<TransformDataDto> transformDataList) {
		this.transformDataList = transformDataList;
	}

	public InterfaceDataDto getInterfaceData() {
		return interfaceData;
	}

	public void setInterfaceData(InterfaceDataDto interfaceData) {
		this.interfaceData = interfaceData;
	}

	public String getStdMsgKey() {
		return stdMsgKey;
	}

	public void setStdMsgKey(String stdMsgKey) {
		this.stdMsgKey = stdMsgKey;
	}

	public void addLayoutData(LayoutDataDto layoutData) {
		this.layoutDataList.add(layoutData);
	}

	public void addTransformData(TransformDataDto transformData) {
		this.transformDataList.add(transformData);
	}
}
