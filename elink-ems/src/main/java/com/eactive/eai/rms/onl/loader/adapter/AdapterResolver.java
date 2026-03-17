package com.eactive.eai.rms.onl.loader.adapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.eactive.eai.common.message.loader.ServiceMessageLoader;
import com.eactive.eai.data.entity.onl.adapter.Adapter;
import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.entity.onl.adapter.AdapterProp;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.unifbwk.UnifBwkTp;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupEMSRepository;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterGroupService;
import com.eactive.eai.rms.data.entity.onl.adapter.AdapterPropService;
import com.eactive.eai.rms.data.entity.onl.unifbwk.UnifBwkTpService;

/**
 * [추가 2026-01-24] 어댑터 조회/결정 로직 담당 클래스
 * TransactionLoader2ServiceImpl에서 분리
 * - 어댑터 그룹 조회
 * - 어댑터 속성 조회
 * - TO-BE 어댑터 명명 규칙 기반 조회
 */
@Component
public class AdapterResolver {

	private static final Logger logger = Logger.getLogger(AdapterResolver.class);

	@Autowired
	private ServiceMessageLoader serviceMessageLoader;

	@Autowired
	private AdapterGroupService adapterGroupService;

	@Autowired
	private AdapterPropService adapterPropService;

	@Autowired
	private UnifBwkTpService unifBwkTpService;

	@Autowired
	private AdapterGroupEMSRepository adapterGroupEMSRepository;

	/**
	 * 인터페이스별 어댑터 목록 조회 (HE02 기반)
	 */
	public List<Map<String, Object>> interfaceAdapterList(String interfaceS) {
		List<Map<String, Object>> InterfaceAdapList = new ArrayList<>();

		try {
			// JPA로 서비스 메시지 조회 (TSEAIHE02)
			List<ServiceMessageEntity> serviceMessages =
				serviceMessageLoader.findByEaisvcname(interfaceS);

			if (serviceMessages != null) {
				for (ServiceMessageEntity sm : serviceMessages) {
					HashMap<String, Object> map = new HashMap<>();
					map.put("EAISVCNAME", sm.getId().getEaisvcname());
					map.put("SVCPRCSSNO", sm.getId().getSvcprcssno());
					map.put("PSVSYSADPTRBZWKGROUPNAME", sm.getPsvsysadptrbzwkgroupname());
					map.put("RESTOPTION", sm.getRestoption());
					InterfaceAdapList.add(map);
				}
			}
		} catch (Exception e) {
			logger.debug("interfaceAdapterList 조회 실패 (데이터 미저장 상태일 수 있음): " + e.getMessage());
		}
		return InterfaceAdapList;
	}

	/**
	 * 전체 어댑터 그룹 목록 조회
	 */
	public List<Map<String, String>> adapterSelectList() {
		List<Map<String, String>> AdapterList = new ArrayList<>();
		Iterable<AdapterGroup> adapterGroups = adapterGroupService.findAll();

		for (AdapterGroup ag : adapterGroups) {
			HashMap<String, String> map = new HashMap<>();
			map.put("ADPTRBZWKGROUPNAME", ag.getAdptrbzwkgroupname());
			map.put("ADPTRMSGPTRNCD", ag.getAdptrmsgptrncd());
			map.put("EAIBZWKDSTCD", ag.getEaibzwkdstcd());
			map.put("ADPTRCD", ag.getAdptrcd());
			map.put("ADPTRMSGDSTCD", ag.getAdptrmsgdstcd());
			map.put("ADPTRIODSTCD", ag.getAdptriodstcd());
			map.put("REFCLSNAME", ag.getRefclsname());
			map.put("SNDRCVHMSLOGYN", ag.getSndrcvhmslogyn());
			map.put("ADPTRUSEYN", ag.getAdptruseyn());
			map.put("SPCFCLUUSEYN", ag.getSpcfcluuseyn());
			map.put("ADPTRBZWKGROUPDESC", ag.getAdptrbzwkgroupdesc());
			AdapterList.add(map);
		}

		return AdapterList;
	}

