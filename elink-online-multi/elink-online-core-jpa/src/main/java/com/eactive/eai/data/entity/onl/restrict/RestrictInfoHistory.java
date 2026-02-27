package com.eactive.eai.data.entity.onl.restrict;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaitl01")
@org.hibernate.annotations.Table(appliesTo = "tseaitl01", comment = "거래통제 이력")
public class RestrictInfoHistory extends AbstractEntity<RestrictInfoHistoryId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private RestrictInfoHistoryId id;

	@Column(length=17)
	@Comment("해제등록일시")
	private String ctrlrevocyms;

	@Column(length=1)
	@Comment("EAI통제명구분코드")
	private String eaictrlnamedstcd;

	@Column(length=100)
	@Comment("EAI통제구분내용")
	private String eaictrldsticctnt;

	@Column(length=8)
	@Comment("통제등록자")
	private String ctrlprcssname;

	@Column(length=8)
	@Comment("해제등록자")
	private String revocprcssname;
	
	@Override
	public RestrictInfoHistoryId getId() {
		return id;
	}
}