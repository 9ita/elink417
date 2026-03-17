package com.eactive.eai.rms.data.entity.onl.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eactive.eai.data.entity.onl.adapter.AdapterGroup;
import com.eactive.eai.data.jpa.BaseRepository;

public interface AdapterGroupEMSRepository extends BaseRepository<AdapterGroup, String> {

	List<AdapterGroup> findByAdptrcd(String adptrcd, Sort by);

	/**
	 * [수정 2026-01-02] TO-BE 어댑터 명명 규칙 기반 조회 메서드
	 *
	 * 1) 대외기관: EX_[기관코드4]_[대외업무코드4]_[C/S]_[포트]_[시퀀스]
	 * 2) 내부 백엔드: IN_[시스템코드3]_[프로토콜3]_[C/S]_[포트]_[시퀀스]
	 */

	/**
	 * [수정 2026-01-02] 내부 백엔드 INBOUND 어댑터 조회
	 * 패턴: IN_{시스템코드}_%_S_%
	 * 예시: IN_BLF_RST_S_9999_01
	 *
	 * 참고: 프로토콜 코드를 특정할 수 없으므로 와일드카드로 검색하고 첫 번째 결과 사용
	 *
	 * @param syscd 시스템코드 (3자리)
	 * @return 매칭되는 어댑터 리스트
	 */
	@Query("SELECT ag FROM AdapterGroup ag WHERE ag.adptrbzwkgroupname LIKE CONCAT('IN\\_', :syscd, '\\_%\\_S%') ESCAPE '\\' AND ag.adptruseyn = '1' ORDER BY ag.adptrbzwkgroupname")
	List<AdapterGroup> findInternalInboundAdapter(@Param("syscd") String syscd);

	/**
	 * [신규 2026-01-02] 내부 백엔드 OUTBOUND 어댑터 조회 (Client)
	 * 패턴: IN_{시스템코드}_{프로토콜}_C_%
	 * 예시: IN_BLF_RST_C_9999_01
	 *
	 * @param syscd 시스템코드 (3자리)
	 * @return 매칭되는 어댑터 리스트
	 */
	@Query("SELECT ag FROM AdapterGroup ag WHERE ag.adptrbzwkgroupname LIKE CONCAT('IN\\_', :syscd, '\\_%\\_C%') ESCAPE '\\' AND ag.adptruseyn = '1' ORDER BY ag.adptrbzwkgroupname")
	List<AdapterGroup> findInternalOutboundAdapter(@Param("syscd") String syscd);

	/**
	 * [수정 2026-01-02] 대외기관 INBOUND 어댑터 조회 (Server)
	 * 패턴: EX_{기관코드}_{대외업무코드}_S_%
	 * 예시: EX_CBDC_B001_S_7890_01 또는 EX_B001_CDBC_S_7890_01
	 *Z
	 * @param osidinstino 대외기관코드 (4자리, 기관코드 또는 업무코드)
	 * @param frotBzwrCd 대외업무코드 (4자리, optional)
	 * @return 매칭되는 어댑터 리스트
	 */
	@Query("SELECT ag FROM AdapterGroup ag WHERE ag.adptrbzwkgroupname LIKE CONCAT('EX\\_', :frot_ists_cd, '\\_', COALESCE(:frotBzwrCd, '%'), '\\_S%') ESCAPE '\\' AND ag.adptruseyn = '1' ORDER BY ag.adptrbzwkgroupname")
	List<AdapterGroup> findExternalInboundAdapter(@Param("frot_ists_cd") String frot_ists_cd, @Param("frotBzwrCd") String frotBzwrCd);

	/**
	 * [수정 2026-01-02] 대외기관 OUTBOUND 어댑터 조회 (Client)
	 * 패턴: EX_{기관코드}_{대외업무코드}_C_%
	 * 예시: EX_B001_CDBC_C_4432_01
	 *
	 * @param osidinstino 대외기관코드 (4자리)
	 * @param frotBzwrCd 대외업무코드 (4자리, optional)
	 * @return 매칭되는 어댑터 리스트
	 */
	@Query("SELECT ag FROM AdapterGroup ag WHERE ag.adptrbzwkgroupname LIKE CONCAT('EX\\_', :frot_ists_cd, '\\_', COALESCE(:frotBzwrCd, '%'), '\\_C%') ESCAPE '\\' AND ag.adptruseyn = '1' ORDER BY ag.adptrbzwkgroupname")
	List<AdapterGroup> findExternalOutboundAdapter(@Param("frot_ists_cd") String frot_ists_cd, @Param("frotBzwrCd") String frotBzwrCd);

	/**
	 * 시스템코드 기반 SYSCD 필드로 어댑터 조회 (신규 필드 활용)
	 *
	 * @param syscd 시스템코드
	 * @param adptriodstcd 입출력구분코드 (I: INBOUND, O: OUTBOUND)
	 * @return 매칭되는 어댑터 리스트
	 */
	@Query("SELECT ag FROM AdapterGroup ag WHERE ag.syscd = :syscd AND ag.adptriodstcd = :frotBzwrCd AND ag.adptruseyn = '1' ORDER BY ag.adptrbzwkgroupname")
	List<AdapterGroup> findBySyscdAndAdptriodstcd(@Param("syscd") String syscd, @Param("frotBzwrCd") String frotBzwrCd);

	/**
	 * [신규 2026-01-02] Lazy Loading 해결: Fetch Join으로 adapters, adapterPropGroup 함께 조회
	 * [수정 2026-01-02] MultipleBagFetchException 회피: 2단계까지만 Fetch Join, AdapterProps는 별도 초기화
	 *
	 * @param adptrbzwkgroupname 어댑터 그룹명
	 * @return AdapterGroup with adapters, adapterPropGroup eagerly loaded
	 */
	@Query("SELECT DISTINCT ag FROM AdapterGroup ag " +
	       "LEFT JOIN FETCH ag.adapters a " +
	       "LEFT JOIN FETCH a.adapterPropGroup " +
	       "WHERE ag.adptrbzwkgroupname = :adptrbzwkgroupname")
	Optional<AdapterGroup> findByIdWithAdapters(@Param("adptrbzwkgroupname") String adptrbzwkgroupname);

}