	/**
	 * 업무구분 목록 조회
	 */
	public List<Map<String, String>> bzwrList() {
		List<Map<String, String>> bzwrList = new ArrayList<>();
		Iterable<UnifBwkTp> unifBwkTps = unifBwkTpService.findAll();

		for (UnifBwkTp ubk : unifBwkTps) {
			HashMap<String, String> map = new HashMap<>();
			map.put("EAIBZWKDSTCD", ubk.getEaibzwkdstcd());
			map.put("BZWKDSTICDESC", ubk.getBzwkdsticdesc());
			bzwrList.add(map);
		}
		return bzwrList;
	}

	/**
	 * 어댑터 그룹별 속성 목록 조회
	 */
	public List<Map<String, String>> selectListByAdapterGroupName(String adptrbzwkgroupname) {
		List<Map<String, String>> AdaptPropList = new ArrayList<>();

		Optional<AdapterGroup> agOpt = adapterGroupService.findByIdWithAdapters(adptrbzwkgroupname);

		if (agOpt.isPresent()) {
			AdapterGroup ag = agOpt.get();

			// 어댑터 그룹의 어댑터들을 조회
			if (ag.getAdapters() != null) {
				for (Adapter adapter : ag.getAdapters()) {
					if (adapter.getAdapterPropGroup() != null && adapter.getAdapterPropGroup().getAdapterProps() != null) {
						for (AdapterProp prop : adapter.getAdapterPropGroup().getAdapterProps()) {
							HashMap<String, String> map = new HashMap<>();
							map.put("PRPTYGROUPNAME", prop.getId().getPrptygroupname());
							map.put("PRPTYNAME", prop.getId().getPrptyname());
							map.put("PRPTY2VAL", prop.getPrpty2val());
							AdaptPropList.add(map);
						}
					}
				}
			}
		}
		return AdaptPropList;
	}

	/**
	 * 프로퍼티 그룹별 속성 목록 조회
	 */
	public List<Map<String, String>> selectListByPropertyGroupName(String groupname) {
		return adapterPropService.findByPropertyGroupName(groupname);
	}

	/**
	 * TO-BE 어댑터 명명 규칙 기반 어댑터 조회
	 * - 당발 (1): 내부시스템 → 대외기관
	 * - 타발 (2): 대외기관 → 내부시스템
	 *
	 * @param tbObDscd 당발(1)/타발(2) 구분
	 * @param frotIstsCd 대외기관 업무코드
	 * @param sourceSysCd 송신 시스템 코드
	 * @param targetSysCd 수신 시스템 코드
	 * @param frotBzwrCd 대외 업무 코드
	 * @return INBOUND, OUTBOUND 어댑터 목록을 담은 Map
	 */
	public Map<String, List<AdapterGroup>> findAdaptersToBeNaming(String tbObDscd, String frotIstsCd, String sourceSysCd, String targetSysCd, String frotBzwrCd) {
		Map<String, List<AdapterGroup>> result = new HashMap<>();

		try {
			if ("1".equals(tbObDscd)) {
				// 당발 (1): 내부시스템 → 대외기관
				logger.debug("[TO-BE 당발] 내부시스템(" + sourceSysCd + ") → 대외기관(" + targetSysCd + "), 업무코드: " + frotBzwrCd);

				// INBOUND: 내부 백엔드시스템 INBOUND 어댑터 (내부에서 수신)
				logger.debug("[TO-BE 당발 INBOUND] 검색 패턴: IN_" + sourceSysCd + "_%_S%");
				List<AdapterGroup> inboundAdapters = adapterGroupEMSRepository.findInternalInboundAdapter(sourceSysCd);
				logger.debug("[TO-BE 당발 INBOUND] 내부시스템 서버 어댑터 후보: " + inboundAdapters.size());

				for (AdapterGroup ag : inboundAdapters) {
					logger.debug("[TO-BE 당발 INBOUND] 후보: " + ag.getAdptrbzwkgroupname() + ", EAIBZWKDSTCD=" + ag.getEaibzwkdstcd());
				}

				result.put("INBOUND", inboundAdapters);

				// OUTBOUND: 대외기관 OUTBOUND 어댑터 (대외기관으로 송신)
				logger.debug("[TO-BE 당발 OUTBOUND] 검색 패턴: EX_" + frotIstsCd + "_" + frotBzwrCd + "%");
				List<AdapterGroup> outboundAdapters = adapterGroupEMSRepository.findExternalOutboundAdapter(frotIstsCd, frotBzwrCd);
				logger.debug("[TO-BE 당발 OUTBOUND] 대외기관 클라이언트 어댑터 후보: " + outboundAdapters.size());

				for (AdapterGroup ag : outboundAdapters) {
					logger.debug("[TO-BE 당발 OUTBOUND] 후보: " + ag.getAdptrbzwkgroupname());
				}

				result.put("OUTBOUND", outboundAdapters);

			} else if ("2".equals(tbObDscd)) {
				// 타발 (2): 대외기관 → 내부시스템
				logger.debug("[TO-BE 타발] 대외기관(" + sourceSysCd + ") → 내부시스템(" + targetSysCd + "), 업무코드: " + frotBzwrCd);

				// INBOUND: 대외기관 INBOUND 어댑터 (대외기관에서 수신)
				logger.debug("[TO-BE 타발 INBOUND] 검색 패턴: EX_" + sourceSysCd + "_" + frotBzwrCd + "_S%");
				List<AdapterGroup> inboundAdapters = adapterGroupEMSRepository.findExternalInboundAdapter(sourceSysCd, frotBzwrCd);
				logger.debug("[TO-BE 타발 INBOUND] 대외기관 서버 어댑터 후보: " + inboundAdapters.size());

				for (AdapterGroup ag : inboundAdapters) {
					logger.debug("[TO-BE 타발 INBOUND] 후보: " + ag.getAdptrbzwkgroupname());
				}

				result.put("INBOUND", inboundAdapters);

				// OUTBOUND: 내부 백엔드시스템 OUTBOUND 어댑터 (내부시스템으로 송신)
				logger.debug("[TO-BE 타발 OUTBOUND] 검색 패턴: IN_" + targetSysCd + "_%_C%");
				List<AdapterGroup> outboundAdapters = adapterGroupEMSRepository.findInternalOutboundAdapter(targetSysCd);
				logger.debug("[TO-BE 타발 OUTBOUND] 내부시스템 클라이언트 어댑터 후보: " + outboundAdapters.size());

				for (AdapterGroup ag : outboundAdapters) {
					logger.debug("[TO-BE 타발 OUTBOUND] 후보: " + ag.getAdptrbzwkgroupname() + ", EAIBZWKDSTCD=" + ag.getEaibzwkdstcd());
				}

				result.put("OUTBOUND", outboundAdapters);
			}
		} catch (Exception e) {
			logger.error("[TO-BE] 어댑터 조회 중 오류 발생", e);
		}

		return result;
	}

