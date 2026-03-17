package com.eactive.eai.rms.data.entity.man.mmilog;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eactive.eai.data.jpa.BaseRepository;
import com.eactive.eai.rms.data.EMSDataSource;

@EMSDataSource
public interface MMILogRepository extends BaseRepository<MMILog, MMILogId> {

	/**
	 * [추가 2026-01-16] 동일 서비스의 이전 버전 조회 (현재 시각보다 이전)
	 * [수정 2026-01-17] interfaceId → eaiSvcName 변경
	 * [수정 2026-01-23] findFirst 사용하여 1건만 반환하도록 변경 (NonUniqueResultException 방지)
	 */
	Optional<MMILog> findFirstByIdEaiSvcNameAndIdMsgDpstHmsLessThanOrderByIdMsgDpstHmsDesc(
			@Param("eaiSvcName") String eaiSvcName, @Param("msgDpstHms") String msgDpstHms);

	/**
	 * [추가 2026-01-16] 동일 서비스의 다음 버전 조회 (현재 시각보다 이후)
	 * [수정 2026-01-17] interfaceId → eaiSvcName 변경
	 * [수정 2026-01-23] findFirst 사용하여 1건만 반환하도록 변경 (NonUniqueResultException 방지)
	 */
	Optional<MMILog> findFirstByIdEaiSvcNameAndIdMsgDpstHmsGreaterThanOrderByIdMsgDpstHmsAsc(
			@Param("eaiSvcName") String eaiSvcName, @Param("msgDpstHms") String msgDpstHms);

	/**
	 * [추가 2026-01-20] 동일 서비스의 최신 배포 이력 조회 (content 비교용)
	 * [수정 2026-01-23] findFirst 사용하여 1건만 반환하도록 변경 (NonUniqueResultException 방지)
	 * @param eaiSvcName EAI 서비스명
	 * @return 가장 최근 배포 이력
	 */
	Optional<MMILog> findFirstByIdEaiSvcNameOrderByIdMsgDpstHmsDesc(@Param("eaiSvcName") String eaiSvcName);

}
