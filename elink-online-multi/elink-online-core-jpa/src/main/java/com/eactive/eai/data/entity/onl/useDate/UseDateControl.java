package com.eactive.eai.data.entity.onl.useDate;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaifr10")
@org.hibernate.annotations.Table(appliesTo = "tseaifr10", comment = "업무 사용일자 정보")
public class UseDateControl extends AbstractEntity<UseDateControlId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private UseDateControlId id;

	@Column(length = 8)
	@Comment("종료일자")
	private String enddate;

	@Column(length = 8)
	@Comment("시작일자")
	private String startdate;

	@Column(length = 1)
	@Comment("사용여부")
	private String useyn;

	@Override
	public @NonNull UseDateControlId getId() {
		return id;
	}
}
