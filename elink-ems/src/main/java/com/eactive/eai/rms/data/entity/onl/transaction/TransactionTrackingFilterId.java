package com.eactive.eai.rms.data.entity.onl.transaction;


import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor

@Embeddable
public class TransactionTrackingFilterId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 20)
	private String userid;

	@Column(nullable = false, length = 4)
	@Comment("EAI업무구분코드")
	private String eaibzwkdstcd;

}