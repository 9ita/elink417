package com.eactive.eai.data.entity.onl.businessday;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;


@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaidc02")
public class BusinessDayEvent extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=40)
	@Comment("이벤트 수신시스템명")
	private String evntrecvsysname;

	@Column(length=50)
	@Comment("어댑터 업무그룹명")
	private String adptrbzwkgroupname;

	@Column(length=1)
	@Comment("이벤트 처리구분 코드")
	private String eaievntprcssdstcd;

	@Column(length=200)
	@Comment("이벤트 수신시스템 정보")
	private String evntrecvsysctnt;

	@Override
	public @NonNull String getId() {
		return evntrecvsysname;
	}
}
