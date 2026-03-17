package com.eactive.eai.rms.onl.loader.service;

import java.util.HashMap;

// [수정 2025-12-27] jdom2 마이그레이션 - jdom2 라이브러리 사용
import org.jdom2.Element;

// [추가 2025-12-29] JPA 마이그레이션 - TransactionLoader2Service 인터페이스 (JPA 버전)
// [정리 2026-01-03] control=upload 플로우에서 사용되는 메서드만 유지
public interface TransactionLoader2Service{

	/**
	 * 인터페이스 타입 조회
	 * control=upload 플로우에서 사용
	 */
	public HashMap<String, String> getIterfaceType(Element element) throws Exception;

	/**
	 * EIMS 전문 로딩 (Layout, Transform, Interface)
	 * control=upload 플로우에서 사용
	 * [수정 2025-12-28] JPA 마이그레이션으로 DataSourceType 파라미터 제거
	 * [수정 2026-01-15] actionType 파라미터 추가 (U: 업로드, D: 삭제)
	 */
	public HashMap<String, Object> insertEIMSLoad(String method, String serviceType,
			String bzwkDstcd, String fileName, Element element, String actionType) throws Exception;

	/**
	 * [추가 2026-01-14] 인터페이스 관련 데이터 삭제
	 * [수정 2026-01-15] bzwkDstcd 파라미터 추가, actionType 파라미터 추가
	 * HE01, HE02, TR07, TR08, TR01, TR02, TR03, FR01, MS02 등 삭제
	 * @param interfaceId 인터페이스 ID (예: CBSOR0000005)
	 * @param serviceType 서비스 타입 (예: FEP)
	 * @param bzwkDstcd 업무구분코드 (예: CBS)
	 * @param actionType 액션유형 (D: 삭제)
	 * @return 삭제 결과
	 */
	public HashMap<String, Object> deleteEIMSData(String interfaceId, String serviceType, String bzwkDstcd, String actionType) throws Exception;
}
