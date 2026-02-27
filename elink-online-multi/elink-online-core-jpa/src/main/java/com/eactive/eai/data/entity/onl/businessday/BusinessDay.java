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
@Table(name="tseaidc01")
public class BusinessDay extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=30)
	@Comment("EAI서비스명")
	private String eaisvcname;

	@Column(length=8)
	@Comment("전문유효일자")
	private String splizvaldymd;

	@Override
	public @NonNull String getId() {
		return eaisvcname;
	}
}
