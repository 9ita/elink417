package com.eactive.eai.data.entity.onl.transformer.layout;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.Data;

@Data

@Embeddable
public class LayoutItemEntityId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("레이아웃명")
	private String loutname;

	@Column(nullable = false, length = 100)
	@Comment("레이아웃항목명")
	private String loutitemname;

	@Column(nullable = false)
	@Comment("레이아웃항목일련번호")
	private Integer loutitemserno;

}