package com.eactive.eai.data.entity.onl.b2badaptermapping;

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
@Table(name = "tseaifr07")
@org.hibernate.annotations.Table(appliesTo = "tseaifr07", comment = "B2B 라우팅 어댑터 정보")
public class B2BAdapterMap extends AbstractEntity<B2BAdapterMapId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private B2BAdapterMapId id;

	@Column(length = 50)
	@Comment("어댑터 이름")
	private String adptrbzwkname;

	@Column(length = 50)
	@Comment("수동시스템어댑터업무그룹명")
	private String psvsysadptrbzwkgroupname;

	@Override
	public @NonNull B2BAdapterMapId getId() {
		return id;
	}
}
