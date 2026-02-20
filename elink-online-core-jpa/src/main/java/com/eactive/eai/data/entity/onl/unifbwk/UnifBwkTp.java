package com.eactive.eai.data.entity.onl.unifbwk;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaicm01")
@org.hibernate.annotations.Table(appliesTo = "tseaicm01", comment = "업무구분 정보")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class UnifBwkTp extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "eaibzwkdstcd", unique = true, nullable = false, length = 4)
	@Comment("EAI업무구분 코드")
	private String eaibzwkdstcd;

	@Column(length = 4)
	@Comment("어플리케이션 코드")
	private String applcd;

	@Column(length = 300)
	@Comment("업무구분 설명")
	private String bzwkdsticdesc;

	@Column(length = 100)
	@Comment("업무구분명")
	private String bzwkdsticname;

	@Column(length = 8)
	@Comment("폐기년월일")
	private String discarddate;

	@Column(length = 3)
	@Comment("그룹회사코드")
	private String groupcocd;

	@Column(length = 5)
	@Comment("입력구분")
	private String inputdstcd;

	@Column(length = 19, name = "last_mod_dtm")
	@Comment("최종수정일시")
	@LastModifiedDate
	private LocalDateTime lastModDtm;

	@Column(length = 80)
	@Comment("담당자명")
	private String rsempname;

	@Column(length = 50)
	@Comment("담당자 연락처 내용")
	private String rspblpsncntpctnt;

	@Column(length = 100)
	@Comment("추적보조키1명")
	private String trackasiskey1name;

	@Column(length = 100)
	@Comment("추적보조키2명")
	private String trackasiskey2name;

	@Override
	public @NonNull String getId() {
		return eaibzwkdstcd;
	}
}