	/**
	 * 어댑터 그룹으로부터 어댑터 코드를 추출
	 * @param adapterGroup 어댑터 그룹 Entity
	 * @return 어댑터 코드 (RESTOUT, WEBTOUT, SOCKETOUT, HTTPOUT)
	 */
	public String extractAdapterCode(AdapterGroup adapterGroup) {
		if (adapterGroup == null || adapterGroup.getAdptrbzwkgroupname() == null) {
			return "";
		}

		String adapterName = adapterGroup.getAdptrbzwkgroupname();

		// EX_로 시작하면 RESTOUT
		if (adapterName.startsWith("EX_")) {
			return "RESTOUT";
		}

		// IN_이 포함되면 어댑터명에서 추출
		if (adapterName.contains("IN_")) {
			if (adapterName.contains("WBT")) {
				return "WEBTOUT";
			} else if (adapterName.contains("NET")) {
				return "SOCKETOUT";
			} else if (adapterName.contains("HTT")) {
				return "HTTPOUT";
			} else if (adapterName.contains("RST")) {
				return "RESTOUT";
			}
		}
		return "";
	}

	/**
	 * HTTP 메서드 코드를 실제 메서드명으로 변환
	 * @param code HTTP 메서드 코드
	 * @return HTTP 메서드명 (GET, POST, PUT, DELETE, PATCH)
	 */
	public String convertHttpMethodCode(String code) {
		if (code == null) return "POST";

		// [수정 2026-01-27] 1:POST, 2:GET, 3:PUT, 4:DELETE로 수정
		switch (code) {
			case "P":
			case "1":
				return "POST";
			case "G":
			case "2":
				return "GET";
			case "U":
			case "3":
				return "PUT";
			case "D":
			case "4":
				return "DELETE";
			case "H":
			case "5":
				return "PATCH";
			default:
				return "POST";
		}
	}
}
