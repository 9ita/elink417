package com.eactive.eai.rms.data.entity.man.user;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter14;
import com.eactive.eai.data.converter.StringTrimConverter;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseairm02")
@org.hibernate.annotations.Table(appliesTo = "tseairm02", comment = "사용자 정보")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class UserInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 20)
	@Comment("사용자ID")
	private String userid;

	@Column(length = 80, nullable = false)
	@Comment("사용자 이름")
	private String username;

	@Column(length = 40)
	@Comment("역할 ID 및 이름")
	private String roleidnfiname;

	@Column(length = 6)
	@Comment("지점 코드")
	private String pafiarinfobrncd;

	@Column(length = 40)
	@Comment("휴대폰 번호")
	private String cphnno;

	@Column(length = 40)
	@Comment("사무실 전화번호")
	private String ofctelno;

	@Column(length = 100)
	@Comment("이메일 주소")
	private String emad;

	@Column(length = 3)
	@Comment("직급 코드")
	private String jobclcd;

	@Column(length = 200)
	@Comment("직위 이름")
	private String jobtlname;

	@Column(length = 14)
	@Comment("최종 수정 일시")
	@Convert(converter = LocalDateTimeToStringConverter14.class)
	@LastModifiedDate
	private LocalDateTime lastamndyms;

	@Column(length = 80)
	@Comment("부서명")
	private String dvsnname;

	@Column(length = 200)
	@Comment("팀명")
	private String teamname;

	@Column(length = 128)
	@Comment("내외근 구분명")
	private String intnloutsrcdsticname;

	@Column(length = 3)
	@Comment("그룹 코드")
	@Convert(converter = StringTrimConverter.class)
	private String eaigroupcodstcd;

	@Column(length = 80)
	@Comment("대리인 이름")
	private String spotprxyname;

	@Column(length = 7)
	@Comment("대리인 직원 ID")
	@Convert(converter = StringTrimConverter.class)
	private String spotprxyempid;

	@Column(length = 14)
	@Comment("최종 로그인 일시")
	@Convert(converter = LocalDateTimeToStringConverter14.class)
	private LocalDateTime lastloginyms;

	@Column(length = 50)
	@Comment("최종 로그인 IP")
	@Convert(converter = StringTrimConverter.class)
	private String lastloginip;

	@Column(length = 6)
	@Comment("파견 지점 코드")
	private String secondmentbrncd;

	@Column(length = 8)
	@Comment("파견 시작일")
	@Convert(converter = StringTrimConverter.class)
	private String secondmentstdt;

	@Column(length = 8)
	@Comment("파견 종료일")
	@Convert(converter = StringTrimConverter.class)
	private String secondmentendt;

	@Column(length = 40, nullable = false)
	@Comment("비밀번호")
	private String password;

	@Override
	public @NonNull String getId() {
		return userid;
	}
}