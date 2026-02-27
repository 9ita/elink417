package com.eactive.eai.data.entity.onl.message;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaims02")
@org.hibernate.annotations.Table(appliesTo = "tseaims02", comment = "EAI서비스코드 참조메시지")
public class EAIReferenceMessage extends AbstractEntity<EAIReferenceMessageId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private EAIReferenceMessageId id;

	@Column(length = 50)
	@Comment("참조메시지ID명")
	private String refmsgidname;

	@ManyToOne
	@JoinColumn(name = "eaisvcname", insertable = false, updatable = false)
	@JoinColumn(name = "svcprcssno", insertable = false, updatable = false)
	@ToString.Exclude
	private ServiceMessageEntity serviceMessageEntity;

	@Override
	public @NonNull EAIReferenceMessageId getId() {
		return id;
	}
}
