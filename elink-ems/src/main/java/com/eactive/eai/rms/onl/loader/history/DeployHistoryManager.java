package com.eactive.eai.rms.onl.loader.history;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.rms.data.entity.man.mmilog.MMILog;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILogId;
import com.eactive.eai.rms.data.entity.man.mmilog.MMILogRepository;

/**
 * [추가 2026-01-24] 배포이력 관리 클래스
 * TransactionLoader2ServiceImpl에서 분리
 * - TSEAIRM26 테이블 (MMILog) 관련 배포이력 관리
 * - VERINFO 증가 로직
 */
@Component
public class DeployHistoryManager {

	private static final Logger logger = Logger.getLogger(DeployHistoryManager.class);

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private MMILogRepository mmiLogRepository;

	/**
	 * 이전 배포 내용과 동일한지 비교
	 * @param eaiSvcName EAI 서비스명
	 * @param newContent 새로 배포할 XML content
	 * @return 동일하면 true, 다르면 false
	 */
	public boolean isSameAsLastDeployContent(String eaiSvcName, String newContent) {
		try {
			if (newContent == null || newContent.isEmpty()) {
				logger.debug("[버전비교] newContent가 비어있음");
				return false;
			}

			logger.debug("[버전비교] 이전 배포 조회 - eaiSvcName: " + eaiSvcName);
			// findFirst 메서드 사용 (NonUniqueResultException 방지)
			Optional<MMILog> lastLog = mmiLogRepository.findFirstByIdEaiSvcNameOrderByIdMsgDpstHmsDesc(eaiSvcName);

			if (!lastLog.isPresent()) {
				logger.info("[버전비교] 이전 배포 이력 없음 (신규 배포) - eaiSvcName: " + eaiSvcName);
				return false;
			}

			String lastContent = lastLog.get().getContent();
			if (lastContent == null) {
				logger.info("[버전비교] 이전 배포 content가 null - eaiSvcName: " + eaiSvcName);
				return false;
			}

			boolean isSame = lastContent.equals(newContent);
			if (isSame) {
				logger.info("[버전비교] 이전 배포와 동일한 내용 - eaiSvcName: " + eaiSvcName);
			} else {
				logger.debug("[버전비교] 이전 배포와 다른 내용 - eaiSvcName: " + eaiSvcName + ", lastLen: " + lastContent.length() + ", newLen: " + newContent.length());
			}
			return isSame;

		} catch (Exception e) {
			logger.warn("[버전비교] 조회 실패 - eaiSvcName: " + eaiSvcName, e);
		}
		return false;
	}

	/**
	 * HE01 VERINFO를 1 증가
	 * @param interfaceId Interface ID
	 * @return 증가된 버전 (실패 시 "00001")
	 */
	public String incrementVerinfo(String interfaceId) {
		String newVerinfo = "00001";
		try {
			int updated = entityManager.createNativeQuery(
				"UPDATE TSEAIHE01 SET VERINFO = LPAD(TO_NUMBER(NVL(VERINFO, '00000')) + 1, 5, '0') WHERE EAISVCNAME LIKE :pattern")
				.setParameter("pattern", interfaceId + "%")
				.executeUpdate();

			// 증가된 버전 조회
			if (updated > 0) {
				try {
					Object verinfoObj = entityManager.createNativeQuery(
						"SELECT VERINFO FROM TSEAIHE01 WHERE EAISVCNAME LIKE :pattern")
						.setParameter("pattern", interfaceId + "%")
						.setMaxResults(1)
						.getSingleResult();
					if (verinfoObj != null) {
						newVerinfo = verinfoObj.toString();
					}
				} catch (Exception e) {
					logger.debug("[incrementVerinfo] VERINFO query failed after update");
				}
			}

			logger.info("[incrementVerinfo] VERINFO incremented - interfaceId: " + interfaceId + ", updated: " + updated + ", newVerinfo: " + newVerinfo);
		} catch (Exception e) {
			logger.error("[incrementVerinfo] VERINFO increment failed", e);
		}
		return newVerinfo;
	}

	/**
	 * 배포이력 저장 (TSEAIRM26)
	 * @param interfaceId Interface ID (파일명 기반, fallback용)
	 * @param actionType Action type (U: Upload, D: Delete)
	 * @param serviceType Service type
	 * @param content XML content (null for delete)
	 * @param verinfo Version info (null이면 "00000" 사용)
	 * @param author HE01 AUTHOR 값 (DEPLOYID로 저장, null이면 "SYSTEM")
	 * @param eaiSvcName HE01 EAISVCNAME 값 (EAISVCNAME으로 저장, null이면 interfaceId 사용)
	 * @param resultCd Result code (SUCCESS, ERROR)
	 * @param resultMsg Result message
	 */
	public void insertDeployHistory(String interfaceId, String actionType, String serviceType, String content, String verinfo, String author, String eaiSvcName, String resultCd, String resultMsg) {
		try {
			// Current timestamp (yyyyMMddHHmmssSSS)
			String msgDpstHms = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());

			// verinfo가 null이면 기본값 사용
			if (verinfo == null || verinfo.isEmpty()) {
				verinfo = "00000";
			}

			// author가 null이면 기본값 사용
			String deployId = (author != null && !author.isEmpty()) ? author : "SYSTEM";

			// eaiSvcName이 null이면 interfaceId 사용
			String actualEaiSvcName = (eaiSvcName != null && !eaiSvcName.isEmpty()) ? eaiSvcName : interfaceId;

			// JPA Entity 방식으로 저장 - EAISVCNAME 컬럼 사용
			MMILogId mmiLogId = new MMILogId(msgDpstHms, actualEaiSvcName);
			MMILog mmiLog = new MMILog();
			mmiLog.setId(mmiLogId);
			mmiLog.setVerinfo(verinfo);
			mmiLog.setActionType(actionType);
			mmiLog.setDeployId(deployId);
			mmiLog.setContent(content);
			mmiLog.setResultCd(resultCd);
			mmiLog.setResultMsg(resultMsg != null && resultMsg.length() > 500 ? resultMsg.substring(0, 500) : resultMsg);

			mmiLogRepository.save(mmiLog);

			logger.info("[insertDeployHistory] History saved - eaiSvcName: " + actualEaiSvcName + ", actionType: " + actionType + ", verinfo: " + verinfo + ", deployId: " + deployId + ", resultCd: " + resultCd);

		} catch (Exception e) {
			logger.error("[insertDeployHistory] History save failed", e);
		}
	}
}
