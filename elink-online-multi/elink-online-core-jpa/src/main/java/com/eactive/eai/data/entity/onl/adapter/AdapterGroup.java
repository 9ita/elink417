package com.eactive.eai.data.entity.onl.adapter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter12;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiad01")
@org.hibernate.annotations.Table(appliesTo = "tseaiad01", comment = "어뎁터 그룹 정보")
@Audited
public class AdapterGroup extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 50)
	@Comment("어댑터업무그룹 명")
	private String adptrbzwkgroupname;

	@Column(length = 1)
	@Comment("어댑터 메시지 유형코드")
	private String adptrmsgptrncd;

	@Column(length = 4)
	@Comment("EAI 업무구분코드")
	private String eaibzwkdstcd;

	@Column(length = 3)
	@Comment("어댑터 코드")
	private String adptrcd;

	@Column(length = 3)
	@Comment("어댑터메시지 구분코드")
	private String adptrmsgdstcd;

	@Column(length = 1)
	@Comment("어댑터입출력 구분코드")
	private String adptriodstcd;

	@Column(length = 100)
	@Comment("참고클래스명")
	private String refclsname;

	@Column(length = 1)
	@Comment("송수신 시각 로그 여부")
	private String sndrcvhmslogyn;

	@Column(length = 1)
	@Comment("어댑터사용여부")
	private String adptruseyn;

	@Column(length = 1)
	@Comment("특정LU 사용여부")
	private String spcfcluuseyn;

	@Column(length = 200)
	@Comment("어댑터업무그룹 설명")
	private String adptrbzwkgroupdesc;

	@Column(length = 12)
	@Comment("대외기관번호")
	private String osidinstino;

	@Column(length = 20)
	@Comment("대외기관 설정")
	private String adptrinsticode;

	@Column(length = 50)
	@Comment("")
	private String adptrnickname;

	@Column(length = 30)
	@Comment("MCI 대표 인터페이스")
	private String bidinterface;

	@Column(length = 100)
	@Comment("회선번호 ")
	private String cirnumber;

	@Column(length = 20)
	@Comment("업체코드 데이터 (업무데이터 추출 룰)")
	private String companycodedata;

	@Column(length = 1)
	@Comment("DR대상 어댑터여부")
	private String dradptryn;

	@Column(length = 17)
	@LastModifiedDate
	@Convert(converter = LocalDateTimeToStringConverter12.class)
	@Comment("수정일시")
	private LocalDateTime eailastamndyms;

	@Column(length = 1)
	@Comment("서버구분코드")
	private String eaisevrdstcd;

	@Column(length = 1)
	@Comment("KESA F/W사용여부 ")
	private String kesauseyn;

	@Column(length = 30)
	private String monicndnctnt;

	@Column(length = 1)
	@Comment("모니터링 사용여부")
	private String moniuseyn;

	@Column(length = 20)
	@Comment("메시지 Charset")
	private String msgencode;

	@Column(length = 60)
	@Comment("대외기관 담당자명")
	private String osidinstibzwkrsempname;

	@Column(length = 50)
	@Comment("대외기관 연락처")
	private String osidinstitelno;

	@Column(length = 1)
	@Comment("대외기관 여부")
	private String osidinstiyn;

	@Column(length = 1)
	@Comment("TAS어댑터")
	private String testmasteryn;
	
	@Column(length = 50)
	@Comment("연관 어댑터 그룹명")
	private String linkedAdapterGroup;

	@Column(length = 1)
	@Comment("동일 세션 사용여부(Socket IOBOUND)")
	private String sameSessionYn;

	@Column(length = 1)
	@Comment("IN/OUT pair Adapter 사용 여부")
	private String pairAdapterYn;

	@Column(length = 3)
	@Comment("시스템코드")
	private String syscd;

	// [추가 2026-01-29] 동기/비동기 구분 컬럼
	@Column(length = 1)
	@Comment("동기/비동기 구분 (0: SYNC, 1: ASYNC)")
	private String syncyn;

	@Override
	public String getId() {
		return adptrbzwkgroupname;
	}

	@OneToMany(mappedBy = "adapterGroup", cascade = CascadeType.ALL, orphanRemoval = true)
	@ToString.Exclude
	private List<Adapter> adapters;

}